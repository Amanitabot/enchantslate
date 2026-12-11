# Changelog

## 1.1.0 — 2026-12-11

Minecraft 26.1.2 / NeoForge 26.1.2.130 / Java 25.

### Fixed

- Slate enchanting no longer applies vanilla's `max_cost` ceiling.
  Feather Falling IV (max cost 29) and Projectile Protection IV (max cost 27)
  were being filtered out at a level 30 table; every allowed slate enchantment
  is now eligible at high table levels.

### Changed

- Utility Slate animation: the first frame now holds for **35 ticks**
  (previously 17), followed by its five one-tick frames.
- Looting Slate animation: the first frame now holds for **34 ticks**
  (previously 17), followed by its six one-tick frames.

### Added

- Added the Enchant Slates project icon.
