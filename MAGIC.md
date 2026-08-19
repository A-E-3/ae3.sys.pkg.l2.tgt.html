# MAGIC.md — ae3.sys.pkg.l2.tgt.html

Team-owned. Durable findings/gotchas for this repo, not investigation narration.

## For keeper-ae3

- **Static-initializer order-bug pattern**: watch for `Properties.setProperty(...)` calls placed before the target `Properties` field's own `new Properties()` assignment — a residue of an old `OutputFormat`-to-`Properties`/`OutputKeys` migration; commented-out old code nearby is often a marker of the same migration. One instance in `XhtmlDomTargetContext` is fixed — **not yet verified by an actual build/run**.
