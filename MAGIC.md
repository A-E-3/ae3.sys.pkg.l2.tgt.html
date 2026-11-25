# MAGIC.md — ae3.sys.pkg.l2.tgt.html

Team-owned. Durable findings/gotchas for this repo, not investigation narration.

## For keeper-ae3

- **The HTML serializer has to write HTML, and it did not.** `HtmlDomTargetContext`'s two `Properties` sets held `METHOD "xml"` and `VERSION "1.0"` at lines 80-81 and 105-106, and `HtmlCommon.createHtmlDocument` created the document in the XHTML namespace at line 88. The XML method self-closes an empty `script` element and escapes script and style text, so `&&` reached a browser as `&amp;&amp;`. All three now read `METHOD "html"`, `VERSION "4.0"` and `createDocument(null, ...)`. Measured on `TestHtml`'s own page: before, 3236 bytes with an XML declaration, one `xmlns`, and 11 escaped references inside the single style block; after, 3082 bytes with none of the three, and the element sequence identical. `XhtmlDomTargetContext` keeps its XHTML namespace and is untouched, which is why the namespace change lands in `HtmlCommon` rather than in every `createDocument` caller.
- **`TestHtml` opens the rendered page in a desktop browser.** `TestHtml.java:65` calls `Engine.createProcess`, which builds a `ProcessBuilder` over `open` and `xdg-open` (`ae3.api/java/ru/myx/ae3/Engine.java:274`). A headless run needs that line removed from a sandbox copy, or the page loaded through an offscreen WebKit probe.

- **Static-initializer order-bug pattern**: watch for `Properties.setProperty(...)` calls placed before the target `Properties` field's own `new Properties()` assignment — a residue of an old `OutputFormat`-to-`Properties`/`OutputKeys` migration; commented-out old code nearby is often a marker of the same migration. One instance in `XhtmlDomTargetContext` is fixed — **not yet verified by an actual build/run**.
- **`/$files/...` reaches the rendering skin's own folder first, then up its prototype chain.** `SkinnerVfsAbstract.java:277` catches `$files/` and resolves it against `this.folder` at `:229-231`, the skin root set at `:94-97`. `SkinnerSimpleHtmlVfsAbstract.java:536-539` passes it up rather than answering it, and `SkinnerAbstract.java:772-780` sends it to the prototype skinner's `onQuery`. `html-page.tpl:207-208` sends a `/`-prefixed entry through `request.urlBase`, and lines 376 and 377 emit the same `urlBase + "/$files/favicon.ico"` shape. So a `vlapan-default` descendant with no favicon of its own renders `skin-standard-html`'s 1,406-byte file, and `vlapan-wiki` renders `vlapan-site`'s 2,238-byte one.
- **Which skinner serves `vlapan-wiki` is measured; which share routes a request to it is not.** The
  skinner is `SkinnerHierarchyVfs`, on three facts that agree. `skin.settings.xml:4` declares
  `<type>HIERARCHY</type>`. `SkinScanner.java:196-199` reads that declared type and hands it to
  `Produce.object`, which dispatches on a factory's own variety list. `SkinnerFactoryHierarchy` is
  registered at `Main.java:23`, returns `HIERARCHY, HIERARCY, hierarcy, hierarchy` at `:70`, and its
  `accepts` says yes to every variant, so the list alone decides. `ClassFactory.java:35-46` is the
  matching: the type string looks up a group keyed on those variety words, and `accepts` is asked only
  inside the group it landed in.
  `/Volumes/workspace/myx/impl-standard-skinners/java/ru/myx/ae3impl/skinner/hierarchy/SkinnerHierarchyVfs.java:46`
  is the only emitter of `skinner2 initialized` in the tree, and exactly two of the 52 skins holding a
  `skin.settings.xml` in `/Volumes/workspace/myx/acm-cvs/sys-current` declare HIERARCHY, `vlapan-wiki`
  and `vlapan-hcard` (a 53rd folder there, `skin-standard-xml-clean`, holds no settings file, and
  `acm-cvs/sys-release` measures the same 53 and 52). Across the whole place a `find` returns 230 such
  files, 30 of them under a `tmp/` or `.tmp-*` scratch build and 3 under `_pasted_code_`, so 197 sit in
  real trees. Six declare HIERARCHY under every one of those counts, which is the same two skins in each
  of those two axioms and in `acm-com.vlapan`. The 2016-12-08 startup
  trace prints that line for those two alone. The share is the gap: `acm.local` names
  `ru.myx.acm.iface/AcmWebService`, a 72-line CommonJS module at
  `acm-cvs/sys-current/resources/lib/ru.myx.acm.iface/AcmWebService.js` that extends `ae3.web/Share`
  and selects no skin. Of the 144 files under `acm-cvs/sys-current/settings`, 2 carry a skin reference
  and neither is a vlapan one, while `vlapan` occurs in none of them, so a real run answers this and no
  reading does.
