/********************************************************************************
 * Copyright (c) 2020-2026 EclipseSource and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 ********************************************************************************/
package org.eclipse.glsp.ide.editor;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.websocket.DeploymentException;
import javax.websocket.server.ServerContainer;
import javax.websocket.server.ServerEndpointConfig;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.appender.ConsoleAppender;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.core.config.builder.api.AppenderComponentBuilder;
import org.apache.logging.log4j.core.config.builder.api.ConfigurationBuilder;
import org.apache.logging.log4j.core.config.builder.api.ConfigurationBuilderFactory;
import org.apache.logging.log4j.core.config.builder.api.LayoutComponentBuilder;
import org.apache.logging.log4j.core.config.builder.api.RootLoggerComponentBuilder;
import org.apache.logging.log4j.core.config.builder.impl.BuiltConfiguration;
import org.eclipse.core.runtime.FileLocator;
import org.eclipse.glsp.ide.editor.internal.utils.SystemUtils;
import org.eclipse.glsp.server.di.ServerModule;
import org.eclipse.glsp.server.utils.LaunchUtil;
import org.eclipse.glsp.server.websocket.ConnectionTokenProvider;
import org.eclipse.glsp.server.websocket.GLSPConfigurator;
import org.eclipse.glsp.server.websocket.GLSPServerEndpoint;
import org.eclipse.jetty.server.AllowedResourceAliasChecker;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.util.resource.Resource;
import org.eclipse.jetty.websocket.javax.server.config.JavaxWebSocketServletContainerInitializer;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;

public abstract class GLSPServerManager {

   protected Server server;
   protected ServerContainer container;
   protected Injector injector;
   protected volatile int localPort;
   protected final String connectionToken = UUID.randomUUID().toString();

   public synchronized void start() throws Exception {
      if (server == null || !server.isRunning()) {
         server = new Server(new InetSocketAddress("localhost", 0));

         configure(server);
         server.start();

         // Use any available port, as several Eclipse instances (Or several subclasses
         // of GLSPServerManager) may be started at the same time.
         this.localPort = Arrays.stream(server.getConnectors()).findFirst()
            .map(ServerConnector.class::cast).map(ServerConnector::getLocalPort).orElse(-1);
      }
   }

   public abstract String getGlspId();

   public abstract URL getResourceURL();

   /**
    * A hook to setup services e.g. logging right before the server is initialized.
    */
   protected void preConfigure() {
      // can be overwritten by subclasses
   }

   @SuppressWarnings({ "checkstyle:ThrowsCount" })
   protected void configure(final Server server)
      throws URISyntaxException, IOException, ServletException, DeploymentException {

      preConfigure();
      ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
      context.setContextPath("/");
      server.setHandler(context);

      ServletHolder defaultServletHolder = new ServletHolder("default", new DefaultServlet());

      String resourceBase = resolveResourceBase();
      if (SystemUtils.isWindows()) {
         var resource = Resource.newResource(resourceBase);
         context.addAliasCheck(new AllowedResourceAliasChecker(context, resource));
      }

      defaultServletHolder.setInitParameter("resourceBase", resourceBase);
      defaultServletHolder.setInitParameter("dirAllowed", "false");
      context.addServlet(defaultServletHolder, "/");
      JavaxWebSocketServletContainerInitializer.configure(context, (servletContext, wsContainer) -> {
         container = wsContainer;
         ServerEndpointConfig.Builder builder = ServerEndpointConfig.Builder.create(DiagramWebsocketEndpoint.class,
            "/" + getGlspId());
         Injector injector = createInjector();
         builder.configurator(createConfigurator(injector));
         wsContainer.addEndpoint(builder.build());
         wsContainer.setDefaultMaxSessionIdleTimeout(-1);
      });
   }

