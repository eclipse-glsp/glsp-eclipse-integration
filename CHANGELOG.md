# Eclipse GLSP Eclipse Integration Changelog

<!-- changelog-generated-up-to: 95b63176ef58ba8b37d9907f5c81d9af462d89e2 -->

## v2.10.0 - active

### Changes

### Potentially Breaking Changes

## [v2.9.0 - 11/12/2026](https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.9.0)

### Changes

- [server] Fix the missing GLSP server logs in the IDE: `GLSPServerManager.configureLogger` now configures the logger context of every GLSP bundle [#155](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/155)
- [editor] Fix `onceModelInitialized()` never completing in `IdeActionDispatcher` [#153](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/153)
- [editor] Fix `MessageAction` details showing up as `Optional[...]` in the error log and dialog, and map `FATAL` messages to `IStatus.ERROR` instead of `CANCEL` [#154](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/154)
- [editor] Return an empty `Optional` from `GLSPEditorRegistry.getGLSPServerManager` for an unknown editor id instead of throwing a `NullPointerException` [#154](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/154)
- [editor] Fix unencoded query parameter keys and a duplicate `/` in the editor URL [#154](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/154)

### Potentially Breaking Changes

- [deps] Update Jetty to 12.1.15 and log4j to 2.26.1, both taken from Orbit, use the r2026-09 target by default and support Eclipse 4.41 [#155](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/155)
    - `org.eclipse.glsp.ide.editor` now requires the `org.apache.logging.log4j.slf4j2.impl` bundle, and the GLSP server p2 repository no longer provides `log4j-to-slf4j` and `log4j-1.2-api`
    - Take `org.apache.logging.log4j.api`, `org.apache.logging.log4j.core` and `org.apache.logging.log4j.slf4j2.impl` from Orbit in your target platform (for 2023-12, from the Orbit `maven-osgi` repository)
- [websocket] Only accept diagram connections from pages served by the IDE server of `GLSPServerManager` and require a per-session connection token [#158](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/158)
    - `GLSPDiagramComposite` passes the token to the diagram page as the `token` URL parameter; custom diagram pages have to append it as the `token` query parameter of their WebSocket URL, as the workflow webapp does
    - Pages served from another origin or port can no longer connect; override `GLSPServerManager.createConfigurator` to change this policy

## [v2.8.0 - 31/08/2026](https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.8.0)

### Changes

- [build] Switch client bundling from webpack to esbuild [#137](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/137)
- [build] Switch the client build from yarn and lerna to pnpm workspaces [#139](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/139)

### Potentially Breaking Changes

## [v2.7.0 - 02/06/2026](https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.7.0)

### Changes

- [deps] Migrate to ESLint 9.x [#124](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/124)

### Potentially Breaking Changes

- [node] Upgrade to Node 22 as new minimum version [#128](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/128)

## [v2.6.0 - 11/02/2026](https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.6.0)

### Changes

- [diagram] Add NPE guard to `FocusAwareBrowser` [#119](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/119)

### Potentially Breaking Changes

- [websocket] Update to Jetty 12.1.4 as new minimum version [#118](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/118)

## v2.5.0 - 07/09/2025(<https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.5.0>)

### Potentially breaking changes

- [node] Update minimum requirements for Node to >=20 [#112](https://github.com/eclipse-glsp/glsp-client/pull/112)

### Potentially breaking changes

## v2.4.0 - 04/04/2025(<https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.4.0>)

## v2.3.0 - 27/12/2024(<https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.3.0>)

### Changes

- [deps] Drop support for node `16`. New minimum version is `18.x` [#109](https://github.com/eclipse-glsp/glsp-theia-integration/pull/109)

### Potentially breaking changes

- [deps] Remove dependency on Guava [#104](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/104)
    - The GLSP base framework no longer depends on Google Guava. This might affect adopters if the use Guava concepts in their custom code.
- [deps] Update plugin dependencies to be compatible with Eclipse 24-x. [#107](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/107)
    - This includes a full migration to the jakarta namespace for lsp4j.websocket and jetty and an update to Jetty 12.
    - A javax-compatible backport of this release is available as [`v2.3.0-javax`](<https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.3.0-javax)

## v2.2.1 - 22/07/2024(<https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.2.1>)

### Changes

- [api] Improved customizability by changing the visibility of private methods and fields to protected [#101](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/101)

## v2.1.0 - 24/01/2024(<https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.1.0>)

## v2.0.0 - 14/10/2023(<https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v2.0.0>)

### Changes

- [diagram] Fix a bug that could cause a crash when closing a diagram editor on Windows [#59](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/59)
- [debug] Fix a bug to ensure that the system browser opens reliably when using the `Debug (External Browser)` command [#60](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/60)
- [websocket] Fix a bug that could trigger premature session disposal even if other GLSP clients where associated with this session [#63](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/63)
- [eclipse] Propagate the GLSP diagram selection to the Eclipse selection service [#73](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/73) -- Contributed on behalf of STMicroelectronics
- [eclipse] Fix a dead-lock bug that could occur saving by closing a dirty editor [#75](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/75)
- [diagram] Add context menu support for Windows (Edge) [#77](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/77)
- [websocket] Implement websocket reconnect handling in example app [#84](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/84)
- [server] Ensure that resources with a symlink a correctly resolved by the Jetty server on Windows [#85](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/85)
- [deps] Remove upper bound version requirements for Guava and Guice to stay compatible with newer Eclipse versions [#89](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/89)

### Breaking Changes

- [websocket] Update to Jetty Websocket 10 [#70](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/70) - Contributed on behalf of STMicroelectronics
    - This includes breaking changes due to major API changes in Jetty and the following new minimum versions:
        - Jetty 9.x -> Jetty 10.0.13
        - LSP4J -> 0.8.0 -> 0.11.0
        - ELK 0.7.0 -> 0.8.1
        - Log4J 1.2x -> 2.19
    - Remove the `keepAliveModule` and rely on Jetty's infinite session timeout mechanism instead
- [eclipse] Rework of the GLSPDiagramEditor to support E4 Parts [#83](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/83)
    - Most methods in GLSPDiagramEditor moved to GLSPDiagramComposite if you want to override them with your own implementation override GLSPDiagramEditor.createGLSPDiagramComposite() and return our own class
    - Extent GLSPDiagramPart to implement your own E4 Part
    - GLSPEditorRegistry works on GLSPDiagramComposite and no longer on GLSPDiagramEditor, which is the implementation used by E3 and E4
- [client] Remove dependency to `vscode-ws-jsonrpc`. Use websocket handling provided by glsp-client instead [#76](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/76)
- [deps] Use Java 17 as minimum compilation target since Java 11 is EOL [#91](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/91)

## [v1.0.0 - 30/06/2022](https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v1.0.0)

### Changes

- [diagram] Fix a bug that prevented successful completion the `DefaultModelInitializationConstraint` [#47](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/47)
- [editor] Make editor retrieval thread safe to ensure that actions that are sent after the editor has been disposed are correctly handled (i.e. ignored) [#48](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/48)
- [example] Improve and modernize styling of the GLSP workflow example [#49](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/49)
- [editor] Fix a bug to ensure that keybindings are also working when using `WebView2` [#54](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/54/)

### Breaking Changes

- [build] Remove dependency to `Apache Commons IO` [#52](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/52)
- [gmodel] Rename handlers and services that operate directly on the GModels [#53](https://github.com/eclipse-glsp/glsp-eclipse-integration/pull/53):
    - `IdePasteOperationHandler` -> `GModelIdePasteOperationHandler`

## [v0.9.0- 09/12/2021](https://github.com/eclipse-glsp/glsp-eclipse-integration/releases/tag/v0.9.0)

Inception of the Eclipse GLSP IDE integration.
This project provides the glue code for integrating browser-based GLSP diagram into the Eclipse IDE.