- **Both HIERARCHY skins name a template that cannot resolve, and the names they use are the PLAIN ones.**
  `templatesPrefix` is `"page."`, added to the content's `template` at
  `SkinnerSimpleHtmlVfsAbstract.java:221`. `vlapan-wiki`'s page sets `template` to
  `vlapan-site` at
  `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/vlapan-wiki/page.200.ecma:4`, which reads
  `page.vlapan-site.ecma` here. `vlapan-hcard`'s sets it to `vlapan-default` at
  `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/vlapan-hcard/page.200.ecma:50`, reading
  `page.vlapan-default.ecma`. Neither file exists anywhere under
  `acm-cvs/sys-current/resources/skin`. Both named files do exist, as
  `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/vlapan-site/skin/vlapan-site.ecma` and
  `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/vlapan-default/skin/vlapan-default.ecma`.
  Those two `skin/` folders belong to the PLAIN skins the names point at, not to `vlapan-wiki` or
  `vlapan-hcard`: neither HIERARCHY skin holds a `skin/` folder at all, `vlapan-wiki` holding `$build/`,
  `$files/`, `page.200.ecma` and `skin.settings.xml`, and `vlapan-hcard` holding `$files/`,
  `page.200.ecma` and `skin.settings.xml`. That is where a PLAIN skinner looks and a HIERARCHY one
  does not, so the file each name points at sits exactly where its prototype skinner looks for it.
  Because the name is non-empty, `:232-233` returns the reply instead of falling through to the
  `page.200` fallback at `:240-242`, and `SkinnerAbstract.java:593-604` then hands that same reply to
  the prototype skinner. The render path is
  `SkinnerSimpleHtmlVfsAbstract.handleReplyMapOnce`, `final` at `:195`, and `SkinnerHierarchyVfs` overrides
  only `scan()`. Source reading only: no render was run, so what a browser sees is unmeasured.
  - The failover target is a declared prototype, not a fallback by luck.
    `vlapan-wiki/skin.settings.xml:9` and `vlapan-hcard/skin.settings.xml:9` under
    `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/` name `vlapan-site` and
    `vlapan-default`, and `SkinnerVfsAbstract.java:144` reads that `prototype` key into
    `this.prototypeSkin`. Both targets are PLAIN skins (`skin.settings.xml:3` in each), and each declares
    a prototype of its own, `vlapan-default` and `skin-standard-html`, so the handover walks a chain the
    skins themselves state.
  - `SkinnerHierarchyVfs` roots its template collection at its own folder (`:70`), so a `page.`-prefixed
    miss is certain rather than unlucky. The file the name then reaches is the one its prototype's own
    prefix finds: `SkinnerPlainVfs.java:39` sets that prefix to the empty string and
    `SkinnerNormalHtmlVfsAbstract.java:61` roots the collection at `folder.relative("skin")`.
  - **The chain has a fourth hop, and it misses by engine as much as by name.**
    `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/vlapan-default/skin/vlapan-default.ecma:27`
    is `content.template = 'html-page';`. `vlapan-default` declares `ACM.ECMA` with `.ecma` at
    `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/vlapan-default/skin.settings.xml:12-15`,
    so the name it is asked for is
    `skin/html-page.ecma`. No `html-page.ecma` exists anywhere under `/Volumes/workspace/myx`: the
    count is 0. So that link fails too, and the walk's next step is `skin-standard-html`, which is PLAIN
    and declares `ACM.TPL` with `.tpl` at
    `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/skin-standard-html/skin.settings.xml:15-18`.
    There
    `html-page` resolves to `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/skin-standard-html/skin/html-page.tpl`,
    387 lines. That file opens `<%FINAL: "text/html" %>` at line 2, closes it at line 387, and sets no
    further template, so the chain ends there. As with every hop above, this is a reading of the skins and
    of the two `RenderCollectionVfs` constructions. No render was run, so what a browser receives is
    unmeasured.
  - **In this chain every template name misses in the folder that states it, and the miss is what hands
    the reply up; that is not a property of the lookup.** The engine reads the stating skin's own folder
    first and passes a named miss to the prototype. Two files show a name resolving where it is written.
    Each was read in `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/`, which holds both.
    `skin-internal-webdav/skin/dav-ui-index.html.tpl:11` states `template : "dav-ui-document"` with
    `dav-ui-document.tpl` beside it. That file belongs to `acm-plug-webdav`, and its four copies are the
    three axiom trees and that project, none of them this one.
    `skin-standard-html/skin/html-minimal.tpl:45` sets `result.template = 'html-page'` with
    `html-page.tpl` beside it. This project's own copy is
    `ae3-packages/ae3.sys.l2.tgt.html/resources/skin/skin-standard-html/skin/`, and seven copies exist
    place-wide, every one at md5 `7531999cfc3d271e02f32a1b247b293a`, so seven paths are one observation.
    Both roots are the stating skin's own tree:
    `SkinnerNormalHtmlVfsAbstract.java:59-61` roots a PLAIN collection at `this.folder.relative("skin")`,
    and `SkinnerHierarchyVfs.java:70-73` roots a HIERARCHY collection at `this.folder` itself.
  - The vlapan names miss because of what those folders hold. `vlapan-default/skin/` holds
    `vlapan-default.ecma` and `vlapan-site/skin/` holds `vlapan-site.ecma`, so `vlapan-site`'s
    `content.template = "vlapan-default"` (`:201` of its own `.ecma`) finds nothing there and lands in
    the `vlapan-default` skin. `vlapan-default`'s `content.template = 'html-page'` likewise lands in
    `skin-standard-html`, which holds no file named after itself (nine templates, `401` through
    `html-screen`). Eight other skins there hold more than one template too, so this is one of nine and
    not the only one. Of the 14 skins in this tree with a `skin/` folder, three hold a self-named file,
    and they are the three vlapan ones.
  - The cascade is four names deep from `vlapan-wiki`: `vlapan-site`, `vlapan-default`, `html-page`,
    and then the render. From `vlapan-hcard` it is three, because that skin's
    `page.200.ecma:50` states `vlapan-default` and skips `vlapan-site`. `vlapan-example.ecma:41` states
    `vlapan-default` too, but its `skin.settings.xml:8` is `<abstract>true</abstract>`, so it is not a
    third entry point.
  - No skinner class above is compiled in this project. `SkinnerSimpleHtmlVfsAbstract.java`,
    `SkinnerNormalHtmlVfsAbstract.java`, `SkinnerPlainVfs.java` and `SkinnerHierarchyVfs.java` all live in
    `/Volumes/workspace/myx/impl-standard-skinners/java/ru/myx/ae3impl/skinner/`, under `simple/`, `plain/`
    and `hierarchy/`, while `SkinnerVfsAbstract.java` and `SkinnerAbstract.java` live in
    `/Volumes/workspace/myx/acm-base-api/java/ru/myx/ae3/skinner/`. This project's own `java/` tree holds 36
    files under `ru/myx/ae3/l2/html` and `ru/myx/ae3/l2/xhtml`, and no skinner, so a bare `Skinner*.java`
    citation here always means one of those two other projects.
  - Every skin path in this entry is under `resources/skin/`. The four `skin.settings.xml` files are
    byte-identical between `/Volumes/workspace/myx/acm-com.vlapan/resources/skin/` and
    `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/`, at md5
    `4977eb74b23eb47e1238f8ab3ee3ab9c`, `38daa030f137ddf718e968e15cc4103b`,
    `62eb5c81baa2770fb36e5408420bb6eb` and `dd258d90ff99cbbffe2fe1b8e309901d` for `vlapan-wiki`,
    `vlapan-hcard`, `vlapan-site` and `vlapan-default`, so a path naming either tree names the same skin.
    The `html-page.tpl` the fourth hop reaches has 7 copies across the place, and exactly one under
    `acm-cvs/sys-current/resources/skin`.

