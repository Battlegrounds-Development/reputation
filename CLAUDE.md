# reputation (BGSReputation)

BGSReputation is a Paper 1.21.8 plugin for the Battlegrounds (BGS) server. It tracks each player's reputation with named traders (dealers), grants permissions when reputation passes configured thresholds, and exposes `%reputation_<dealer>%` through PlaceholderAPI. Admins, the console and other plugins change reputation with `/reputation` (also `/bgs reputation`, via BGSCore).

Depends on BGSCore (core-api `1.0.0`, `compileOnly`) and PlaceholderAPI.

Build and test (Java 21; GitHub Packages needs a token):
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export GITHUB_ACTOR=<github-user> GITHUB_TOKEN=$(gh auth token)
./gradlew build    # compile, tests, Checkstyle, plugin.yml validation, jar (BGSReputation-*.jar)
```

Knowledge files:
- `.claude/knowledge/architecture.md`: classes, data files, threading, lifecycle
- `.claude/knowledge/decisions.md`: settled owner decisions for reputation
- `.claude/knowledge/gotchas.md`: known pitfalls with file:line
- `.claude/knowledge/conventions.md`: org-wide conventions (same in every repo)
