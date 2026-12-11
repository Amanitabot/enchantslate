# Enchant Slates / 附魔石板

A personal NeoForge mod for **Minecraft 1.21.1** built against **NeoForge 21.1.266**.

![Enchant Slates icon](dist/enchant_slate_icon.png)

Craft a themed slate, enchant it at an enchanting table (each slate can only roll its own
small pool of enchantments), then use the enchanted slate in an anvil like an enchanted book
to apply those enchantments to equipment.

## 中文说明

- 目标版本：Minecraft 1.21.1 / NeoForge 21.1.266。
- 每种石板配方：对应基础材料 + 金锭 ×3 + 青金石 ×1，无序合成。
- 空白石板放进附魔台时，只会出现该石板对应的附魔；宝藏附魔也包含在内。
- 附魔后的石板存入 `stored_enchantments`，在铁砧中放在右侧，像附魔书一样给左侧装备附魔，石板会被消耗。
- 目前清单实际是 **10 种**（原文写 11 种但只列出 10 种），已全部实现；第 11 种未擅自添加。
- 长矛附魔“突进”在 1.21.1 不存在，已按要求留到 1.26 版本再加。
- 修复了摔落保护、弹射物保护在 30 级附魔台出现率过低的问题：不再使用原版 `max_cost` 上限过滤，改为按最低等级花费选择。
- 代码部分使用 MIT；贴图、模型、语言文件等资源部分保留所有权利（ARR）。
- 你绘制的 10 张石板贴图已放入 `src/main/resources/assets/enchantslate/textures/item/`；海洋、功能、掠夺为动画贴图，旁边带对应 `.mcmeta`。

## Gameplay

### Crafting

Every slate is a shapeless recipe:

```
base material + gold ingot x3 + lapis lazuli x1
```

The base material decides the slate type:

| Slate | Base material | Enchanting-table pool |
| --- | --- | --- |
| Ocean / 海洋石板 | Any living coral block (tag `enchantslate:living_coral_blocks`) | Respiration, Depth Strider, Lure |
| Utility / 功能石板 | Block of Redstone | Bane of Arthropods, Silk Touch, Aqua Affinity, Feather Falling, Infinity |
| Projectile / 弹射石板 | Smooth Stone | Projectile Protection, Power, Multishot |
| Impact / 冲击石板 | Andesite | Knockback, Blast Protection, Breach, Punch |
| Stability / 稳定石板 | Cobbled Deepslate | Protection, Density, Unbreaking |
| Sharpness / 锋锐石板 | Block of Quartz | Sharpness, Thorns, Impaling, Piercing |
| Exorcism / 驱邪石板 | Calcite | Smite, Channeling |
| Agility / 敏捷石板 | Diorite | Efficiency, Riptide, Quick Charge |
| Fire / 火焰石板 | Netherrack | Fire Aspect, Fire Protection, Flame |
| Looting / 掠夺石板 | Lapis Lazuli | Looting, Fortune, Loyalty, Luck of the Sea |

The living-coral tag contains the five living coral blocks; dead coral is not accepted.

### Enchanting table

A blank slate can be placed in an enchanting table. The three offers are generated from
**only that slate's pool**. Treasure enchantments are included on purpose (Infinity, Loyalty,
Luck of the Sea, and the other treasure entries in the pools), even though vanilla's
`#minecraft:in_enchanting_table` tag excludes treasure.

A slate keeps the enchantments in `minecraft:stored_enchantments`, like an enchanted book.
Once enchanted it cannot be enchanted at a table again.

### Why low-level protection enchantments no longer disappear

Vanilla filters candidates by each enchantment's `max_cost`. At a level-30 table the effective
level is above 30, so **Feather Falling IV (max cost 29)** and **Projectile Protection IV
(max cost 27)** were excluded from their slate pools almost every time. The slate selector
now ignores that upper bound and uses the highest level whose **minimum** cost is affordable.
This keeps every allowed enchantment in the pool. The GameTest suite checks that both appear
at cost 30.

### Anvil

Put the equipment in the left slot and an enchanted slate in the right slot. The slate is
consumed and its enchantments are applied with normal book rules:

- enchantments already on the item can be upgraded;
- incompatible enchantments are skipped;
- an item that supports none of the slate's enchantments produces no result;
- prior-work penalty and level cost apply, capped at 39 levels.

## Install

