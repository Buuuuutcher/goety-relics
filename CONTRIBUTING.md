# 构建与测试

所有命令均从仓库根目录运行。使用 Python 3.11+ 和 JDK 17+，将 `java` 与 `javac` 加入 PATH。构建目标是 Java 17。当前验证环境为 Python 3.12 和 JDK 21。

## 独立测试

```sh
python build.py --test-only
```

这一步只需要 Python 和 JDK。它检查生命值换算、配甲概率、武器发放、献祭来源及饰品继承与互斥规则。

## 完整构建

1. 准备 Minecraft 1.20.1 和 Forge 47.4.23 的本地运行库。确认 `libraries` 目录包含 [libraries.txt](libraries.txt) 中的相对路径，包括 Forge client、universal 和 Minecraft SRG 包。
2. 准备编译依赖。当前使用 Goety 2.5.62.2、Curios Forge 5.14.1、Goetic Legacy 0.7.0、Goety Ladder 1.2.3-fix、Twilight Forest 4.3.2508。每种依赖只放一个版本。部分运行时可选的模组在编译联动代码时需要提供。
3. 在仓库根目录新建 `build.local.toml`，用本机的绝对路径替换示例。这个文件仅保存在本地。

```toml
mods = 'D:/Minecraft/instances/forge/mods'
libraries = 'D:/Minecraft/libraries'
```

```sh
python build.py
```

也可以直接传入 `--mods` 和 `--libraries`。默认在 `build/libs/` 生成带版本号的 JAR 及 `manifest.json`，其中包含 SHA-256 和联动物品清单。使用 `--output` 可指定目标 JAR，使用 `--compile` 可仅编译。构建不会启动游戏。

## 提交与同步

先运行 `git status`，按文件暂存本次变更，用 `git diff --cached` 检查内容。影响玩法的改动记入 [CHANGELOG.md](CHANGELOG.md) 的 Unreleased 区域。提交说明可使用 `feat`、`fix`、`docs`、`build` 等前缀。

| 命令 | 操作 |
| --- | --- |
| `python maintain.py` | 检查暂存区，在临时目录运行独立测试并完整构建 |
| `python maintain.py -m "fix: 修正饰品触发条件"` | 检查通过后提交暂存区的变更 |
| `python maintain.py -m "fix: 修正饰品触发条件" --push` | 通过检查后提交，推送到原仓库的 main 并回读提交号 |
| `python maintain.py --push` | 重新检查并推送已有提交，适用于提交成功后网络中断的情况 |

推送前核对待推送的提交，确保具备原仓库的写入权限。同步工具只支持原仓库的 HTTPS 地址和 main 分支。分支开发或使用派生仓库时，可照常用 Git 提交和推送。工具不会自动暂存文件、强制推送、发布 Release 或改动游戏实例。

## 代码与资源

- Java 代码和 Mixin 位于 `src/main/java/goetyrelics/`。修改注入点后应核对目标模组字节码，并在游戏内检查实际效果。
- 配方、Curios 标签、双语文本、黑暗之书和贴图位于 `src/main/resources/`。修改版本时同时核对 `META-INF/mods.toml` 和 `META-INF/MANIFEST.MF`。
- 已提交可直接打包的贴图。需要编辑像素源时，可用 Node.js 22+ 执行 `node artwork/relics.cjs build/artwork` 并对照检查输出。
- 幽魂之手的 Blockbench 工程位于 `artwork/SpectralHand.bbmodel`。`python artwork/export_hand.py` 会重写 `HandMesh.java` 和 `pursuit.png`，只在修改该模型后运行。
