/********************************************************************************
 * Copyright (c) 2021-2024 EclipseSource and others.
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
package org.eclipse.glsp.ide.editor.handlers;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.glsp.ide.editor.ui.GLSPDiagramComposite;
import org.eclipse.glsp.ide.editor.ui.GLSPIdeEditorPlugin;
import org.eclipse.glsp.server.websocket.GLSPServerEndpoint;

/**
 * Opens the diagram of the active editor in the system browser. The URL carries the connection token of the diagram
 * server, so it grants access to that server for as long as the IDE runs and must be treated as a credential.
 */
public class ExternalBrowserDebugHandler extends IdeActionHandler {
   protected static Logger LOG = LogManager.getLogger(ExternalBrowserDebugHandler.class);

   @Override
   protected void execute(final IEclipseContext context) {
      String clientId = (String) context.get(GLSPDiagramComposite.GLSP_CLIENT_ID);
      Optional<GLSPDiagramComposite> editor = GLSPIdeEditorPlugin.getDefault().getGLSPEditorRegistry()
         .getGLSPEditor(clientId);
      if (editor.isPresent()) {
         String url = editor.get().getBrowserUrl();
         openInExternalBrowser(url);
         return;
      }
      LOG.warn("Execute failed, could not retrieve active GLSPDiagramEditor");
   }

   protected void openInExternalBrowser(final String url) {
      // Attempt to use the system browser
      if (Desktop.isDesktopSupported() && Desktop.getDesktop()
         .isSupported(Desktop.Action.BROWSE)) {
         try {
            Desktop.getDesktop().browse(new URI(url));
         } catch (final IOException | URISyntaxException e) {
            // Exception messages can contain the original URL, so do not log the throwable.
            LOG.error("Could not open url in external browser. Url: " + redactConnectionToken(url)
               + ". Cause: " + e.getClass().getSimpleName());
         }
      } else {
         LOG.error("Could not open url in external browser. Desktop is not supported.");
      }
   }

   protected static String redactConnectionToken(final String url) {
      return url.replaceAll("([?&]" + GLSPServerEndpoint.CONNECTION_TOKEN_PARAMETER + "=)[^&#]*", "$1<redacted>");
   }

}
