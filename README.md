# OnceCraft

A Minecraft 1.20.1 (Forge) mod that lets each player craft every configured
machine **only once**. After the first successful craft, the crafting result
slot shows a "Cannot craft" marker instead of the machine, so a second one
can never be taken out of the grid.

## How it works

- The first time a player crafts a restricted item, it is recorded for that
  player (persistent, survives respawns).
- When the crafting grid would produce a restricted item that the player has
  already crafted, the result slot shows a barrier marker named
  "Cannot craft" (with the item's name in its tooltip), plus an action-bar
  message. The marker cannot be picked up or shift-crafted.
- Autocrafting is covered too (since v0.2.0): a world-wide record tracks
  every restricted item ever crafted. AE2 pattern providers refuse to push
  a pattern that would produce an already-crafted item again (both
  crafting patterns for the molecular assembler and processing patterns
  for machines), recipe-based crafters such as the molecular assembler
  itself produce nothing for it, and an item first made by autocrafting
  also blocks later hand crafting. AE2 is optional — without it, the rest
  still works.

## Configuration

`config/oncecraft-common.toml` — split into `[general]` and `[targets]`
sections with explanatory comments, so it stays easy to edit by hand:

- `enabled` — master switch.
- `blockAutoCraft` — when true (default), the autocraft restrictions
  above are active.
- `ae2Machines` / `mekanismMachines` — the default per-item target
  lists: the AE2 / Mekanism machines a base normally needs only one of
  (ME controller, drive, molecular assembler, metallurgic infuser,
  enrichment chamber, ...). Machines that are normally built several
  times — inscribers, chargers, factories, tanks, multiblock parts,
  decorative blocks — are not on the lists and stay freely craftable.
- `extraItems` — your own additions: item ids restricted from any mod,
  block or not.
- `targetMods` — mod ids whose items are *all* restricted. Empty by
  default; add a mod id for the broad behaviour.
- `excludePatterns` — glob patterns (`*` matches anything) over the full
  item id; matching items are never restricted. The defaults exclude all
  cables and Mekanism's transmitters (mechanical pipes, pressurized tubes,
  logistical transporters, thermodynamic conductors, universal cables) and
  Mekanism bins, because those are crafted in stacks.
- `onlyBlocks` — when true (default), `targetMods` only covers block
  items, so materials and components from those mods stay freely
  craftable.

## Commands

- `/oncecraft list` — show your recorded machines, plus the world-wide
  autocraft records.
- `/oncecraft reset` — clear all records (yours and the world-wide ones).
- `/oncecraft reset <item>` — clear one item's record.

## 日本語

設定した機械を、プレイヤーごとに **1回だけ** クラフトできるようにする
MOD です（Minecraft 1.20.1 / Forge）。

- 対象の機械を初めてクラフトすると、そのプレイヤーに記録されます
  （リスポーンしても残ります）。
- 2回目以降は、クラフト結果のスロットに機械ではなく
  「クラフトできません」というバリアのマーカーが出ます（ツールチップに
  機械名、画面下にもメッセージ）。マーカーは持ち出したり
  Shift+クリックで一括クラフトしたりできません。
- 対象は config で指定できます。デフォルトは「1台で足りる」Mekanism と
  Applied Energistics 2 の機械をブロックごとに列挙したリスト方式で、
  刻印機やチャージャー、工場系やタンク、マルチブロックの構成パーツ
  みたいな「何台も作るもの」は対象に入っていません。ケーブル類と
  Mekanism のパイプなどの伝送系、それと Bin も除外してあります。
- 対象は作業台とインベントリ内の手作業クラフトに加えて、自動クラフトも
  対象です（v0.1.1から）。ワールド全体の記録を持っていて、一度作られた
  機械は AE2 のパターンプロバイダがパターンを実行しなくなります
  （分子組み立て機向けのクラフトパターンも、機械に送る加工パターンも
  両方）。分子組み立て機が直接作る場合も作れません。自動クラフトで
  先に作られた機械は、そのあと手作業でも作れなくなります。
  AE2 が入っていない環境でも、それ以外の機能はそのまま動きます。
- 記録の確認とリセットは `/oncecraft list` / `/oncecraft reset` で
  できます（自動クラフトの記録も一緒に表示・消去されます）。

## License

MIT — see `LICENSE`. Author: Zero_Pb.
