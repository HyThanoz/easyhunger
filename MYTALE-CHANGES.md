# MyTale changes to EasyHunger

This is a modified version of EasyHunger by haasapenas (based on 1.2.4, upstream commit `35c8e29`,
2026-03-27), itself based on Hungry by Aex12. The original repository (github.com/haasapenas/EasyHunger)
is no longer public; its full history is kept in this repository. It runs on
the MyTale Hytale server (mytale.es). It is distributed under the same license as the original, the
GNU Affero General Public License v3.0 (see `LICENSE`). The source of every version that runs in
production is published in this repository; the exact commit of each one is tagged `mytale-<version>`.

All changes are by MyTale (HyThanoz). This repository has one commit per published version. Summary:

| Version | Date | Change |
|---|---|---|
| 1.2.4 → 1.5.8 | before 2026-09-29 | Work done before this repository used git, ports to newer Hytale versions, `DisabledWorlds` and the staff panel `/ehconfig`, among others |
| 1.5.9 | 2026-09-30 | Fixes: Starving removed when leaving 0, HUD resend, range checks and apply-on-blur in the config panel |
| 1.5.10 | 2026-10-02 | Chat messages in Spanish through a shared `ChatStyle` |
| 1.5.11 | 2026-10-03 | Staff panel restyled with the MyTale UI tokens |
| 1.5.12–1.5.15 | 2026-10-03 | Dead code removed, constants named, thirst only counts real drinks, world gate respected everywhere, logging fixes, `/eh addall` uses the value it is given, biome priority fix |
| 1.5.16–1.5.18 | 2026-10-05 | Values panel layout, player and staff texts in Spanish, English and Portuguese |
| 1.5.19 | 2026-10-10 | `DisabledWorlds` accepts a prefix wildcard (`instance-Name*`) and is editable in the panel |
| 1.5.20 | 2026-10-14 | New "bars" HUD style (`HungerBar.ui`, `WaterBar.ui`, `RuneLayout`); the config panel reports rejected values |
| 1.5.21 | 2026-10-14 | Bar textures redrawn |
| 1.5.22 | 2026-10-19 | The values panel opens one step later (`AperturaDiferida`), so the client does not get stuck on "Loading..." |
| 1.5.23 | 2026-10-19 | Bar textures flipped vertically (tip on top) |
| 1.5.24 | 2026-10-20 | Plates and soups that use the drink chain now restore hunger when they are listed as food (`ConsumableKind`) |
| 1.5.25 | 2026-10-20 | `/eh addall` sends juices and other drinks to Drinks by name |
| 1.5.26 | 2026-10-20 | Shared `Lang` piece updated (language chosen in MytaleComunidad) |
| 1.5.27–1.5.29 | by 2026-11-18 | Low hunger/thirst warnings (`AvisoNivelBajo`: notification and sound when the level drops below the Hungry/Thirsty threshold and again at `CriticalWarningThreshold`; config `LowWarningsEnabled`, `CriticalWarningThreshold`, `WarningSound`), new `/eh avisos` to turn them off per player (`WarningsOff` in the player prefs). Input validation (`utils/Entrada`): NaN/Infinity rejected in `/hset`, `/tset`, the components and the values panel; panel values limited to 0–1000; inventory slot index checked; the panel re-checks `easyhunger.config` on every action. 3 s cooldown on `/eh hide`, `/eh show` and `/eh avisos`. Per-player state forgotten on disconnect. Player name colour in chat set to green |
| 1.5.30 | 2026-11-25 | Fixes from the MyTale audit. With `ThirstEnabled=false`, hunger is refilled on respawn again and Nourished works (thirst is optional in `OnDeathSystem`/`WellFedSystem`; Hydrated is removed). Values panel saves an item value when the field loses focus, not on every key. A drink set to 0 restores nothing (it used to fall back to 15). Values loaded from `HungerConfig.json` are range-checked (invalid ones go back to the default with a WARNING); negative drain amounts are ignored. Safe zones use the player's real world (`PlayerRef.getWorldUuid`) and the spawn area only protects in the spawn's world. Pending config saves are awaited on shutdown. `ServerVersion` set to `>=0.7.7 <0.8.0`. Removed `Condition_Consume_Drink.json` (identical to the vanilla asset) and the Hytalor patches in `Server/Patch/` (not applied on MyTale) |
| 1.5.31 | 2026-11-25 | More audit fixes. With `ThirstEnabled=false` the waterskin and water bowl recipes are really removed: it now runs in `start()` (in `setup()` the recipes were not loaded yet) through the public `CraftingRecipe.getAssetStore().removeAssets`, instead of reflection on a private field. The biome cache drops a world when it is removed (dungeon instances) or its worldgen is cleared, checks the seed, and keeps at most 32 worlds. Food and drink values are copy-on-write maps, safe to read from every world while the panel writes; `"FoodValues"`/`"DrinkValues": null` keeps the defaults |
| 1.5.32 | 2026-11-26 | New `/eh link`, listed in the `/eh` help: it links to this repository, so every player is offered the source of the version they play on (AGPL-3.0 §13) |
| 1.5.33 | 2026-11-26 | Player and staff texts in Spanish, English and Portuguese rewritten without colons or semicolons (chat messages, `/eh link`, values panel labels and tips) |
| 1.5.34 | 2026-12-10 | Port to Hytale 0.8.0 (`ServerVersion` `>=0.8.0 <0.9.0`). Biome detection uses the relocated world generator classes. Eating and drinking use the new vanilla sounds (the old chain would play the bread sound for everything). Health potions, which have their own chain since 0.8.0 (`Consume_Charge_Potion_Health`), still restore thirst and keep the vanilla cooldown, speed and no interruption on damage; the other potions get back the vanilla `ConsumeCooldown` step that the old override dropped. Waterskin, water bowl and flask can also be filled from the new non-regenerating water |
| 1.5.35 | 2026-12-15 | A config file that can not be read (bad JSON, text instead of a number) no longer stops the server from starting: it is renamed to `<name>.json.roto-<date>`, nothing is lost, and the mod starts with the default values and a SEVERE line in the log. `"HungerModifiers"`/`"ThirstModifiers": null` keeps the defaults. Hunger and thirst are marked to be saved after eating, drinking, respawning, switching to Creative and `/hset`, `/wset`, also if the player does not move. `/hset <player>` and `/wset <player>` only ask for their `.set.other` permission, not `.set.self` too |
| 1.5.36 | 2026-12-16 | Config files and saved hunger and thirst now carry a `Version` number (data without it is read as before). Foods and drinks deleted from `Foods.json` or `Drinks.json` no longer come back on every start, and the config files are only rewritten at startup when they are new or come from an older version (the first start with 1.5.36 adds the missing defaults one last time). `/hset` and `/wset` accept values up to `MaxHunger` and `MaxThirst`, not up to 100. The values panel only adds items that exist, ignores unknown tabs and categories, and accepts yes/no words for switches or rejects the value ("si" was saved as false). Cheaper jump and block break checks. Protection messages go to the server log with a limit, and informative messages are no longer logged as warnings. The game mode listener is removed when the plugin is unloaded |
| 1.5.37 | 2026-12-16 | The times of the last jump and the last food or drink block placed are now kept in `HungerComponent` and `ThirstComponent` (in memory, not saved). The `PlayerActionTimes` component and its provision system are removed. No change in costs or cooldowns |
| 1.5.38 | 2026-12-16 | The buff and debuff icons (Nourished, Hydrated, Hungry, Starving, Dehydrated) are no longer drawn in the game's status area: the icon of each bar or ring now shows the state (green plus signs or red minus signs), so it hides together with the bars. `StatusEffectIcon` and `Debuff` are removed from those effects, whose gameplay values do not change, and the icon saved with each player by older versions is removed when they join (`utils/IconosGuardados`). New textures `HungerDebuff` and `WaterDebuff` |

The 1.5.27–1.5.29 source was published after those versions were already running; it was rebuilt from
1.5.26 plus the changes in the production jar, and its compiled classes match that jar's bytecode.

Shared MyTale pieces copied into this mod (`utils/ChatStyle`, `utils/Lang`, `commands/AperturaDiferida`)
are distributed here under the AGPL-3.0 as part of this work.

## Build

```
./gradlew jar
```

Output: `build/libs/EasyHunger-<version>.jar`.
