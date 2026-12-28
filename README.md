# Reef · Deep Sea Bubble Factory

Reef is a landscape puzzle game for Vivy. Drag a bubble back to launch it and tap in flight to split it or trigger a pulse. Rescue jellyfish and earn stars across twelve levels.

The [game source](https://github.com/a1623040547-source/vivy-reef/tree/de04e8466e4f43e24538e5ee7faaad3e013c4ad1/application/skills/reef) lives on `test/skill-composition`. The default branch contains only this guide.

## Run the example

Use a Vivy host that supports composition version 1, `SkillUserSpace` and `SkillPages.launchActivity`. Import the linked revision through Skill Creator, review the changes and build the update. Open **Deep Sea Bubble Factory** in Applications.

The [manifest](https://github.com/a1623040547-source/vivy-reef/blob/de04e8466e4f43e24538e5ee7faaad3e013c4ad1/application/skills/reef/skill.json) exposes two chat actions. `status` reads local progress and `play` requests a launch. The standalone app has a separate save.

On first access, Reef copies legacy preferences and scores from `skill.reef` into separate stores and keeps the original records. Check both scores and settings after an upgrade. Keep personal saves out of Git.