## For keeper-acm / magic-frontender

- **Universal `* { padding: 0 }` reset broke nested-list indentation, fixed.** `resources/skin/skin-standard-html/client/css/default.css.tpl` (the shared, cross-skin CSS reset loaded on every AE3 page) zeroed `padding` universally — this also strips `ul`/`ol`'s browser-default `padding-left`, the only thing indenting nested lists, flattening every nesting level to the same visual indent. Fixed: dropped `padding` from the universal reset, keeping only `margin: 0` universal (matches Josh Comeau's modern CSS reset, which never zeroes padding on any element specifically). Verified via real WKWebView computed-style check: before, all nesting levels sat at the same 20px left edge; after, 0→40→40→80px, increasing monotonically per depth. General CSS-reset gotcha: `magic-frontender`'s own Domain knowledge.

## Every render-target test entry opens its output on the desktop (measured 2026-11-18)

`Engine.createProcess` opens a file through the desktop default handler. It is declared at
`/Volumes/workspace/myx/ae3.api/java/ru/myx/ae3/Engine.java:274`, with seven attempts at `:290`,
`:299`, `:308`, `:317`, `:326`, `:335` and `:344`: the file itself, `see`, `xdg-open`, `gnome-open`,
`open`, `cmd /c start`, then the file again.

