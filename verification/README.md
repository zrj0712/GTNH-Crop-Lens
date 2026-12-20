# 验证说明

使用本机 GTNH 2.9.3 的模组、配置、脚本、语言文件和 MultiMC 启动参数，在 Windows 独立桌面运行 Java 25 客户端。测试副本排除了 Discord 状态插件 CraftPresence，使用本地测试身份，不连接游戏服务器，不读取玩家存档。

测试模组在客户端加载完成后创建内存世界、测试玩家与 Crops NH 作物架，使用真实的作物注册表、Waila 提示处理器、Forge 物品提示事件和 Chromatic Tooltips 渲染器。客户端截图将作物架提示与种子提示并排绘制，便于比对。作物数据和 Waila 回复由测试构造，实际服务器的同步间隔、网络延迟和重连仍需要联机验证。

## 核对发行包

在仓库根目录运行以下命令。检查脚本校验 [SHA256SUMS.txt](../releases/1.1.0/SHA256SUMS.txt)，并比较正式包、源码包与各自重建结果中的全部条目。若已安装同版模组，可在脚本后加 `--mods "实例的 mods 完整路径"` 核对安装文件。

```powershell
.\dev.ps1 build --offline
python verification/check_release.py
```

## 本机客户端复测

在项目根目录用 PowerShell 运行以下命令。整合包测试副本位于 `build/client`，首次创建需要约 1 GB 空间。运行结束后测试客户端自行退出。

```powershell
.\dev.ps1 build --offline
.\dev.ps1 -GradleTasks @('reobfJar','--offline','--init-script','verification/probe.gradle')
python verification/stage.py
python verification/runprobe.py
```

`ProbeBuild` 是仅供复测的中间产物。运行脚本只从中提取测试类到副本里的 `CropInfoTest.jar`，并使用独立的正式发布包。玩家实例只安装正式发布包，勿复制 ProbeBuild 或 CropInfoTest.jar。结果写入 `build/client/probe.log` 和 `build/client/screenshots`。

## 公式检查

```powershell
$release='build/libs/GTNHCropLens-2.9.x-1.1.0.jar'
New-Item -ItemType Directory -Force build/verification | Out-Null
javac --release 8 -classpath $release -d build/verification verification/FormulaCheck.java
java -classpath "build/verification;$release" FormulaCheck
```

此项遍历 1～31 的全部 29,791 组三值，核对默认拆分、三项相加和加权公式，并检查舍入和非法输入。
