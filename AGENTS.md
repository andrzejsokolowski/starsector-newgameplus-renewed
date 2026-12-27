# New Game Plus - Renewed

These instructions apply to this repository, including when it is opened without the parent mod workspace.
The workspace `AGENTS.md` one folder up still governs releases, packaging, Git identity and communication.

## Venolio

Tasks, history and test lists: the **New Game Plus - Renewed board** in the author's Venolio app
(space Local files, page Starsector mods), database `30c08ae7-bd7d-4a2f-883b-5648ca84a0cc`. Ticket
ids start with NGP. The design and every decision the author made: Claude Information page "New Game
Plus - Renewed: design" (`d9360167-4aa0-4cfb-b67b-5ce26b7e026c`). Sister mod: Rule Book - Renewed
(board RBR). Venolio shows no ticket numbers yet, so find a ticket by its title. Read the board with
`query_database` on the database id above, and open a ticket with `fetch` or `get_page`. Notion is
no longer used (since 2026-12-08). The Venolio tools (`mcp__venolio__*`) are deferred: load them
with ToolSearch first.

## Licence and clean room

Unofficial New Game Plus (Originem): Andrzej got the author's yes to continue its work and said on
2026-11-10 that its code and art may be used here too. Its licence still reads "DO NOT copy entirely.
All rights reserved", so take only parts, credit Originem in the file and in CREDITS, and change the
CC0 licence line of the forum post for anything taken. Nothing of it is used so far. StarterPack
(Andrzej's own mod) may be reused freely.

## Build

`./gradlew releaseZip` compiles against the game and LunaLib (`gradle.properties` names the game
folder), runs the checks and writes `NewGamePlusRenewed.zip` in this folder. `checkSkillScripts` fails the
build when a .skill file names a class of this mod that was not compiled (the game stops at start).

## Layout

- `Career` - lifetime career points in `saves/common/ngp_renewed/career.json`. Never spent. Per save:
  highest level paid, points earned, fraction carried. `pay()` applies Rule Book - Renewed's multiplier
  from sector memory `$rbr_ngpMultiplier` (float, default 1).
- `WipeSwitch` - the LunaLib switch `ngp_wipeProgress` "Wipe all progress" (1.1.0, NGP-32). LunaLib has no
  button field, so it is a switch the mod turns off again: it writes `false` to
  `saves/common/LunaSettings/ngp_renewed.json` and calls `SettingsCreator.refresh`, and wipes only once
  LunaLib reads it as off (else it would wipe at every start). `Career.wipe()` deletes career.json, as on a
  fresh install: a loaded save pays its levels again and achievements still done in Achievements - Renewed
  pay again (its own switch wipes those). Saves keep points spent and items bought. Runs from the listener
  (main menu or campaign) and once at startup.
- `SaveState` - per save, a plain map in sector persistent data `ngp_renewed_state`: save id,
  points spent (the budget is `Career.total()` minus that, so points earned in this game count at once:
  0.7.5, Andrzej saw 0 to spend with 167 career points; `budgetBase` is still written but unused), purchases per item, delivery bay cargo, the Ledger entity.
- `CampaignScript` (transient, real-time 1 s) - pays levels (`LevelTracker`) and places the Ledger
  (`LedgerSpawner`) once no dialog is open.
- `data/campaign/ngp_store_items.csv` - every store item. Kinds: story_points, skill_points, levels,
  credits, commodity, special_item, perk (a hidden player skill), and since 1.2.0 ship (target = a variant id;
  the ships join the fleet at once, they cannot wait in the delivery bay), weapon and fighter (target = a
  weapon or wing id; to the delivery bay). `stock` -1 = no limit per game. Column `requiresAchievement` (1.2.0,
  for Gladiator Society - Renewed's tab): an Achievements - Renewed id, `a|b` = either; the item shows only once
  it is done in the profile (`StoreCatalog.visible`), and `StoreCatalog.tabs()` lists only tabs with an item
  showing. Other mods' rows merge by id (Gladiator Society - Renewed ships `gsr_store_*` rows in its own CSV).
  The Armory tab (kind weapon_pack, one per faction) is built in code from the loaded factions, not the CSV.
  Every colony item (an id in `ItemEffectsRepo.ITEM_EFFECTS` or tag `colony_item`: vanilla, AoTD Tenebrian,
  UAF Auroran...) is added to Rare by `StoreCatalog.addColonyItems` on every game load, 1 per game, price
  10 + base value / 25000, 10 to 60. Never scripted items: `StoreCatalog.scripted` skips the Wormhole Anchor
  and every `mission_item` (0.9.0, Andrzej: buying an anchor "will crash the game"). The line names at most
  three buildings, then "and N more" (some mods list hundreds). Item descriptions say plainly what the item does: no flavor lines
  (Andrzej, 2026-11-11: "PLEASE REMOVE EVERY FLUFF TEXT"). American spelling.
  Kind peerless_point goes through `compat/PeerlessRenewedBridge` when Peerless Skills - Renewed is on
  (`PeerlessData.addPoints`), else `compat/PeerlessBridge` (the original Peerless Skills; its jar is gone, so
  `stubs/` holds a compile-only copy of its API, never packaged). requiresMod `a|b` = either mod. Cargo goes to the delivery bay and
  reaches the player through a loot screen (never straight into cargo).
- Tab Mod Integration (1.3.0): CSV rows `mod_*`, each with `requiresMod`. Kinds fishing_level
  (`compat/CrabShackBridge`, player memory `$cs_playerFishingLevel`, cap 10), uaf_coins (`UafBridge`,
  `KeycardManager.addPoints`), gambling_tokens (`GamblingDenBridge`, `TokenBank`)
  apply at once; the rest are commodity / special_item rows. A special_item target may carry the item's data after a
  colon: `sms_construct:sms_PlayerCreated_` is Ship Mastery System's blank construct (1.4.0; it replaced a kind that
  gave XP to the flagship, which the author called convoluted), `rat_artifact:<id>` a Random Assortment of Things artifact. Special items are added
  one at a time: Crab Shack's Loot Box picks its prize per stack, so a stack of 3 would hold 3 of the same.
  The author picked the list on 2026-12-26 and turned down Exotica Technologies, Vulpoids and From Zero's Fractal
  Fragments, and had the two Exiled Sector rows removed on 2026-12-27, the day the author added the Pocket I.C.B.M, Mindjack, Loot Boxes and three artifacts. These rows use the other mods' own art, so `checkReleaseFiles` skips their icon paths.
- `feats/Feats` - `data/campaign/ngp_feats.csv` (id, name, points, requiresMod, memory sector|player,
  flag, check flag|equals|skill, value). Flag may join keys with & (all) or | (any). getBoolean also
  reads the text "true" that rules.csv stores. Paid once per PROFILE: `Career.payFeat` marks `feats.<id>` in career.json in the same write.
  `OmegaBattleListener` sets `$ngp_defeatedOmega` (the game has no flag for it).
  Every feat is an achievement in Achievements - Renewed (required since 0.6.0), registered from
  code in onApplicationLoad as `ngp_<feat id>` with `FeatAchievement` as its check. Column `shared`
  names another mod's achievement with the same condition (Rule Book's `rbr_atg` and so on); when it
  exists the feat registers none of its own. Feats sit in their mod's tab (`tab` = mod name) or the
  `vanilla` tab, never an NGP tab.
  Feat names and hints are Andrzej's own (0.8.3, from his Achievements - Renewed 0.5.1 review), many
  of them jokes on purpose: copy his words exactly, fix only typos, and ask him before changing a name. Every word of a name
  starts with a capital letter (0.8.4, ACR 0.5.2).
