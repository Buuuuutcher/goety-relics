<p align="center">
  <img src="src/main/resources/assets/goetyrelics/logo.png" width="128" alt="诡厄遗饰">
</p>

# 诡厄遗饰 · Goety Relics

在黑暗祭坛融合饰品，强化法术、指挥仆从，或让幽魂之手追击近战目标。基础模组提供 **21 件**饰品，安装全部兼容附属后共 **32 件**。

Goety Relics is a Minecraft Forge add-on for Goety and Curios. Fuse relics at the Dark Altar and explore their rituals in the Black Book. In-game text is available in Simplified Chinese and English.

**Minecraft 1.20.1 · Forge 47.x · Java 17 · Mod ID `goetyrelics`**

[更新日志](CHANGELOG.md) · [2.9.1 注册名对照 / Item IDs](ITEM_IDS.md) · [构建与测试](CONTRIBUTING.md) · [穿戴预览](artwork/遗饰穿戴.png) · [MIT 许可证](LICENSE)

## 开源许可 / License

本项目的原创代码、美术资源和文档均采用 [MIT 许可证](LICENSE)。允许使用、修改、商用和再分发。分发副本或实质性部分时须保留版权和许可声明。第三方软件、素材及名称的权利归各自权利人所有。

Original code, artwork and documentation are licensed under the [MIT License](LICENSE). Third-party software, assets and names remain subject to their respective rights and licenses.

## 全局配置 · Configuration

首次启动后编辑实例目录下的 `config/goetyrelics-common.toml`。同一实例的所有世界共用此文件。单人游戏重启客户端，多人游戏重启服务端后重新连接。联机时以服务端为准，登录同步只改内存。有效设置会保留，缺失项和无效值由 Forge 补全或纠正。

- `relics` 控制 32 件遗饰。关闭前置也停用依赖它的融合遗饰。物品与配方保留，万象法典仍可取出聚晶。
- `balance` 控制额外伤害、治疗、技能冷却和军团意志属性，默认均为 1.0。
- `targets` 限制本模组直接结算的额外攻击对玩家或其他玩家仆从生效。原版伤害和其他模组自行结算的效果仍遵循各自规则。
- `feedback` 可分别关闭提示音和粒子。

Edit `config/goetyrelics-common.toml` after first launch and restart the game or server. All worlds in an instance share these settings. Server rules apply while connected and leave local settings intact. Disabling a relic also disables dependent upgrades. The four multipliers default to 1.0.

## 安装与游玩

1. 安装 Goety 2.5.61.1 至 3.0.0 之前的兼容版本、Curios API 5.x 和各自的前置。当前开发环境使用 Forge 47.4.23、Goety 2.5.62.2 和 Curios 5.14.1。
2. 将构建好的诡厄遗饰 JAR 放入实例的 `mods` 目录，同一模组只保留一份。多人游戏请在客户端与服务端安装相同的版本和联动组合。
3. 在黑暗之书里查阅仪式配方，或在创造模式的「诡厄遗饰」标签页浏览可用饰品。

想组建仆从军团，可以从锻造之戒出发，依次制作**点兵印戒 → 不归军旗 → 冥府敕令**。喜欢近战追击，可以先把幽魂指环升级成摄魂魔爪，再与镰锤疾握融合为冥府之握。

![2.8 版的 30 件饰品图鉴](artwork/遗饰图鉴.png)

## 万法星冕与万法星袍 / Astral Regalia

两件均为终极遗饰，使用黑暗祭坛魔法仪式制作，基础消耗各 5000 点灵魂能量，耗时各 50 秒。中心均为至纯之血，外围各需要一个巨兽核心、一颗灵魂红宝石，以及下列十件饰品。

- 万法星冕占头部栏。需要冰霜、烈风、风暴、荒野、下界、深渊、虚空七系王冠，以及无名王冠、不洁圣冠和紫水晶项链。
- 万法星袍占身体栏。需要上述七系长袍，以及无名长袍、不洁长袍和占卜长袍。

星冕上方悬浮星环，星袍带有随动作摆动的星纹披风。穿齐后，适用的聚晶自动获得不洁强化。星袍遇水不会引发侵蚀，星冕不会削弱非亡灵仆从。

Each magic ritual costs 5,000 Soul Energy over 50 seconds. Place Pure Unholy Blood in the center. Surround it with a Monstrous Core, a Soul Ruby and ten pieces of gear from the seven elemental schools, Geomancy, Nameless and Unholy sets. The diadem displays a floating halo. Wear both pieces to automatically empower compatible focuses with Unholy magic.

## 可选联动

| 模组 ID | 解锁饰品 |
| --- | --- |
| `goetyawaken` | 影袭手套、蚀月万象手、裂谷獠冠、爆矢护符、逐浪绸履 |
| `goetydelight` | 饕餮之心 |
| `goeticlegacy` | 死亡圣典、两仪天衡 |
| `goety_ladder` | 万厄归一 |
| `goety_revelation` | 极寒永狱、御风金翎 |

安装 Goetic Legacy 后，不归军旗和冥府敕令还会缩短仆从攻击目标的受击无敌时间。

## 开发

源码使用 Forge 运行时的 SRG 名称。安装 Python 3.11+ 和 JDK 17+ 后，可以直接运行 `python build.py --test-only`。完整构建需要本机 Forge 库和模组依赖，具体步骤见[构建与测试](CONTRIBUTING.md)。
