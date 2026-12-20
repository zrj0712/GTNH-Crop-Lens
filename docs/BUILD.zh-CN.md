# 从源码构建

切换至 `gtnh/2.9.x` 或 `gtnh/2.8.x` 分支。在 Windows 上先调整 [dev.ps1](../dev.ps1) 中的 JDK 17 和 JDK 8 路径。项目用 JDK 17 运行 Gradle 8.11.1，用 JDK 8 编译。请将下方路径改为包含[对应依赖](../dependencies.gradle)的整合包模组目录。

```powershell
.\dev.ps1 -GradleTasks @('build', '-PgtnhModsDir=D:\Games\GTNH\mods')
```

产物位于 `build/libs`。各分支的测试方法见[验证说明](../verification/README.md)。实际联机表现仍待验证。