Put `dist/enchantslate-1.1.0.jar` into the `mods` folder of a Minecraft 1.21.1 instance
running NeoForge 21.1.266 (or newer 21.1.x). See [CHANGELOG.md](CHANGELOG.md) for release
notes.

## Building

Requirements: JDK 21. The Gradle wrapper downloads everything else.

```bat
gradlew.bat build
```

The mod jar is written to `build/libs/enchantslate-1.1.0.jar`.

Useful development tasks:

```bat
gradlew.bat runClient
gradlew.bat runServer
gradlew.bat runGameTestServer
```

The GameTest suite (`SlateGameTests`) covers item/recipe registration, pool filtering,
stored-enchantment filtering, the low-max-cost protection fix, and the anvil rules.

## Textures

The ten hand-drawn textures are installed under:

```
src/main/resources/assets/enchantslate/textures/item/
```

`ocean_slate.png`, `utility_slate.png`, and `looting_slate.png` are animated vertical
strips with matching `.png.mcmeta` files:

| Texture | Size | Frames |
| --- | --- | --- |
| ocean_slate.png | 16x64 | 4 |
| utility_slate.png | 16x96 | 6 |
| looting_slate.png | 16x112 | 7 |
| the other seven | 16x16 | static |

![Installed slate textures](dist/textures-preview.png)

Minecraft 1.21.1's animation parser requires integer frame times of at least 1 tick.
Ocean uses 25 ticks for frame 0 and 5 ticks for the remaining frames. Utility now holds frame
0 for 35 ticks, and Looting holds frame 0 for 34 ticks; their remaining frames are one tick
each. The original utility and looting metadata used `"time": 0.5`; those values were
normalized to `1`, because `0.5` makes the resource reload fail with `Invalid frame time`.
`interpolate` and the frame indices are preserved.

Running `tools/generate_slate_assets.py` will not overwrite existing textures.

## Adding another slate (for example the 1.26 spear enchantment)

The current request says "11 types" but lists ten; the ten listed types are implemented.
Adding an eleventh is intentionally small:

1. Add an enum entry in `SlateType` with its item id and allowed enchantment keys.
2. Add its base material to `tools/generate_slate_assets.py`, run the script, and draw its
   texture.
3. Add its Chinese/English name to the two language files.

For 1.26, add the spear enchantment to the `AGILITY` pool (and the corresponding
`Enchantments` key for that Minecraft version) instead of adding it now. It does not exist in
1.21.1, so it is deliberately absent from the current `SlateType.AGILITY` entry.

## Project layout

```
src/main/java/io/github/amanitabot/enchantslate/
  EnchantSlate.java          registration + creative tab
  SlateType.java             the ten pools
  SlateItem.java             stored enchantments, tooltip, table eligibility
  SlateEnchanting.java       treasure-inclusive pool selection
  SlateAnvilHandler.java     anvil application
  mixin/EnchantmentMenuMixin.java
  SlateGameTests.java
src/main/resources/
  enchantslate.mixins.json
  assets/enchantslate/...   models, lang, textures
  data/enchantslate/...     recipes, coral tag, recipe advancement, test structure
src/main/templates/META-INF/neoforge.mods.toml
tools/generate_slate_assets.py
```

## License / 许可

Enchant Slates is split-licensed:

- **Source code, build scripts, tools, mixin configuration, and functional data
  (recipes/tags/advancements/test structure): MIT.** See [LICENSE](LICENSE).
- **Art and assets: All Rights Reserved.** This includes everything under
  `src/main/resources/assets/` (textures, texture metadata, models, language
  files), `dist/textures-preview.png`, and any project icon, banner, screenshot,
  or promotional image. See [LICENSE-ASSETS](LICENSE-ASSETS).

A combined explanation is in [LICENSING.md](LICENSING.md). The NeoForge MDK
template files remain under [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).

If you publish on Modrinth/CurseForge, use their **Custom License** option and
link to `LICENSING.md` when possible. Do not label the whole project as MIT:
that would incorrectly cover the textures and other assets.

## Notes

- Target: Minecraft 1.21.1, NeoForge 21.1.266.
- Mod id: `enchantslate`; package: `io.github.amanitabot.enchantslate`.
- Mixin is used only for the enchanting-table selection. The anvil uses NeoForge's
  `AnvilUpdateEvent` and needs no mixin.
- The ten hand-drawn textures are installed; Ocean, Utility, and Looting are
  animated. See the Textures section above.
