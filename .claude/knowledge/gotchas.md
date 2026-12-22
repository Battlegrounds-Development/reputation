# reputation gotchas

Line numbers are for `main` as of 2026-12-19. "Before #N" means the open PR fixes it.

- **`/bgs reputation` bypasses `reputation.use` (before core#11 / reputation#9).** The same executor is registered as `/reputation` and `/bgs reputation` (ReputationPlugin.java:46-48). Bukkit checks plugin.yml's permission only for `/reputation`, and `ReputationCommand.onCommand` (ReputationCommand.java:22) has no check of its own.
- **Data is only written on shutdown (before #8).** `ReputationManager.saveReputation()` (ReputationManager.java:150-159) only updates the in-memory YAML; the file is saved in `onDisable` (ReputationPlugin.java:61-63). A crash loses everything since startup.
- **Removing a trader deletes its data (before #8).** `loadReputation` reads only dealers in `traders:` (ReputationManager.java:139-142), and `saveReputation` clears and rewrites the whole `reputation` section (:151).
- **Bad permission config stops the plugin (before #10).** `PermissionManager.reload` casts `(String) entry.get("permission")` and `(int) entry.get("min")` (PermissionManager.java:35-36); a missing or non-integer `min` throws from the constructor.
- **Reload doesn't update online players' permissions (before #10).** `PermissionManager.reload` only rebuilds thresholds; attachments change at the next rep change or relog.
- **Sound names (before #11).** `getSoundFromConfig` turns `_` into `.` (ReputationManager.java:58), so names with an underscore inside a word (`BLOCK_NOTE_BLOCK_PLING`) never resolve, and every failure falls back to the level-up sound, even for `sounds.loss`.
- **Placeholders create data (before #11).** `getReputation` uses `getPlayerMap`, which does `computeIfAbsent` (ReputationManager.java:84-86, 117-120), so rendering `%reputation_x%` on a scoreboard adds an empty entry for every player.
- **Dealer names are lowercased** on load (DealerManager.java:14-17) and in the command (ReputationCommand.java:66), but `isValidDealer` (used by the placeholder, ReputationManager.java:122-124) compares as given; the placeholder lowercases first (ReputationPlaceholder.java:42).
- **Online players only.** Every subcommand resolves the target with `Bukkit.getPlayerExact` (ReputationCommand.java:60 etc.); there's no offline edit.
- **`tradesell` adds reputation** at `sell-rate`, like `tradebuy` at `buy-rate` (ReputationCommand.java:198-230); neither moves money.
- `reload` isn't in the usage text (ReputationCommand.java:24) on main (#9 adds it).
- Join/quit subscriptions have no owner, so they're global core-api subscriptions. Before core#8 they still fire once each, because `GlobalListener.onJoin`/`onQuit` post only once.
- `ReputationPlaceholder.getVersion()` is a hard-coded `1.0.0` (ReputationPlaceholder.java:28-30); it's the expansion version, not the plugin's.