- `feats/Rewards` (0.7.0, Andrzej: "Aren't achievements feats?") - EVERY achievement in
  Achievements - Renewed pays once per profile, except Rule Book challenges (`rbr_challenge_*`, or
  category Challenges of `rulebook_renewed`), which pay nothing. Points: the feat's points, else
  `data/campaign/ngp_achievement_points.csv`, else 5. `FeatPayer` (listener) pays at once,
  `Rewards.check` in CampaignScript pays anything done but unpaid. Paid ids sit in career.json
  `achievements`; the old `feats` map still counts.
  `PointsLine` (0.8.2) is the Achievements - Renewed 0.5.0 `RewardText`: "+N career points" under every
  achievement, the same text as a feat's own reward so it shows once. The Omega feat shares `acr_win_omega`
  since 0.8.2; `Rewards.alreadyPaid` also counts a feat paid under its own `ngp_` id, so a feat that starts
  sharing never pays twice.
- Rule Book - Renewed's achievement `rbr_ngp_ledger` ("Use a consumable item") reads sector memory
  `$ngp_usedConsumable` (set by `ShipItems.apply`, 0.7.2) and, for older versions, the hull mod id
  `ngp_ledger_refit`. Never rename either.
- `store/StorePanel` (0.7.5 rebuild) - the store screen, about 86% of the screen. Built like Achievements -
  Renewed's screen: per tab a container panel made once with a scrolling TooltipMakerAPI (smooth wheel
  scrolling) holding a content panel of labels; hidden tabs are moved off screen. Tabs, rows, icons and
  buttons are drawn in renderBelow and hit-tested in advance() from `Mouse` state, reading the content
  panel's real position each frame. No ButtonAPI: in 0.7.4 the tab buttons drew but never got clicks.
  Each row is as tall as its description needs (measured in a panel never shown), at least 84.
  `delegate()` is a separate object so advance runs once a frame.
