# Reef · Deep Sea Bubble Factory

Reef is a landscape puzzle game for Vivy. Drag a bubble back to launch it and tap in flight to split it or trigger a pulse. Rescue jellyfish and earn stars across twelve levels.

The [game source](application/skills/reef/) is on `dev`. Use the Git commit to identify a specific build of Reef 1.0.0.

## Run the example

Use a Vivy host that supports composition version 1, `SkillUserSpace` and `SkillPages.launchActivity`. Import the repository revision you want to test through Skill Creator, review the changes and build the update. Open **Deep Sea Bubble Factory** in Applications.

The [manifest](application/skills/reef/skill.json) exposes two chat actions. `status` reads local progress and `play` requests a launch. The standalone app has a separate save.

On first access, Reef copies legacy preferences and scores from `skill.reef` into separate stores and keeps the original records. Check both scores and settings after an upgrade. Keep personal saves out of Git.
