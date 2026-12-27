# Changelog

## v1.4.0

### HUD and profiles

- Added **Boss Bar** to the static HUD settings. It stays visible by default in all built-in profiles.

### Performance

- When a HUD update both hides and shows components, Immersive HUD now sends a single packet.

## v1.3.0

### HUD and profiles

- **Abilities** are now a dynamic HUD component. You can show them during combat, while holding a ranged or melee weapon, or when holding a weapon with at least one rune assigned to an ability slot (`HAS_ASSIGNED_RUNE`).
- Both `BALANCED` and `IMMERSIVE` profiles hide **Abilities** by default and show them during combat or when `HAS_ASSIGNED_RUNE` is active.
- `IMMERSIVE` also shows the hotbar, reticle, health, mana, and compass during combat.
- `BALANCED` shows the reticle while holding a placeable block or decoration. With `HOLDING_BUILDING_BLOCK`, placeable consumables also show the reticle while you crouch.
- `TARGET_ENTITY` shows the reticle when the targeted entity offers an interaction, such as taming an animal or boarding a boat.
- Updated **Oxygen** icon.

### Configuration screen

- The configuration screen opens on a player's first join with the mod enabled with a welcome overlay that introduces the mod and shows how to reopen the screen with `/ihud config`. Server administrators can turn this off with `OpenConfigOnFirstJoin` in `config.json`.
- Renamed the tabs to **Profiles** and **Customize**, and added tooltips to both tabs and all trigger names.
- Added language support for Spanish, French, Brazilian Portuguese, Russian, Turkish, Ukrainian, and Simplified Chinese.
- The configuration screen only pauses private singleplayer sessions.
- Enable the experimental crouch + open map shortcut with `configShortcut.enabled` in the global configuration. Opening the map without crouching works as usual.

### Server configuration

- Set `DefaultProfile` to choose the starting profile for new players. With `CUSTOM`, the mod uses the server's HUD defaults. Existing player settings are preserved.
- Player configuration files store only the profile name for built-in presets. Custom configurations retain their HUD settings, and older files still load.
- `HideDelayMs` now controls both the initial HUD grace period and the delay after a trigger stops. Older files still load, and `InitialHudGraceMs` is removed on the next save.
- A zero delay now also applies to combat and keeps timed triggers visible for the current update only.
- `IntervalMs` accepts 200–1000 ms. 
- `ReticleTargetRange` accepts values greater than 0 and up to 24, with a fallback of 8.
- Bar `thresholds` are clamped to 0–100.

### Compatibility and performance

- Updated to Hytale API `0.8.1` and migrated the build to Maven.
- Updated NPC combat detection to use Hytale's new `NPCComponent`.
- Adapted HUD updates and asynchronous player configuration saves to the updated Hytale server scheduler.
- Classifies melee and ranged weapons by their attack interactions, including modded weapons. Reuses the classification for both weapon types and keeps held-item states separate from timed triggers.
- Uses the NPC spatial index to find nearby combat candidates, reuses the player's look direction for visibility checks, and skips redundant target and attack checks.
- Runs only the detectors needed by active rules on hidden HUD components. Reuses immutable profile and rule definitions while keeping each player's configuration independently editable.
- Saves configuration files atomically. Player saves use snapshots and revision tracking, and failed disconnect saves are retried at shutdown.

## v1.2.9

**Features**
* Added `HOLDING_BUILDING_BLOCK` trigger for the reticle. Shows the reticle while holding a placeable blocks.

**Technical Changes**
* Update to Hytale API 0.7.7

## v1.2.8

**Technical Changes**
* Update to Hytale API 0.7.0
* Migrated reticle block lookup to ChunkStore API
* Migrate combat line-of-sight raycast to ChunkStore API
* Removed redundant log level parameter from combat scanner
* Detect firearms as ranged weapons through Gun_Attack interaction

## v1.2.7

**Technical Changes**
* Update to Hytale API 0.6.0
* Adapted the combat signal scanner to new NPC support components
* Updated interactable block detection for Hytale API 0.6.0
* Migrated held-item and interaction detection to authoritative ECS state
* Restored `HOTBAR_INPUT` detection

**Features**
* Added support for the new `Abilities` static HUD component

## v1.2.61

**Features**
* Changed in game plugin image

## v1.2.6 - Hytale 0.5.2

**Features**
* Updated available and default triggers of dynamic components
* Added in game plugin image
* 
**Technical Changes**
* Update to Hytale 0.5.2

## v1.2.5 - Hytale 0.5.1

**Technical Changes**
* Update to Hytale 0.5.1

## v1.2.4 - Hytale 0.5.0 + IN_COMBAT trigger

**Features**
* Added new dynamic trigger IN_COMBAT. Activates when a hostile npc is in front of player or a npc is attacking player
* Now world pauses when config UI is open
* When joining a world the HUD will remain visible for a brief moment before applying the HUD visibility configuration.
* Changed `ammo` to dynamic component with default rules `HOLDING_RANGED_WEAPON` and `IN_COMBAT`