- `ships/` - the Shipyard items (special items with a right-click dialog). S-mod slots and stat boosts
  are variant tags read by the permanent hull mod `ngp_ledger_refit`; extra OP is the hull mod
  `ngp_ledger_rails` (`ExtraOpHullMod`) with negative OP cost. It must be a NORMAL hull mod (`addMod`), never
  a permanent one: the game skips the OP cost of permanent and built-in hull mods
  (`HullVariantSpec.computeHullModOPCost`), so up to 1.2.0 it gave no OP (1.2.1, player report). Its
  `canBeAddedOrRemovedNow` is false, which the refit screen, Strip and autofit all respect. `SaveState` records
  each ship's work by member id and `ShipItems.sync` puts it back if a refit drops it (and turns a permanent
  copy into a normal one).
- `perks/` - perks (Perks tab), hidden `npc_only` skills on the player under the aptitude `ngp_perks`
  (aptitude_data.csv, skill `aptitude_ngp_perks`). `StoragePerk` plus the classes in `Perks`. With
  Second-in-Command enabled, `Perks.showInSecondInCommand` removes `npc_only` at load so SiC lists them on
  its Non-Executive Skills page (it skips npc_only skills and aptitudes); without it they stay hidden so
  the vanilla screen never sells them for skill points. Last Stand cancels the first lethal hull hit per
  ship per battle (HullDamageAboutToBeTakenListener) and repairs 10% of max hull. Extra Armor is +50/100/200/300
  by hull size. The Fighter Perks tab (0.9.0) holds `ngp_perk_fighter_*`: effect type ALL_FIGHTERS_IN_FLEET
  changes the fighters, ALL_SHIPS_IN_FLEET the carriers (refit time, engagement range). Skill file `scope`
  only uses values vanilla files use. They are under their own aptitude `ngp_fighter_perks` (0.9.2):
  players see the lists as "NG+ Perks" and "NG+ Fighter Perks" (store tabs and SiC rows, Andrzej 0.9.4).
  Second-in-Command draws one row per aptitude and never wraps it; about 11 skills fit, and 15 in one row
  ran past its panel. Perks have no description or author in skill_data.csv: SiC shows those as the
  quote and its attribution ("- Legacy Station"), above the effect line that already says it all.
  An empty cell loads as null and SiC's tooltip calls getAuthor().isBlank() (0.9.2 crashed on hover), so
  `Perks.showInSecondInCommand` sets both to "" at load. Never leave a skill's author null.
- `rules.csv` hands the Ledger's dialog to `LedgerDialog` via `NGP_OpenLedger`.
- Players see the station as **Legacy Station** (0.7.4, Andrzej disliked "the Ledger"); classes and ids
  keep the old `ledger` names so saves load. Its entity type needs the tag `has_interaction_dialog`, or the
  game draws it but never lets the player click it; `LedgerSpawner.fixUp` adds the tag and the name to
  stations in older saves. The hover tooltip needs a `customDescriptionId` (`ngp_legacy_station` in
  data/strings/descriptions.csv): without one the game shows no tooltip for a custom entity. Sector entity
  memory `$playLocationMusicDuringEnc` keeps the system's music during the visit. fixUp sets both too.
