# GTNH 2.8.4 验证

在仓库根目录运行。使用 [开发环境](../docs/BUILD.zh-CN.md) 中的实例，另需 Python 3、CropsPP 1.8.11 和 GregTech 5.09.51.482。首次构建可去掉 `--offline`。

```powershell
.\dev.ps1 -GradleTasks @('build','--offline','--init-script','verification/classpath.init.gradle','writeVerificationClasspath')
.\verification\check.ps1
python verification/check_release.py
```

自定义实例时给 Gradle 传入 `-PgtnhModsDir=路径`，给 check.ps1 传入 `-Mods 路径`。校验脚本会核对两个发布包的 SHA-256 和重建条目。已安装同版时可额外指定 `--mods 路径`。

[结果](results.txt)覆盖 35 项作物架行为、36 项种子提示、34 项公式配置和 327 项翻译检查。另遍历 0～31 的全部 32,768 组三值。测试使用实际模组类与模拟事件，未启动游戏或连接服务器。
