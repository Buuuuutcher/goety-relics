# 更新日志

按模组内部版本记录玩家可见的变化。仓库从 2.7.0 开始跟踪完整源码，较早记录仅列出已核实的改动。

## [Unreleased]

### Goety Relics 2.9.2

- 冥府敕令在移动时可更快发现附近仆从，减少远处仆从的重复检查。幻身单片镜只搜索分身，万象法典不再每刻遍历全部快捷位置。
- 万象法典现在既可佩戴在腰带栏，也可佩戴在诡厄巫法的聚晶包栏。

### Goety Relics 2.9.1

**升级警告：请先备份世界。** 32 件遗饰的物品注册名全部改为英文全名的小写下划线形式。Forge 会尝试映射旧 ID，但缺少对应附属、第三方存储未应用映射或降级时，旧存档中的物品可能消失。请同时更新客户端与服务端，并按[注册名对照表](https://github.com/Buuuuutcher/goety-relics/blob/main/ITEM_IDS.md)更新任务、脚本和数据包中的物品引用。仪式 ID 和配置键保持不变。

**Upgrade warning: Back up your world first.** All 32 item IDs now use the English names in snake_case. Forge attempts to remap old IDs. Items may disappear from existing worlds if an add-on is missing, a storage mod ignores remapping, or you downgrade. Update clients and servers together. Use the [ID table](https://github.com/Buuuuutcher/goety-relics/blob/main/ITEM_IDS.md) to update quests, scripts and data packs. Ritual IDs and config keys are unchanged.

### Goety Relics 2.9.0

**English**

- Added the Astral Diadem and Astral Mantle. Both are available with Goety and Curios alone, bringing the total to 21 base relics and 32 with all supported add-ons.
- The diadem halves spell casting time and lets servants persist indefinitely. The mantle halves soul costs for Geomancy, Wild, Frost, Wind, Storm, Nether, Abyss and Void spells. Wear both pieces to empower compatible focuses with Unholy magic.
- Each Dark Altar ritual requires Pure Unholy Blood, a Monstrous Core, a Soul Ruby and ten accessories. See the Black Book for the full recipes.
- The diadem has an orbiting halo. The mantle features a flowing cape and animated highlights. Each piece has its own configuration switch.
- Multiplayer servers and clients must update together.

**中文**

- 新增万法星冕和万法星袍，只需诡厄巫法和 Curios 即可制作。基础遗饰增至 21 件，安装全部支持的附属后共 32 件。
- 星冕使所有法术施法时间减半，仆从永续存在。星袍使地卜、荒野、霜冻、烈风、风暴、下界、深渊、虚空法术灵魂消耗减半。穿齐两件后，特定聚晶自动获得不洁强化。
- 两件遗饰均以至纯之血为仪式核心，各需巨兽核心、灵魂红宝石和十件饰品。完整配方可在黑暗之书中查看。
- 星冕带有旋转星环，星袍配有随动作飘动的披风和流光纹饰。两件遗饰可在配置中单独开关。
- 联机时请同时更新客户端和服务端。

### Goety Relics 2.8.2

- Original code, artwork and documentation are now available under the MIT License. The JAR includes the license in META-INF/LICENSE. No gameplay changes.
- 原创代码、美术资源和文档改用 MIT 许可证。模组文件内附许可全文，位于 META-INF/LICENSE。玩法不变。

### Goety Relics 2.8.1

**English**

- Fixed a startup crash with Goety Awaken 26.12.1. Codex filters now leave Awaken’s tome menus unchanged.

**中文**

- 修复与诡厄巫法：觉醒 26.12.1 同装时的启动崩溃。遗饰的轮盘分组不再影响觉醒魔典的法术列表。

### Goety Relics 2.8.0

Changes since CurseForge 2.7.0

- Rebalanced the base Soul Energy cost and ritual time of 28 relics. Each ritual now costs at most 5,000 Soul Energy and takes at most 50 seconds before modifiers. Ingredients and outputs are unchanged.
- Added an instance-wide configuration file at `config/goetyrelics-common.toml`. It includes 30 relic switches, multipliers for bonus damage, healing, cooldowns and Legion’s Will, and separate targeting options for players and other players’ servants. All relics are enabled by default and multipliers start at 1.0.
- Disabling a relic also disables upgrades that depend on it. Existing items and recipes remain available. Restart after editing. Server settings apply while connected and do not overwrite your local file.
- Added five advancements and optional sound and particle cues for spectral hand hits, death prevention, full Bane charges, full Prismatic Resonance and Royal Decree marks.
- Updated English and Chinese tooltips to reflect configured values. Frost Seal lasts 5 seconds by default with a 10-second cooldown per target. Bosses remain mobile.
- Aligned the JAR filename and metadata. Requires Goety 2.5.61.1 or later within the 2.x series. Update both the server and client.

---

### 诡厄遗饰 2.8.0

相对 CurseForge 2.7.0 的改动

- 调整 28 件遗饰的基础灵魂消耗与仪式时长。单次仪式基础消耗最高 5000 点，最长 50 秒。材料和产物不变，附属模组的仪式加成仍然生效。
- 新增全局配置 `config/goetyrelics-common.toml`，附中文注释。可分别开关 30 件遗饰，调整额外伤害、治疗、技能冷却和军团意志属性倍率，分别限制对玩家和其他玩家仆从的额外攻击效果。默认全部启用，倍率均为 1.0。
- 关闭前置遗饰会同时停用依赖它的上位遗饰，保留物品与配方。修改后重启生效。联机时以服务器设置为准，不覆盖本地配置。
- 新增 5 项原生进度。幽魂之手命中、替死触发、万厄蓄势满层、万法共鸣满层和王命标记有了音效与粒子提示，两者可分别关闭。
- 中英文物品提示随配置显示对应数值。极寒永狱默认冰封 5 秒，每个目标独立冷却 10 秒，首领仍可移动。
- 统一 JAR 文件名与内部版本。需要诡厄巫法 2.5.61.1 或更高的 2.x 版本。联机请同时更新服务端和客户端。

## [2.7.0] - 2026-12-27

### 语言修复

- 修复英文客户端仍显示中文饰品描述、储量和装备过滤状态的问题。法典分组、法术共鸣、召回与冷却提示也会跟随玩家的客户端语言。

### 创造模式

- 诡厄遗饰的饰品只在模组专属标签页中陈列，不再重复出现在原版「战斗用品」标签页。仍可通过创造模式搜索查找。

### 仆从配装

| 饰品 | 空手僵尸补剑率 | 每个新护甲槽及补发剑的钻石率 | 每件新配发护甲或武器的附魔率 |
| --- | ---: | ---: | --- |
| 点兵印戒 | 20% | 16% | 无额外附魔 |
| 不归军旗 | 35% | 28% | 30% 获得一条Ⅰ级附魔 |
| 冥府敕令 | 50% | 40% | 30% 一条Ⅰ级、15% 一条Ⅱ级、15% 两条相容的Ⅰ级 |

- 仅给可以持武器且仍空手的僵尸仆从补剑。先判断是否补剑，再判定钻石或铁质。钻石护甲概率已计入 Goety 原生幸运加成。
- 新配发的装备逐件判定，保留原有附魔。附魔与装备类型匹配，没有相容的第二条时保留一条。重新加载仆从不会再次抽取。

### 开发工具

- 构建脚本支持本地依赖配置、独立测试和自定义输出路径。
- 开发分支推送后自动创建或更新合并请求。GitHub Actions 运行独立测试和资源检查，完整 Forge 构建留在本机。合并时核对审查提交号和当前测试结果。

### 仆从与饰品

- 点兵印戒、不归军旗和冥府敕令继承锻造之戒的召唤与训练配甲效果。空甲位的额外抽取中，印戒有 16% 概率抽到钻石，军旗和敕令为 34%。保留原本抽到的更高品质。
- 符合配甲和持武器条件的空手僵尸仆从额外有 40% 概率获得一把剑。
- 安装 Goetic Legacy 后，军旗和敕令让仆从攻击缩短目标 2 刻受击无敌时间。
- 冥府敕令继承不归军旗，效果重叠时以敕令为准。
- 替死图腾只献祭确认由聚晶召唤的己方未命名仆从，排除仪式仆从和来源不明的仆从。
- 腐食吊坠可治疗所有己方死灵系仆从。

### 仪式配方

| 饰品 | 改动 |
| --- | --- |
| 冥府敕令 | 巨兽核心换为不归军旗 |
| 裂谷獠冠 | 不死图腾和共振晶体换为一颗浓缩绿宝石 |
| 霜焰余烬 | 炽烈号角换为岩浆块 |
| 爆矢护符、猫瞳更铃 | 黑暗金属锭换为诅咒金属锭 |
| 饕餮之心 | 使用附魔金苹果和三份带有 `farmersdelight:feasts` 标签的盛宴，盛宴可混搭或重复 |

## [2.6.2]

### 美术与本地化

- 更新饰品图标与穿戴贴图，突出合成材料和功能。统一中英文物品名称和黑暗之书标题。
- 丧钟之握更名为镰锤疾握，暮影双锋更名为影袭手套。物品注册 ID 保持不变。
