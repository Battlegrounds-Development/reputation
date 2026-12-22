# reputation architecture

All classes are under `src/main/java/me/remag501/reputation/`.

## Classes
| Class | Role |
|---|---|
| `ReputationPlugin` | Entry point. Loads `config.yml` and `reputation.yml`, builds the managers, registers the command and listener, hooks PlaceholderAPI. Owns `reload()` and the `reputation.yml` file. |
| `manager/DealerManager` | The trader list from `config.yml` `traders:` (lowercased). |
| `manager/PermissionManager` | Dealer → (permission → minimum rep) from `config.yml` `permissions:`. One `PermissionAttachment` per online player (keyed by UUID); grants a permission when rep ≥ min, unsets it otherwise. |
| `manager/ReputationManager` | In-memory `UUID → (dealer → rep)`. Add/remove/set/get, buy/sell conversion rates, gain/loss messages and sounds. Loads from and saves to the `reputation.yml` `FileConfiguration`. Every change re-applies that dealer's permissions for the player. |
| `command/ReputationCommand` | `/reputation` executor: `add`, `remove`, `set`, `view`, `reload`, `tradebuy`, `tradesell`. Targets are online players only (`Bukkit.getPlayerExact`). |
| `listener/PlayerListener` | Two core-api event subscriptions (namespace `reputation`, no owner): on join, apply all permissions; on quit, remove the attachment. |
| `placeholder/ReputationPlaceholder` | PlaceholderAPI expansion `reputation`: `%reputation_<dealer>%` → the player's rep, `0` for unknown dealers. `persist()` is true. |

## core-api services used
- `BGSApi.events()` → `EventService` for `PlayerJoinEvent` / `PlayerQuitEvent` (PlayerListener.java).
- `BGSApi.commands()` → `CommandService.registerSubcommand("reputation", reputationCommand)`: the same executor object serves `/reputation` and `/bgs reputation` (ReputationPlugin.java:46-48).

## Commands and permissions
- `/reputation` → plugin.yml `permission: reputation.use`. Undeclared on main, so Bukkit treats it as `default: op`; reputation#9 declares it explicitly.
- `/bgs reputation` goes through BGSCore. It enforces `reputation.use` after core#11 (BGSCore) and reputation#9 (executor check).
- `tradebuy` / `tradesell <player> <dealer> <currency>`: rep = floor(currency × `conversion.buy-rate` / `sell-rate`), added to the player. Both add reputation; neither takes currency (another plugin handles money and dispatches the command).

## Data files
- `config.yml` (bundled):
  ```yaml
  messages: { reputation-gain: "...%amount%...%dealer%", reputation-loss: "..." }
  sounds: { gain: ENTITY_PLAYER_LEVELUP, loss: ENTITY_VILLAGER_NO }
  conversion: { buy-rate: 0.5, sell-rate: 0.2 }
  traders: [amy, brick, jake]
  permissions:
    amy:
      - { permission: trader.buy.sword, min: 10 }
  ```
- `reputation.yml` (created empty on first start): `reputation.<player-uuid>.<dealer>: <int>`.

## Threading
Everything runs on the main thread. On main, `saveReputation()` only updates the in-memory YAML; the file is written once, in `onDisable`. After reputation#8, changes mark the data dirty and an autosave writes once a minute off the main thread (atomic `.tmp` move); shutdown saves synchronously.

## Lifecycle
- **Enable:** `saveDefaultConfig`, create/load `reputation.yml`, fetch core services, build `DealerManager` → `PermissionManager` → `ReputationManager` (loads data), register listener and command, hook PlaceholderAPI if present.
- **Disable:** writes `reputation.yml`. Attachments are dropped by Bukkit with the plugin.
- **Reload (`/reputation reload`):** `reloadConfig()`, then dealers, permission thresholds and rates/messages/sounds reload, and data is re-read from the in-memory YAML. Online players' attachments are only rebuilt after reputation#10.

## Tests
JUnit 5 + MockBukkit, added by the open PRs (#8 `ReputationManagerTest`, #9 `ReputationCommandTest`, #10 `PermissionManagerTest`, #11 `SoundConfigTest`). Mock or register fake core-api services: `BGSApi` throws when BGSCore isn't loaded.
