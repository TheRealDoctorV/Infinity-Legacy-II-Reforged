# Contributing

Reforged is an unofficial community project under active development. Please discuss large changes in an issue before starting them.

## Reporting a problem

Use the bug-report form and include the pack revision, Minecraft/NeoForge versions, whether the issue occurs in singleplayer or multiplayer, steps to reproduce, and the expected and actual behavior. Include relevant log excerpts or screenshots when useful. Remove credentials, private addresses, and personal information from attachments.

This repository is an incomplete source snapshot; it does not currently provide a one-command installation. State which development build and dependencies you tested with.

## Proposing a change

1. Make a branch for one focused change.
2. Preserve existing quest IDs and progression references unless the change explicitly requires a migration.
3. Preserve authorship and license notices. Only contribute material you have permission to share here.
4. Validate modified data files and test relevant gameplay in a separate instance. For multiplayer behavior, test both sides.
5. Explain the problem, resulting behavior, and validation in the pull request. State any checks you could not perform.

Do not commit worlds, player data, logs, credentials, launcher accounts, third-party JARs, or machine-specific deployment scripts. A merged source change does not automatically deploy to a server.

## Current testing conventions

- Use Minecraft 1.21.1 and the documented NeoForge baseline.
- Run automated graphical tests muted and without taking control of the user's desktop.
- Keep bosses' own death animations instead of replacing them with generic ragdolls.
- Treat tick-acceleration exclusions being disabled as a development setting, not settled release balance.
