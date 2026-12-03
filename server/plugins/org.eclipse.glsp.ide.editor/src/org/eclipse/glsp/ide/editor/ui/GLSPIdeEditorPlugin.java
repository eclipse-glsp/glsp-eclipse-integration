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
package org.eclipse.glsp.ide.editor.ui;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Plugin;
import org.eclipse.core.runtime.Status;
import org.eclipse.glsp.ide.editor.GLSPEditorRegistry;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.BundleException;

public class GLSPIdeEditorPlugin extends Plugin {
   // The plug-in ID
   public static final String PLUGIN_ID = "org.eclipse.glsp.ide.editor"; //$NON-NLS-1$

   // SPI Fly first, so it can register the slf4j provider and weave slf4j-api's service lookup
   private static final List<String> LOGGING_BUNDLES = List.of("org.apache.aries.spifly.dynamic.bundle",
      "org.apache.logging.log4j.core", "org.apache.logging.log4j.slf4j2.impl");

   // Held strongly, as java.util.logging forgets the level of loggers that get garbage collected
   private static final Logger SPI_FLY_LOGGER = Logger.getLogger("org.apache.aries.spifly");

   // The shared instance
   private static GLSPIdeEditorPlugin instance;
   private GLSPEditorRegistry glspEditorRegistry;

   @Override
   public void start(final BundleContext context) throws Exception {
      super.start(context);
      instance = this;
      activateLoggingBundles(context);
      glspEditorRegistry = new GLSPEditorRegistry();
   }

   /**
    * Log4j and SLF4J only pick up logging providers that are registered before their first use, but OSGi activates
    * the provider bundles lazily, so a GLSP server started in the IDE would otherwise fall back to no logging.
    */
   protected void activateLoggingBundles(final BundleContext context) {
      // SPI Fly reports every registered provider at INFO level
      if (SPI_FLY_LOGGER.getLevel() == null) {
         SPI_FLY_LOGGER.setLevel(Level.WARNING);
      }
      for (String symbolicName : LOGGING_BUNDLES) {
         for (Bundle bundle : context.getBundles()) {
            if (symbolicName.equals(bundle.getSymbolicName()) && bundle.getState() != Bundle.ACTIVE) {
               try {
                  bundle.start(Bundle.START_TRANSIENT);
               } catch (BundleException e) {
                  getLog().warn("Could not activate logging bundle " + symbolicName, e);
               }
            }
         }
      }
   }

   @Override
   public void stop(final BundleContext context) throws Exception {
      instance = null;
      super.stop(context);
   }

   public GLSPEditorRegistry getGLSPEditorRegistry() { return glspEditorRegistry; }

   public static void error(final String msg, final Throwable e) {
      getDefault().getLog().log(new Status(IStatus.ERROR, PLUGIN_ID, IStatus.OK, msg, e));
   }

   /**
    * Returns the shared instance.
    *
    * @return the shared instance
    */
   public static GLSPIdeEditorPlugin getDefault() { return instance; }

   public static GLSPEditorRegistry getDefaultGLSPEditorRegistry() { return getDefault().getGLSPEditorRegistry(); }
}
