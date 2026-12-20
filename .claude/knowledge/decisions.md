# reputation decisions

Settled by the owner (2026-12-19) or confirmed by PRs. Don't re-ask these.

## Who runs the commands
- `/reputation` and `/bgs reputation` are run **only by ops, the console and plugins**. Regular players never run them.
- The `reputation.use` permission check in the executor (reputation#9) is the intended design. Keep it `default: op`.
- `/bgs reputation` must enforce the same permission as `/reputation`: BGSCore does it for every subcommand (core#11), and the executor checks too (reputation#9).
- Any fix to a permission hole needs a test that fails before the fix.

## Behaviour confirmed by PRs
- Reputation changes must survive a crash: autosave about once a minute, written off the main thread, atomically; shutdown saves synchronously (reputation#8).
- Removing a trader from `traders:` must not delete players' data for it; re-adding the trader restores it (reputation#8).
- Negative, non-numeric and non-finite amounts are refused; reputation saturates at `Integer.MAX_VALUE` (reputation#9).
- A bad entry under `permissions:` logs a warning and is skipped; it never stops the plugin from enabling (reputation#10).
- After `/reputation reload`, online players' trader permissions match the new config immediately (reputation#10).
- Placeholders are read-only: rendering one never creates data for a player (reputation#11).
- A bad sound name falls back to that sound's own default and logs a warning (reputation#11).

## Cross-plugin rules
- `/reputation reload` must never halt gameplay.
- Remove config settings nothing reads instead of wiring them up.
