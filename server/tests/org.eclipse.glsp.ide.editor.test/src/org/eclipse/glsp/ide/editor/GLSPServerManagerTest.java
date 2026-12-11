/********************************************************************************
 * Copyright (c) 2026 EclipseSource and others.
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.net.URL;
import java.util.Optional;

import org.eclipse.glsp.server.di.ServerModule;
import org.eclipse.glsp.server.gson.ServerGsonConfigurator;
import org.eclipse.glsp.server.protocol.GLSPServer;
import org.eclipse.glsp.server.websocket.ConnectionTokenProvider;
import org.eclipse.glsp.server.websocket.GLSPConfigurator;
import org.eclipse.glsp.server.websocket.GLSPServerEndpoint;
import org.junit.jupiter.api.Test;

import com.google.inject.Guice;
import com.google.inject.Injector;

class GLSPServerManagerTest {
   private static final int PORT = 4242;

   private final TestServerManager manager = new TestServerManager();

   @Test
   void acceptsOnlyLoopbackOriginsOnItsOwnPort() {
      GLSPConfigurator configurator = manager.createConfigurator(null);

      assertTrue(configurator.checkOrigin("http://localhost:" + PORT));
      assertTrue(configurator.checkOrigin("http://127.0.0.1:" + PORT));
      assertFalse(configurator.checkOrigin("http://localhost:" + (PORT + 1)));
      assertFalse(configurator.checkOrigin("http://localhost"));
      assertFalse(configurator.checkOrigin("https://evil.example:" + PORT));
      assertFalse(configurator.checkOrigin("null"));
      assertFalse(configurator.checkOrigin(null));
   }

   @Test
   void setsItsConnectionTokenOnEveryEndpoint() throws InstantiationException {
      Injector injector = createInjector(Optional.of("adopter-token"));

      TestEndpoint endpoint = manager.createConfigurator(injector).getEndpointInstance(TestEndpoint.class);

      assertEquals(manager.getConnectionToken(), endpoint.getConnectionTokenProvider().getConnectionToken());
   }

   private static Injector createInjector(final Optional<String> boundToken) {
      GLSPServer server = (GLSPServer) Proxy.newProxyInstance(GLSPServerManagerTest.class.getClassLoader(),
         new Class<?>[] { GLSPServer.class }, (proxy, method, args) -> null);
      return Guice.createInjector(binder -> {
         binder.bind(GLSPServer.class).toInstance(server);
         binder.bind(ServerGsonConfigurator.class).toInstance(builder -> builder);
         binder.bind(ConnectionTokenProvider.class).toInstance(() -> boundToken);
      });
   }

   public static class TestEndpoint extends GLSPServerEndpoint {
      @Override
      public ConnectionTokenProvider getConnectionTokenProvider() { return super.getConnectionTokenProvider(); }
   }

   static class TestServerManager extends GLSPServerManager {
      TestServerManager() {
         localPort = PORT;
      }

      @Override
      public String getGlspId() { return "test"; }

      @Override
      public URL getResourceURL() { return null; }

      @Override
      protected ServerModule configureServerModule() {
         return new ServerModule();
      }
   }
}
