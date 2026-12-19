# BGSReputation

[![CI](https://github.com/Battlegrounds-Development/reputation/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Battlegrounds-Development/reputation/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/Battlegrounds-Development/reputation?sort=semver&display_name=tag)](https://github.com/Battlegrounds-Development/reputation/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Battlegrounds-Development/reputation/total)](https://github.com/Battlegrounds-Development/reputation/releases)
![Paper](https://img.shields.io/badge/Paper-1.21.8-blue)
![Java](https://img.shields.io/badge/Java-21-orange)

Tracks each player's reputation with the Battlegrounds dealers (traders). Reaching reputation thresholds grants per-dealer permissions, and the values are exposed to other plugins through PlaceholderAPI.

## Download

**[⬇ Download the latest release](https://github.com/Battlegrounds-Development/reputation/releases/latest)**: grab `BGSReputation-<version>.jar` from the release's Assets.

- Release candidates (`-rc.N`) are listed on the [Releases page](https://github.com/Battlegrounds-Development/reputation/releases) as pre-releases.
- Every pull request's CI run also attaches a test jar; the link is in the PR's "BGS CI" comment.
- Release jars carry [build provenance](https://github.com/Battlegrounds-Development/reputation/attestations). Verify with `gh attestation verify <jar> -R Battlegrounds-Development/reputation`.

## Requirements

| | Version |
|---|---|
| Server | Paper 1.21.8 |
| Java | 21 |
| [BGSCore](https://github.com/Battlegrounds-Development/core/releases/latest) | 1.0.0+ |
| [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) | 2.12.2+ |

## Installation

1. Install the plugins listed under Requirements.
2. Drop `BGSReputation-<version>.jar` into `plugins/` and restart the server.
3. Edit `plugins/BGSReputation/config.yml`:
   - `traders`: the dealer ids players can earn reputation with.
   - `permissions.<dealer>`: permissions granted once a player's reputation with that dealer reaches `min`.
   - `conversion.buy-rate` / `sell-rate`: reputation earned per unit of currency on trades.
   - `messages` and `sounds` for gain/loss feedback.

   Player data is stored in `plugins/BGSReputation/reputation.yml`. Apply config changes with `/reputation reload`.

## Commands & permissions

All commands require `reputation.use`. The command is also registered as `/bgs reputation` through BGSCore.

| Command | Permission | Description |
|---|---|---|
| `/reputation add <player> <dealer> <amount>` | `reputation.use` | Add reputation |
| `/reputation remove <player> <dealer> <amount>` | `reputation.use` | Remove reputation |
| `/reputation set <player> <dealer> <amount>` | `reputation.use` | Set reputation |
| `/reputation view <player> <dealer>` | `reputation.use` | Show a player's reputation |
| `/reputation tradebuy <player> <dealer> <amount>` | `reputation.use` | Grant reputation for a purchase (uses `buy-rate`) |
| `/reputation tradesell <player> <dealer> <amount>` | `reputation.use` | Grant reputation for a sale (uses `sell-rate`) |
| `/reputation reload` | `reputation.use` | Reload `config.yml` |

### Placeholders

| Placeholder | Value |
|---|---|
| `%reputation_<dealer>%` | The player's reputation with `<dealer>` (`0` if none) |

## Building from source

```bash
export GITHUB_TOKEN=$(gh auth token)   # GitHub Packages needs a token with read:packages, even for public packages
./gradlew build                        # jar in build/libs/
```

The build uses the shared [BGS Gradle conventions](https://github.com/Battlegrounds-Development/build-logic/blob/main/docs/gradle-conventions.md).

## Releasing

Versions come only from git tags (SemVer). On `main`:

```bash
git tag v1.2.0 && git push origin v1.2.0        # or v1.2.0-rc.1 for a release candidate
```

CI builds, tests, attaches the jar to a GitHub Release, and attests its provenance.
