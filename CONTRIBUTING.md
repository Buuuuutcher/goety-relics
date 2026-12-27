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

## 开发分支与审查

本仓库的同步工具使用 GitHub CLI 和原仓库的 HTTPS 地址。安装 GitHub CLI 后运行 `gh auth login`。若使用便携版本，在本地 Git 配置中将 `relics.ghPath` 指向可执行文件。首次克隆后可执行 `git config --local core.hooksPath .githooks` 启用本机 main 直推拦截。

| 操作 | 命令 |
| --- | --- |
| 从干净的 main 创建任务分支 | `python maintain.py --start fix-relic` |
| 暂存本次修改并检查差异 | `git add -- 文件路径` 和 `git diff --cached` |
| 仅验证暂存区 | `python maintain.py` |
| 检查、提交并创建或更新 PR | `python maintain.py -m "fix: 修正饰品触发条件" --push` |
| 网络中断后重试已提交内容 | `python maintain.py --push` |
| 查看当前提交、CI 和审查链接 | `python maintain.py --status` |
| 确认审查通过后合并并快进本地 main | `python maintain.py --finish 完整提交号` |

本机在临时目录测试暂存区并完成 Forge 构建。GitHub Actions 在 PR 上用只读权限执行独立测试与资源检查，无需上传游戏或第三方模组。玩法变更记入 [CHANGELOG.md](CHANGELOG.md) 的 Unreleased 区域。

仓库连接 Codex 并开启自动审查后，检查最新提交的审查结果和行内评论。未触发时可在 PR 留言 `@codex review`。修复后在相同分支再次提交。传入完整提交号表示执行者已核实该版本通过审查，脚本不会把暂时没有评论视为审查通过。待处理的变更请求、测试失败或提交变动都会中止合并。合并不发布 Release，也不直接写入游戏实例。

## 代码与资源

- Java 代码和 Mixin 位于 `src/main/java/goetyrelics/`。修改注入点后应核对目标模组字节码，并在游戏内检查实际效果。
- 配方、Curios 标签、双语文本、黑暗之书和贴图位于 `src/main/resources/`。修改版本时同时核对 `META-INF/mods.toml` 和 `META-INF/MANIFEST.MF`。
- 已提交可直接打包的贴图。需要编辑像素源时，可用 Node.js 22+ 执行 `node artwork/relics.cjs build/artwork` 并对照检查输出。
- 幽魂之手的 Blockbench 工程位于 `artwork/SpectralHand.bbmodel`。`python artwork/export_hand.py` 会重写 `HandMesh.java` 和 `pursuit.png`，只在修改该模型后运行。