On this host `command -v` finds `/usr/bin/open` and finds `see`, `xdg-open`, `gnome-open` and `cmd`
absent, with a known-absent name as the control (checked 2026-11-18 20:50 +0200). So the `:326` arm
is the one a run reaches, and it puts one window on the human-owner's desktop. No output of the run
shows it. That arm is reached is reasoned from those four presences: no entry was run.

Five render-target test entries call it from their own `main()`:

- `TestHtml.java:66`, inside `if (i == 0)` at `:65` and the loop at `:50`, so once per run.
- `TestDhtml.java:62`, `TestXml.java:33`, `TestXls.java:33` and `TestText.java:32`, each unconditional.

**Do not run these five entries as they stand.** Render through a sandbox copy with that one line
removed, or through an offscreen WebKit probe. Change only the sandbox copy.

A sixth call sits outside the render-target projects, at
`/Volumes/workspace/myx/ae3.test/test/ru/myx/ae3/l2/pdf/test/TestPdf.java:75`. It is live.
It sits in the `else` branch of `if (Engine.createRandom( 2 ) == 1)` at `:53`. So a run reaches it
about one time in two.

An earlier version of this section said that launch sat inside `if (false) {` at `:26`, closing at
`:76`, and so never ran. Both ends of that range were wrong. The `if (false)` block closes at `:43`,
before the branch that holds the launch. Measured 2026-11-19 18:51 +0200 two ways, each with a control:

- Counting brace depth over the file closes `:26`'s block at `:43` and puts the launch in the `:53`
  block.
- `javap -p -c` on `ae3.test/bin/ru/myx/ae3/l2/pdf/test/TestPdf.class` finds `Engine.createProcess`
  at bytecode 224, reached from the `if_icmpne 129` branch. Its `System.setProperty` count is `0`,
  where the source holds four at `:34` to `:37` inside the dead block. `TestHtml.class`, whose block is live, gives
  `4` under the same probe.

`ae3.sys.pkg.l2.tgt.text` holds no `MAGIC.md`, so its own entry's record lives here until that file
can be created. `--magic-section-upsert` refuses a path with no file behind it.

All five render-target entries are byte-identical between `/Volumes/workspace/myx` and
`/Volumes/ws-2017/myx-work/source/ae3`. `TestHtml.java` is md5 `e4f7b80e3335320ad7fb43cf5687a466` in
both.