**Technical Changes**
* Updated to Hytale 0.5.0
* Replaced deprecated method getActiveHotbarItem with IntentoryComponent.getItemInHand
* Removed obsolete commands: status, profile, toggle and rules
* Extensive refactor: code cleaning, improved logic and readability

## v1.2.3 - Technical update + added StatusIcons to dynamic components + Config UI redesign

**Features**
* Added StatusIcons to dynamic component catalogue, associated to trigger 'HOTBAR_INPUT'. However, doing so, I've found that the component cannot be hide using Hytale API (Am I doing something wrong? Maybe is it a bug from Hytale API?). Further testing and analysis will be required.
* Minor tweaks to **'Immersive'** profile to reduce even more hud visibility.
* Redesigned config UI. Final version? Maybe, probably, I don't know, but I like it more this way. :)

**Technical Changes**
* Extensive refactor and code cleaning to avoid duplication, remove dead code, improve logic and readability, etc...

## v1.2.2 - Technical update + new trigger BLOCKING_ATTACK

**Features**
* Added new trigger `BLOCKING_ATTACK` associated to `reticle` component

**Technical Changes**
* Extensive refactor and code cleaning, simplified package structure, removed redundant logic and renamed classes, improved structure, profiles, commands, and more maintainable runtime system focused on performance and flexibility

## v1.2.1 - Technical update

**Features**
* Added new trigger: PLAYER_IDLE, activates when player is not moving
* Added new trigger: PLAYER_SLEEPING, activates when player is sleeping

**Technical Changes**
* Core:
  * Refactored dynamic HUD system to use a unified rules-based model
  * Cleaner and more predictable behaviour across components
* Dynamic Rules & Triggers:
  * Improved trigger consistency and naming
  * Better alignment between runtime context and rule evaluation
  * Reduced duplication in trigger sources (packet vs tick)
* Configuration:
  * Refactored configuration architecture
  * Cleaner separation between GlobalConfig and PlayerConfig
  * Improved config copying and default propagation
  * Automatic sanitization and missing entry recovery
  * Standardized rules handling
  * Ensured all dynamic components always have entries
* Runtime & Performance:
  * Improved HUD update pipeline
  * Clear separation between:
    * per-tick evaluation 
    * throttled reticle scanning
  * Reduced unnecessary processing and clarified tick responsibilities
  * Better state tracking
  * Cleaner handling of held item detection
  * Reduced redundancy between packet-driven and snapshot-based systems
* Code Quality:
  * General refactoring and clean-up
  * Reduced code duplication
  * Improved naming consistency
  * Better separation of responsibilities (config, runtime, UI)

**Bug Fixes**
* Trigger logic `CHARGING_WEAPON` reticle not hiding when hotbar swap interrupt charging weapon
* Trigger logic `HOTBAR_INPUT` missing first slot swap

## v1.2.0

**Features**
* Added Oxygen bar to dynamic components
* Added threshold configuration for HUD bar components (`health`, `stamina`, `mana` and `oxygen`)
* Removed triggers: `HEALTH_LOW`, `HEALTH_CRITICAL`, `STAMINA_LOW`, `STAMINA_CRITICAL`, `MANA_LOW` and `MANA_CRITICAL`
* Config UI redesign (still a WIP)

## v1.1.0

**Features**
* Added Config UI. Run command `/ihud config` to configure the mod using custom ui interface.

**Bug Fixes**
* Fixed compatibility issue with the latest game version. // 2026.03.26-89796e57b

## v1.0.3

**Features**
* Added more rules related to player movement status: `PLAYER_SWIMMING`, `PLAYER_FLYING`, `PLAYER_GLIDING`, `PLAYER_JUMPING`, `PLAYER_CROUCHING`, `PLAYER_CLIMBING`, `PLAYER_IN_FLUID`, `PLAYER_ON_GROUND`, `PLAYER_FALLING`, `PLAYER_SITTING` and `PLAYER_ROLLING`

**Technical Changes** 
* Improved config file system (sorry guys but if you are not using the default configuration you will need to customize your configuration again)
* Centralized all HUD component definition (Ex. config key, default visibility and default rules) in one class to make it easier to maintain and more stable

**Bug Fixes**
* Fixed bug with packet_watcher not detecting the item in hand properly and not releasing `CHARGING_WEAPON` rule

## v1.0.2

**Technical Changes**
* Added method getPluginVersion to get plugin version from manifest and pass it to GlobalConfig 

## v1.0.1

**Technical Changes**
* Removed rule `ALWAYS_HIDDEN` and all the related logic. To get the same behaviour for a component, simply toggle its visibility to hide and clear all its rules

## v1.0.0 - Initial release

**Features**
* Hud visibility framework
* Dynamic Hud visibility based on triggers
* Quick configuration using profiles

**Commands**
* `/ihud status` : check ihud player configuration
* `/ihud toggle` <component> <action> : toggle hud components. actions: (show|hide)
* `/ihud rules` <component> <action> <rule> : list, clear, add or remove rules from dynamic hud components. actions: (list|clear|add|remove)
* `/ihud profile` <profile> : apply quick setup. profiles: (default|immersive|disabled)
