param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $GradleTasks = @('build')
)

$ErrorActionPreference = 'Stop'
$buildJavaPath = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot'
$compileJavaPath = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.504.1-hotspot'
$previousJavaHome = $env:JAVA_HOME
$proxyArguments = @()
$systemProxy = [System.Net.WebRequest]::GetSystemWebProxy()

foreach ($scheme in @('http', 'https')) {
    $targetUri = [uri] "${scheme}://nexus.gtnewhorizons.com/"
    if (-not $systemProxy.IsBypassed($targetUri)) {
        $proxyUri = $systemProxy.GetProxy($targetUri)
        $proxyArguments += "-D${scheme}.proxyHost=$($proxyUri.Host)"
        $proxyArguments += "-D${scheme}.proxyPort=$($proxyUri.Port)"
    }
}

try {
    $env:JAVA_HOME = $buildJavaPath
    Push-Location $PSScriptRoot
    try {
        & .\gradlew.bat --no-daemon `
            "-Dorg.gradle.java.installations.paths=$buildJavaPath,$compileJavaPath" `
            '-Dorg.gradle.java.installations.auto-download=false' `
            @proxyArguments `
            @GradleTasks
        $buildExitCode = $LASTEXITCODE
    }
    finally {
        Pop-Location
    }
}
finally {
    $env:JAVA_HOME = $previousJavaHome
}

exit $buildExitCode