   /**
    * Creates the configurator of the diagram WebSocket endpoint. It only accepts upgrades from pages served by this
    * server, i.e. from a loopback origin on {@link #getLocalPort()}, which rules out every other origin including other
    * ports on localhost. Requests without an origin are rejected, as diagram pages always run in a browser. It also
    * hands each endpoint the {@link #getConnectionToken() connection token}. Overriding this method without calling
    * <code>super</code> drops both checks.
    */
   protected GLSPConfigurator createConfigurator(final Injector injector) {
      return new GLSPConfigurator(() -> injector) {
         @Override
         public boolean checkOrigin(final String originHeaderValue) {
            return originHeaderValue != null && isLoopbackOrigin(originHeaderValue)
               && URI.create(originHeaderValue).getPort() == getLocalPort();
         }

         @Override
         public <T> T getEndpointInstance(final Class<T> endpointClass) throws InstantiationException {
            T endpoint = super.getEndpointInstance(endpointClass);
            // Set on the endpoint, not bound in the overridable createInjector(), so an override cannot drop the token
            if (endpoint instanceof GLSPServerEndpoint glspEndpoint) {
               glspEndpoint.setConnectionTokenProvider(GLSPServerManager.this::getConnectionToken);
            }
            return endpoint;
         }
      };
   }

   protected abstract ServerModule configureServerModule();

   protected List<Module> configureAdditionalModules() {
      return Collections.emptyList();
   }

   protected Injector createInjector() {
      List<Module> modules = new ArrayList<>();
      modules.add(configureServerModule());
      configureAdditionalModules().forEach(modules::add);
      return Guice.createInjector(modules);
   }

   /**
    * The connection token that clients have to pass as the
    * {@value org.eclipse.glsp.server.websocket.GLSPServerEndpoint#CONNECTION_TOKEN_PARAMETER} query parameter of the
    * WebSocket URL (see {@link ConnectionTokenProvider}). Defaults to a random value per server, which only the diagram
    * pages served by this server receive via the <code>token</code> URL parameter. Return an empty {@link Optional} to
    * accept clients without a token.
    * <p>
    * Override this method to change the token. Binding a {@link ConnectionTokenProvider} in the injector has no effect,
    * as {@link #createConfigurator(Injector)} sets this token on every endpoint.
    */
   public Optional<String> getConnectionToken() { return Optional.of(connectionToken); }

   protected String resolveResourceBase() throws IOException {
      String resourceBase = FileLocator.resolve(getResourceURL()).getFile();
      if (SystemUtils.isWindows() && resourceBase.startsWith("/")) {
         // for some reason paths may start with '/' on Windows, e.g., '/C:/...'
         resourceBase = resourceBase.substring(1);
      }
      return resourceBase;
   }

   @SuppressWarnings("checkstyle:illegalCatch")
   public synchronized void stop() {
      if (server != null) {
         try {
            server.stop();
         } catch (Exception e) {
            // Ignore
         }
      }
   }

   public Server getServer() { return server; }

   /**
    * Return the port used by this server. Ports are computed dynamically, as multiple Eclipse IDEs
    * may be running in parallel, each with their own embedded server(s).
    *
    * @return
    *         the port used by this server.
    */
   public int getLocalPort() { return this.localPort; }

   public static void configureLogger(final Level level) {

      LaunchUtil.configureLogger(true, level);

      ConfigurationBuilder<BuiltConfiguration> builder = ConfigurationBuilderFactory.newConfigurationBuilder();

      // Configure new root logger
      RootLoggerComponentBuilder rootLogger = builder.newRootLogger(level);

      // Configure pattern layout
      LayoutComponentBuilder patternLayout = builder.newLayout("PatternLayout")
         .addAttribute("pattern", "%d{DEFAULT_NANOS} [%t] %-5level %logger{1} - %msg%n");

      // Configure console logging
      AppenderComponentBuilder consoleAppender = builder.newAppender("ConsoleLogger", "CONSOLE")
         .addAttribute("target", ConsoleAppender.Target.SYSTEM_OUT)
         .add(patternLayout);
      builder.add(consoleAppender);
      rootLogger.add(builder.newAppenderRef("ConsoleLogger"));

      // Add root logger and reconfigure to use created configuration
      builder.add(rootLogger);
      Configurator.reconfigure(builder.build());
   }
}
