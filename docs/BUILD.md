# Build from source

Check out `gtnh/2.9.x` or `gtnh/2.8.x`. On Windows, set the JDK 17 and JDK 8 paths in [dev.ps1](../dev.ps1). The wrapper runs Gradle 8.11.1 on JDK 17 and compiles with JDK 8. Point it at the matching [pack dependencies](../dependencies.gradle).

```powershell
.\dev.ps1 -GradleTasks @('build', '-PgtnhModsDir=D:\Games\GTNH\mods')
```

Output goes to `build/libs`. [Verification notes (Chinese)](../verification/README.md) cover each branch's tests. Live server behavior remains unverified.
