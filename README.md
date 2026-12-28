# Reef · Deep Sea Bubble Factory

Reef is a landscape puzzle game for Vivy. Drag a bubble back to launch it and tap in flight to split it or trigger a pulse. Rescue jellyfish and earn stars across twelve levels.

The [game source](application/skills/reef/) is on `dev`. Use the Git commit to identify a specific build of Reef 1.0.0.

## Run the example

In a [Vivy](https://github.com/a1623040547-source/Vivy) source project, send this request in chat. Review the changes before installing the updated host. Native Skills run with Vivy’s permissions.

> Add Reef (Deep Sea Bubble Factory) from https://github.com/a1623040547-source/vivy-reef

The host must support composition version 1, `SkillUserSpace` and `SkillPages.launchActivity`. After the update, open **Applications → Deep Sea Bubble Factory**.

The [manifest](application/skills/reef/skill.json) exposes two chat actions. `status` reads local progress and `play` requests a launch. The standalone app has a separate save.

On first access, Reef copies legacy preferences and scores from `skill.reef` into separate stores and keeps the original records. Check both scores and settings after an upgrade. Keep personal saves out of Git.

## License

Original work is available under [MITNC-1.0](LICENSE). It excludes certain parties and is not OSI-approved. Third-party terms still apply.
