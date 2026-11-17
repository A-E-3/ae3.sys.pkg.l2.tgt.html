# MAGIC.md — ae3.sys.pkg.l2.tgt.html

Team-owned. Durable findings/gotchas for this repo, not investigation narration.

## For keeper-ae3

- **Static-initializer order-bug pattern**: watch for `Properties.setProperty(...)` calls placed before the target `Properties` field's own `new Properties()` assignment — a residue of an old `OutputFormat`-to-`Properties`/`OutputKeys` migration; commented-out old code nearby is often a marker of the same migration. One instance in `XhtmlDomTargetContext` is fixed — **not yet verified by an actual build/run**.
- **The YUI script tag that branched on protocol and returned the same remote URL on both branches is
  removed from `html-page.tpl`.** It stood at
  `ae3-packages/ae3.sys.l2.tgt.html/resources/skin/skin-standard-html/skin/html-page.tpl:261-267`, and
  both arms yielded `http://yui.yahooapis.com/3.18.1/build/yui/yui-min.js`, which a browser blocks as
  mixed content on an https page. The routed decision's Route C deletes the block, the `var useYUI`
  computation that only it read, and the `useYUI` row in the file's own leading content-option comment.
  The file is now 365 lines at md5 `062b309dc4c41455cb0520c6e3018af1`, 22 lines lighter. Rendered through
  `AcmTplLanguageImpl` with an https request and `useYUI: true`, the head region emitted the tag before the
  change and emits no `yui` occurrence after it, and the two bodies are byte-identical once that one tag is
  removed. Not measured: a whole-file render, because this project's template opens a `FINAL` tag whose
  reply path blocks outside a full boot. Four copies of the block stand unchanged at md5
  `cab2cbbd4b77f72683b2fb0f3d9551f6`: `acm-cvs/sys-current`, `acm-cvs/sys-release`,
  `ae3-share/ae3-distro/common/packages-all` and `ae3-share/ae3-distro/common/ae3-data`. The sibling
  `template-html-page.html.tpl` in this skin documented `useYUI` as a content option, and that row is now
  removed too: 11 lines lighter, 317 lines at md5 `25c1705e544aa6120fea1800e53a9f61`, with `yui` occurring
  0 times in it. The table around the gap is intact.
- **A local YUI fix here needs a payload added to this skin first, and 3.2.0 is the only version present.**
  The jQuery block above it is the working precedent: `html-page.tpl:241-244` answers `https` with
  `/!/skin/skin-standard-html/$files/jquery-<version>.min.js`, and this skin's `$files` folder holds all
  four jQuery builds it can name. Its `$files` holds no YUI at all, which the removed block's own
  `// not local yet` comment recorded. The 3.2.0 copy exists only in `vlapan-default`'s own `$files`, so a
  `/!/skin/vlapan-default/...` path would tie this skin's page to another skin that a page may not
  have: `ae3.sdk`'s `TargetInterfaceAbstract.onQuery` (`:74`, `skin/` at `:84`) sends `/!/skin/<name>/`
  to `SkinScanner.getSystemSkinner(<name>)` at `:92`, which answers only for a skin that is deployed.
  A second handler answers the same prefix. `SkinnerAbstract.onQuery` at `:642` reads the `!/`
  keyword space at `:656`, takes `skin` at `:667` and resolves the name at `:673`.
  A name it holds none of answers `Bad skin chooser request, not found: <name>` at `:674-679`.
  `TargetInterfaceAbstract.java:94` records the duplication as
  `FIXME: SkinNewAbstract contains similar code!`.
  Measured across `/Volumes/workspace/myx` on 2026-11-09: every `$files/yui` directory holds
  `3.2.0` and nothing else, so no local `3.18.1` and no local `2.8` exists. Three 3.2.0 trees do,
  `acm-cvs/sys-current`, `acm-cvs/sys-release` and `acm-com.vlapan`, and their `yui/yui-min.js` are
  byte-identical at md5 `5d0776ec4b13c3c42c1503ce4600b3c1`. The acm-side pins that name YUI 2's
  `reset-fonts-grids` rollup cannot simply be pointed at this copy either: 3.2.0 ships
  `cssreset/reset-min.css` 859 bytes, `cssfonts/fonts-min.css` 437 and `cssgrids/grids-min.css` 1458
  as three separate files, and holds no `reset-fonts-grids` file, so that rollup would be three
  links rather than one.