This section corrects the `TestHtml` bullet in `## For keeper-ae3`. That bullet gives `TestHtml.java:65`
as the createProcess site and names `open` and `xdg-open` as the whole method. `:65` is the
`if (i == 0)` line, the call is at `:66`, and the method carries seven attempts.

## Every render-target test entry shares one argument-count chooser (measured 2026-11-19)

`TestDhtml.java:55-59`'s chooser is not one file's. Nine render-target test entries pick their input by argument count, in ten blocks. A call passing two arguments renders the engine's documentation in every one of them without saying so.

Eight blocks are the same text, whitespace-normalised md5 `732ca257da1ff2332db28a24ffd84055`, 230 characters:

| file | lines |
|---|---|
| `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.dhtml/java/ru/myx/ae3/l2/dhtml/test/TestDhtml.java` | 55-59 |
| `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.json/java/ru/myx/ae3/l2/json/test/TestJson.java` | 26-30 |
| `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.xml/java/ru/myx/ae3/l2/xml/TestXml.java` | 26-30 |
| `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.xls/java/ru/myx/ae3/l2/xls/TestXls.java` | 26-30 |
| `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.text/java/ru/myx/ae3/l2/text/TestText.java` | 25-29 |
| `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.swt/java/ru/myx/ae3/l2/swt/TestSwt.java` | 21-25 |
| `/Volumes/workspace/myx/ae3.test/test/ru/myx/ae3/l2/pdf/test/TestPdf.java` | 57-61 |
| `/Volumes/workspace/myx/ae3.test/test/ru/myx/ae3/l2/pdf/test/TestPdf.java` | 68-72 |

Two more blocks carry the same three-way shape and differ in their zero-argument arm:

- `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.html/java/ru/myx/ae3/l2/html/test/TestHtml.java:44-48`, md5 `f364cc02a66e3a5cbc49c65a2dabac82`, 228 characters. It builds `new BaseNativeObject( "layout", "documentation-layouts" )` rather than calling `LayoutEngine.getDocumentation()`.
- `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.awt/java/ru/myx/ae3/l2/awt/TestAwt.java:29-33`, md5 `02c53e00063928aa6e5fddf0eac5c71d`, 209 characters. It is the identical block with every pair of spaces inside the call parentheses collapsed, and it assigns to a variable declared on its own at `:27`.

The family stops at those nine. Every `Test*.java` in the eleven `ae3.sys.pkg.l2.tgt.*` projects and in `ae3.test` was measured for `args.length` on 2026-11-19 18:50 +0200, and two files outside it hold an `args.length` test that is not this chooser: `TestXslTplCompile.java:92` uses it as a loop bound and `TestGuidBasics.java:161` tests `args.length > 0`. `TestServlet` holds none at all.

An earlier version of this section said seven entries, and that `TestAwt` held no chooser. Both were wrong, and the instrument is what failed. `grep -rln 'final BaseObject text = args' --include='Test*.java' ae3.sys.pkg.l2.tgt.*` returns exactly 7 files. It misses `TestAwt`, whose declaration is a bare `BaseObject text;` on its own line, and it misses `TestPdf`, which lies outside `l2.tgt.*`. Widening it to the whole place returns 8, still short by `TestAwt`.

`TestJson`'s and `TestText`'s projects hold no `MAGIC.md`, so their record is this section.

On the `ws-myx.ae3-devel` side the family is smaller: seven projects, and no `l2.tgt.awt` or `l2.tgt.swt` among them. Those seven files hold 8 blocks, `TestPdf`'s two included, and `/Users/myx/Workspaces/ws-myx.ae3-devel/source/ae3/ae3.sys.pkg.l2.tgt.xml/java/ru/myx/ae3/l2/xml/TestXml.java:26-30` hashes to the same md5 as its `eclipse-ae3` twin.

Measured 2026-11-19 17:26 +0200 on JDK 25.0.2. A probe re-implementing the chooser, against `/Volumes/workspace/myx/acm-cvs/sys-current/resources/doc/layouts/layouts.jsld`, answers zero arguments with `layout=documentation-layouts` and `content=BasePrimitiveUndefined`, one argument with `layout=document` and `content=BaseNativeArray`, and two arguments with the zero-argument answer again. The strict form returns the first two answers unchanged and throws `IllegalArgumentException` for the third.

