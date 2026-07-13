# CLAUDE.md — ae3.sys.pkg.l2.tgt.html

AE3 L2 media target for HTML output. Contains **two separate, independently-implemented package hierarchies** — `ru.myx.ae3.l2.html` and `ru.myx.ae3.l2.xhtml` — not one generic implementation shared by both.

## Structure

- `java/ru/myx/ae3/l2/html/` — generic over `T extends HtmlDomTargetContext<?>` (self-referential generic pattern, so subclasses/layout definitions parameterize over their own concrete type).
  - `HtmlDomTargetContext<T>` (abstract) `extends TargetContextAbstract<T>` — the base.
  - `HtmlFolderTargetContext extends HtmlDomTargetContext<HtmlFolderTargetContext>` — file/folder-output variant. `ae3.sys.pkg.l2.tgt.dhtml`'s `DhtmlFolderTargetContext` extends *this* class, decorating it with a JS-client bootstrap (see that unit's CLAUDE.md).
  - `HtmlContextHandler<T>`, `HtmlLayoutDefinition<T>` (abstract) and ~10 concrete `HtmlLayout*<T>` classes (Container, Grid, Link, Image, Numbered, String, Sequence, Title, HtmlTr, HtmlTd, SequenceAttachmentWest) — the registered layouts.
  - `test/TestHtml.java` — manual smoke-test entry point.
- `java/ru/myx/ae3/l2/xhtml/` — **not generic**, a separate, non-parameterized parallel hierarchy with the same shape:
  - `XhtmlDomTargetContext` (abstract, non-generic) `extends TargetContextAbstract<XhtmlDomTargetContext>` — had a static-initializer bug, fixed this session (see Gotchas).
  - `XhtmlFolderTargetContext extends XhtmlDomTargetContext` — file/folder-output variant, the XHTML counterpart to `HtmlFolderTargetContext`.
  - `ae3.sys.pkg.i3.web`'s `WebContextXhtml` also `extends XhtmlDomTargetContext` directly (from a different unit — the HTTP-reply-producing sibling of `XhtmlFolderTargetContext`).
  - `XhtmlContextHandler`, `XhtmlLayoutDefinition` (abstract) and the same ~10 concrete `XhtmlLayout*` classes as the `html` package, just non-generic.

## Build

- Requires (Java, confirmed by source imports): `ae3.sdk` only — every cross-package import resolves to `ru.myx.ae3.base.*`/`ru.myx.ae3.i3.TargetInterface`/`ru.myx.ae3.vfs.Storage` (`ae3.api`) or `ru.myx.ae3.Engine`/`ru.myx.ae3.l2.*`/`ru.myx.ae3.help.Format`/`ru.myx.ae3.report.Report`/`ru.myx.ae3.binary.*` (`ae3.sdk`).
- `ru.myx.ae3.ecma.Ecma` lives in `ae3.api` (not `ae3.sdk` — its `ecma/compare/` subpackage there is a different thing). Already covered transitively via `ae3.sdk`'s own `Requires: ae3.api`.
- `package.json`: name `ae3.sys.l2.tgt.html`, `"requires": "ae3.base"` (JS/`ae3-packages` system, separate from the Java `project.inf` graph).

## Gotchas

- **`project.inf`'s `Provides:` was trimmed down from an initial 3-entry guess to just `ae3.sys.l2.tgt.html`.** The 3-entry shape (`ae3.pkg.tgt.X` / `ae3.sys.l2.tgt.X` / `ae3.sys.pkg.tgt.X`) is what `ae3.sys.pkg.l2.tgt.xml`'s pre-existing `project.inf` uses, but checking all 11 real `project.inf` files across this workspace shows that's the *only* unit using that shape — every other unit (`ae3.base`, `ae3.network`, `ae3.web`+2 sub-variants, `lang.acm-tpl`, `ndm.client`+literal-name) uses a single short descriptive name instead. So the 3-entry shape looks like `l2.tgt.xml`'s own choice, not a system convention — don't propagate it to other units without independent confirmation. `ae3.sys.l2.tgt.html` itself is the one entry with real corroboration (matches this unit's own `package.json` `name`, and is independently referenced by `ae3.sys.pkg.l2.tgt.dhtml`'s `package.json`).
- **This unit had no `.gitignore`/`.project`/`.classpath`/`project.inf` at all** when first checked out this session (it also arrived completely empty on the very first checkout attempt — only a title `README.md`, no `java/` at all — before being re-synced with real content).
- **Fixed this session: `XhtmlDomTargetContext`'s static initializer had a real bug.** Two `formatHtmlReadable.setProperty(OutputKeys.DOCTYPE_PUBLIC/DOCTYPE_SYSTEM, ...)` calls were happening *before* `formatHtmlReadable = new Properties();` was assigned (a copy-paste artifact from an `OutputFormat`-to-`Properties`/`OutputKeys` migration, still visible in the commented-out old code alongside it) — a `NullPointerException` during class initialization, which is what produced the `NoClassDefFoundError`/`ExceptionInInitializerError` seen when exercising `ae3.sys.pkg.i3.web`'s `WebContextXhtml` (`___output=xhtml`): that class failed to initialize because its superclass, this one, did. The fix was deleting the two misplaced lines — they were pure duplicates of two lines that already existed correctly later in the same block (after the real assignment), so there's no behavior change, nothing was moved. Not yet verified by an actual build/run in this session (no way to compile from here) — worth confirming `___output=xhtml` actually works now.
- **6 tracked `.class` files under `bin/xhtml`** plus more under `bin/html` — same pre-existing hygiene issue as the other units, not yet cleaned up.