- **The acm-side YUI pins split three ways, not two.** Measured 2026-11-09 over
  `/Volumes/workspace/myx/acm-com.vlapan`, outside the vendored copy: 23 live lines name the host, and
  a 24th at `vlapan-example.ecma:8` is commented out. Thirteen are scheme files and ten are templates.
  - `VlapanRicheditYUI.scheme` and `VlapanRicheditYUISimple.scheme` ask for YUI 2 modules, and the
    3.2.0 copy holds none of `yahoo-dom-event`, `element`, `container_core`, `menu` or `button`.
    `VlapanRicheditYUISimple.scheme:27` also asks for `editor/simpleeditor-min.js`, which the copy does
    not hold either. These stay on the remote pin or move to YUI 3.
  - `assets/skins/sam/skin.css` does resolve inside the copy, at 21,397 bytes, but it is a YUI 3
    widget-and-console stylesheet, not YUI 2's sam skin.
  - `VlapanRequireYUICSS.scheme` is already local-capable. Its `version` defaults to `3.2.0` and its
    `local` branch builds `/$files/yui/<version>/css<item>/<item>-min` for `reset`, `base`, `fonts` and
    `grids`, and all four files are in the copy. `html-page.tpl:205` appends `.css` to any entry that
    starts with neither `http` nor `/`.
  - That branch fires off HTTP, not only when a caller asks. `VlapanRequire.scheme:16` reads
    `this.preferLocal = Request.getProtocolName() == "HTTP" ? preferLocal : true;`, and the transports
    answer `"HTTP"` and `"HTTPS"` at `QueryHttp.java:111` and `QueryHttps.java:111`. The interface's own
    contract at `ae3.api/java/ru/myx/ae3/base/BaseMessage.java:112` allows a null, which also takes the
    branch. No skin in the project passes `local` or `version`: the four callers are
    `vlapan-default.ecma:3`, `vlapan-site.ecma:50`, `vlapan-hcard/page.200.ecma:6` and
    `vlapan-example.ecma:3`.
  - `/$files/...` reaches the rendering skin's own folder first, then up its prototype chain. Read by
    `keeper-acm` in source 2026-11-09 and confirmed here. `SkinnerVfsAbstract.java:277` catches
    `$files/` and resolves it against `this.folder` at `:229-231`, the skin root set at `:94-97`.
    `SkinnerSimpleHtmlVfsAbstract.java:536-539` passes it up rather than answering it, and
    `SkinnerAbstract.java:772-780` sends it to the prototype skinner's `onQuery`. `html-page.tpl:207-208`
    sends a `/`-prefixed entry through `request.urlBase`, and lines 376 and 377 emit the same
    `urlBase + "/$files/favicon.ico"` shape. So an `vlapan-default` descendant with no favicon of its
    own renders `skin-standard-html`'s 1,406-byte file, and `vlapan-wiki` renders `vlapan-site`'s
    2,238-byte one.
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

- **The YUI block is off in every shipped tree, and the local 3.2.0 copy can be served under this skin.**
  Measured 2026-11-09 from source, not from a page render. The block sits at
  `ae3-packages/ae3.sys.l2.tgt.html/resources/skin/skin-standard-html/skin/html-page.tpl:261-267` before
  the removal above, and lines 264 and 265 carried the identical remote URL.
  - Nothing shipped turns it on. The only `__use_yui` anywhere is a manual test link at
    `/Volumes/workspace/myx/acm-cvs/sys-current/resources/skin/skin-jsclient/test/debug.html:56`. No
    page content sets `useYUI: true` across `acm-cvs/sys-current`, `acm-com.vlapan`, `acm-local-private`,
    `acm-base-api` and the `ae3.*` projects. No `skin.settings.xml` under
    `acm-cvs/sys-current/resources/skin` names it, and nothing under `acm-cvs/sys-current/settings` does.
    So the mixed-content fault cannot fire on shipped content today.
  - The 3.2.0 copy builds its module base from its own script tag, so a local path needs no edit inside
    the copy. `yui/yui.js:229` is `getBase`, whose first pattern is `/^(.*)yui\/yui([\.\-].*)js(\?.*)?$/`
    and which reads the script elements and keeps the part before `yui/yui-min.js`. The
    `l="http://yui.yahooapis.com/"` constant at `yui/yui-min.js:8` is that base's fallback for a failed
    match, not a per-module URL, and it is the file's only occurrence of the host.
  - The shape a module is fetched in is `<module>/<module>-min.js`: `loader/loader.js:226`'s `_path`
    builds `dir + '/' + file + '-min'`, and `loader/loader-base.js:2049`'s `_url` prepends the base.
    Fifty-seven of the copy's 63 module directories hold that file. The six that do not are CSS-only:
    `assets`, `cssbase`, `cssfonts`, `cssgrids`, `cssgrids-deprecated`, `cssreset`.
  - The cost of that route is the payload: 11 MB, 1,042 files, 855 of them `.js`, against this skin's
    five-entry `$files` folder. It is 3.2.0 against this template's 3.18.1, so a page needing a 3.18
    module that 3.2.0 lacks still breaks.
  - No third state exists. No local 3.18.1 is under `/Volumes/workspace/myx`, and the object answers 404
    over https. So the choice is a locally served 3.2.0, a payload nobody holds, or dropping the remote
    URL and having the block serve nothing.

## For keeper-acm / magic-frontender

- **Universal `* { padding: 0 }` reset broke nested-list indentation, fixed.** `resources/skin/skin-standard-html/client/css/default.css.tpl` (the shared, cross-skin CSS reset loaded on every AE3 page) zeroed `padding` universally — this also strips `ul`/`ol`'s browser-default `padding-left`, the only thing indenting nested lists, flattening every nesting level to the same visual indent. Fixed: dropped `padding` from the universal reset, keeping only `margin: 0` universal (matches Josh Comeau's modern CSS reset, which never zeroes padding on any element specifically). Verified via real WKWebView computed-style check: before, all nesting levels sat at the same 20px left edge; after, 0→40→40→80px, increasing monotonically per depth. General CSS-reset gotcha: `magic-frontender`'s own Domain knowledge.
