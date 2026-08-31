# CLAUDE.md — ae3.sys.pkg.l2.tgt.html

AE3 L2 media target for HTML output. Contains **two separate, independently-implemented package hierarchies** — `ru.myx.ae3.l2.html` and `ru.myx.ae3.l2.xhtml` — not one generic implementation shared by both.

## Structure

- `java/ru/myx/ae3/l2/html/` — generic over `T extends HtmlDomTargetContext<?>` (self-referential generic pattern, so subclasses/layout definitions parameterize over their own concrete type).
  - `HtmlDomTargetContext<T>` (abstract) `extends TargetContextAbstract<T>` — the base.
  - `HtmlFolderTargetContext extends HtmlDomTargetContext<HtmlFolderTargetContext>` — file/folder-output variant. `ae3.sys.pkg.l2.tgt.dhtml`'s `DhtmlFolderTargetContext` extends *this* class, decorating it with a JS-client bootstrap (see that unit's CLAUDE.md).
  - `HtmlContextHandler<T>`, `HtmlLayoutDefinition<T>` (abstract) and ~10 concrete `HtmlLayout*<T>` classes (Container, Grid, Link, Image, Numbered, String, Sequence, Title, HtmlTr, HtmlTd, SequenceAttachmentWest) — the registered layouts.
  - `WebContextHtml extends HtmlDomTargetContext<WebContextHtml> implements ru.myx.ae3.i3.web.WebContext<WebContextHtml>` — the HTTP-reply-producing adapter (lives here, not in `ae3.sys.pkg.i3.web` — see that unit's CLAUDE.md for the dispatch mechanism). Registered for `html`/`htm`, and as a stopgap (no dedicated renderer exists) for `csv` too, via `ae3-packages/ae3.sys.l2.tgt.html/settings/system/l3/targets/*.json`.
  - `WebContextRss extends HtmlDomTargetContext<WebContextRss> implements ru.myx.ae3.i3.web.WebContext<WebContextRss>` — registered for `rss`/`xrss`.
  - `test/TestHtml.java` — manual smoke-test entry point.
- `java/ru/myx/ae3/l2/xhtml/` — **not generic**, a separate, non-parameterized parallel hierarchy with the same shape:
  - `XhtmlDomTargetContext` (abstract, non-generic) `extends TargetContextAbstract<XhtmlDomTargetContext>`.
  - `XhtmlFolderTargetContext extends XhtmlDomTargetContext` — file/folder-output variant, the XHTML counterpart to `HtmlFolderTargetContext`.
  - `WebContextXhtml extends XhtmlDomTargetContext implements ru.myx.ae3.i3.web.WebContext<XhtmlDomTargetContext>` — the HTTP-reply-producing sibling of `XhtmlFolderTargetContext`. **Not registered for anything** — `xhtml`/`xhtm` belongs entirely to `ae3.sys.pkg.l2.tgt.xml`'s `WebContextXmlXhtml` (server-side XSLT superseded this DOM-based renderer); reachable only via a direct `java.class/ru.myx.ae3.l2.xhtml.WebContextXhtml` descriptor reference.
  - `XhtmlContextHandler`, `XhtmlLayoutDefinition` (abstract) and the same ~10 concrete `XhtmlLayout*` classes as the `html` package, just non-generic.

## Build

- Requires (Java): `ae3.sdk`, and `ae3.web` (for the `ru.myx.ae3.i3.web.WebContext` interface; `.classpath` needs a matching `path="/ae3.sys.pkg.i3.web"` `classpathentry`). Every other cross-package import resolves to `ru.myx.ae3.base.*`/`ru.myx.ae3.i3.TargetInterface`/`ru.myx.ae3.vfs.Storage` (`ae3.api`) or `ru.myx.ae3.Engine`/`ru.myx.ae3.l2.*`/`ru.myx.ae3.help.Format`/`ru.myx.ae3.report.Report`/`ru.myx.ae3.binary.*` (`ae3.sdk`).
- `ru.myx.ae3.ecma.Ecma` lives in `ae3.api` (not `ae3.sdk` — its `ecma/compare/` subpackage there is a different thing). Already covered transitively via `ae3.sdk`'s own `Requires: ae3.api`.
- `package.json`: name `ae3.sys.l2.tgt.html`, `"requires": "ae3.base"` (JS/`ae3-packages` system, separate from the Java `project.inf` graph).

## Gotchas

- **`resources/lib/ae3/html.js`'s `makeDataTableReply(query, layout)` referenced an undefined `name`** — fixed this session by adding `const name = layout.name || 'data';` before the `name + ".html"` reply-filename concatenation. Kept as plain string concatenation, matching this file's existing style (not a template literal). Same bug, same fix shape, in `ae3.sys.pkg.l2.tgt.pdf`'s `pdf.js`.
- **`project.inf`'s `Provides:` is a single entry, `ae3.sys.l2.tgt.html`** — not the 3-entry shape (`ae3.pkg.tgt.X` / `ae3.sys.l2.tgt.X` / `ae3.sys.pkg.tgt.X`) that `ae3.sys.pkg.l2.tgt.xml`'s `project.inf` uses. Across all real `project.inf` files in this workspace, `l2.tgt.xml` is the only unit using the 3-entry shape — every other unit uses a single short descriptive name. Treat the 3-entry shape as `l2.tgt.xml`'s own choice, not a system convention — don't propagate it to other units without independent confirmation. `ae3.sys.l2.tgt.html` matches this unit's own `package.json` `name` and is independently referenced by `ae3.sys.pkg.l2.tgt.dhtml`'s `package.json`.
- `.gitignore`/`.project`/`.classpath`/`project.inf` are present, modeled on this unit's own layout (used as the template for several sibling `l2.tgt.*` units — see their CLAUDE.md files).
- 6 tracked `.class` files under `bin/xhtml`, more under `bin/html` — not yet cleaned up (`git rm --cached` needed, not a `.gitignore` fix).
