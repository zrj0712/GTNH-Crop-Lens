param($Mods = "$env:APPDATA\red.ghs.axolotl\profiles\GT_New_Horizons_2.8.4_Java_8\mods",
      $Jdk = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.504.1-hotspot')
$ErrorActionPreference = 'Stop'
$cp = (Get-Content build/verification/classpath.txt -Raw).Trim()
$out = 'build/verification/classes'
New-Item -ItemType Directory -Force $out | Out-Null
$sources = (Get-ChildItem verification/java/*.java).FullName
& "$Jdk\bin\javac.exe" -encoding UTF-8 -proc:none -cp $cp -d $out @sources verification/FormulaCheck.java
if ($LASTEXITCODE) { throw 'Compilation failed' }
foreach ($test in 'FormulaCheck','CropInfoChecks','SeedTooltipChecks','TotalConfigChecks','TranslationChecks') {
    $class = if ($test -eq 'FormulaCheck') { $test } else { "local.gtnh.cropinfo.$test" }
    & "$Jdk\bin\java.exe" -Xmx512m '-Dfile.encoding=UTF-8' -cp "$out;$cp;$Mods\CropsPP-1.8.11.jar;$Mods\gregtech-5.09.51.482.jar;$Mods\*" $class verification
    if ($LASTEXITCODE) { throw "$test failed" }
}
