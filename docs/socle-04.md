# Socle 04 — Alchemy and first anti-abuse layer

- Potion transformations are marked with a unique token; manual pickup consumes the token. Claims are persisted world-wide. This attributes XP to the collector, not necessarily the brewer. Automated brewing can still supply potions for manual collection; stricter attribution needs a dedicated workshop.
- Player-placed resources are tracked by position per dimension, including multi-placement. Breaking a marked resource does not award XP.
- Architect earns XP once per coordinate. Rebuilding at the same coordinate no longer grants XP. This is a conservative provisional rule, not yet configurable.
- Per-profession token buckets limit extremely rapid XP without daily caps. Buckets are memory-only and reset on server restart. Repetitive crafts at normal rates, pistons, explosions, structure edits and other mods moving blocks can bypass position history. Existing worlds lack provenance of blocks placed before installation.
- Saved position and brew-token sets grow with world activity; chunk-scoped storage/compaction should be reviewed before a large public server.
- Compilation and integration tests pending; XP rates not balanced yet.