A repair aimed at one entry leaves the other eight as they are, so widening it is a scope decision and never a side effect of another item.

## Three of the nine entries reach a window through their target context (measured 2026-11-19)

Three of the nine entries that carry the argument-count chooser open a window without naming `Engine.createProcess` in their own file. A probe that greps for that call leaves them out.

| entry | what opens | where |
|---|---|---|
| `TestAwt` | `this.root.setVisible( true )` | `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.awt/java/ru/myx/ae3/l2/awt/AwtTargetContext.java:91`, in `doFinish()` |
| `TestSwt` | `this.shell.open()` then a blocking `loop()` | `/Volumes/workspace/myx/ae3.sys.pkg.l2.tgt.swt/java/ru/myx/ae3/l2/swt/SwtTargetContext.java:116` and `:117`, in `doFinish()` |
| `TestJson` | `Engine.createProcess( this.file.getName(), null, this.file.getParentFile() )` | `/Volumes/workspace/myx/ae3.sdk/java/ru/myx/ae3/serve/file/ServeRequestExecuteFileOnReply.java:42`, in `apply` |

All three are reached on a normal run. `TargetContextAbstract.transform` calls `this.doFinish()` at `/Volumes/workspace/myx/ae3.sdk/java/ru/myx/ae3/l2/TargetContextAbstract.java:589`, and each entry calls `transform` from `main()`. `TestJson` goes further: `JsonReplyTargetContext.doFinish()` calls `this.query.getResponseTarget().apply( reply )` at `:42` of its own file, which is the `apply` above.

The `AwtTargetContext` constructor opens its `JFrame` at `:59` and `doFinish` shows it at `:91`. `SwtTargetContext` creates its `Shell` at `:82` and opens it at `:116`, then waits on `display.wait(0)` and pumps the SWT event loop, so a run of `TestSwt` does not return until the window is closed.

So the population of entries that put a window on this host is nine, and the five with a literal `createProcess` are not the whole of it. Measured 2026-11-19 19:03 to 19:05 +0200 by source reading. No entry was run: the reading is of `main()`, `transform` and the two `doFinish` overrides, and the run itself was not observed.

## The desktop launch guard needs an opt-in line this entry does not have (measured 2026-11-20)

`Engine.createProcess` at `/Volumes/workspace/myx/ae3.api/java/ru/myx/ae3/Engine.java:274` opens a rendered file on the desktop. A launch guard ruled 2026-11-20 gates it on `ru.myx.ae3.properties.desktop.launch`, and an absent value refuses.

None of the render entries can opt in today. Measured 2026-11-20 from 09:30 to 09:50 +0200:

- `TestHtml.java:33-36` sets four properties before its first `Engine` touch at `:37`, and none of them is the launch key.
- The Eclipse config naming `ru.myx.ae3.l2.html.test.TestHtml` holds no `ru.myx.ae3.properties` VM argument, and `.metadata` is unversioned.

So an entry opts in through one `System.setProperty` line before its first `Engine` touch, and through nothing that already exists. The full measurement, covering all thirteen call sites and the seven render entries, is in `/Volumes/workspace/myx/ae3.api/MAGIC.md`, section `Desktop launch has thirteen call sites and no opt-in carrier in the tree (corrected 2026-11-20)`.

## html.js exports the data-view reduction, measured 2026-11-25

`ae3-packages/ae3.sys.l2.tgt.html/resources/lib/ae3/html.js` now carries `reduceDataViewGridHtml`, exported as `reduceDataViewGrid` on the module's own `HTML` object.

- The reduction reads `layout.options` as well as `layout.fields` and `layout.values`.
- A `link`-variant field becomes a real `{ layout : "link", href, title }` node, which `HtmlLayoutLink` renders as an anchor.
- This module exports no `makeDataViewReply`, because no helper asks it for one. Its three siblings do, since their arms exist.

The movement is `magic-coordinator`'s Option B ruling of 2026-11-25 13:20 +0200 on `task-20261124T1826Z-build-per-module-dataviewreply`. The text came from the xml skin's `ReduceDataViewGridHtmlFn.js`, which that change removed.
