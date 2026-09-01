# MAGIC.md — ae3.sys.pkg.l2.tgt.html

Team-owned. Durable findings/gotchas for this repo, not investigation narration.

## For keeper-ae3

- **Static-initializer order-bug pattern**: watch for `Properties.setProperty(...)` calls placed before the target `Properties` field's own `new Properties()` assignment — a residue of an old `OutputFormat`-to-`Properties`/`OutputKeys` migration; commented-out old code nearby is often a marker of the same migration. One instance in `XhtmlDomTargetContext` is fixed — **not yet verified by an actual build/run**.

## For keeper-acm / magic-frontender

- **Universal `* { padding: 0 }` reset broke nested-list indentation, fixed.** `resources/skin/skin-standard-html/client/css/default.css.tpl` (the shared, cross-skin CSS reset loaded on every AE3 page) zeroed `padding` universally — this also strips `ul`/`ol`'s browser-default `padding-left`, the only thing indenting nested lists, flattening every nesting level to the same visual indent. Fixed: dropped `padding` from the universal reset, keeping only `margin: 0` universal (matches Josh Comeau's modern CSS reset, which never zeroes padding on any element specifically). Verified via real WKWebView computed-style check: before, all nesting levels sat at the same 20px left edge; after, 0→40→40→80px, increasing monotonically per depth. General CSS-reset gotcha: `magic-frontender`'s own Domain knowledge.
