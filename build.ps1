# =====================================================================
#  java-game-collection 构建脚本（Windows PowerShell 5.1+ / PowerShell 7+）
#
#  用法：
#    .\build.ps1 compile   # 编译主程序到 out/main
#    .\build.ps1 test      # 编译并运行全部单元测试
#    .\build.ps1 run       # 编译后启动游戏（可追加程序参数）
#    .\build.ps1 package   # 打包为 dist/java-game-collection.jar
#    .\build.ps1 clean     # 删除 out/ 与 dist/
# =====================================================================
param(
    [Parameter(Position = 0)]
    [ValidateSet('compile', 'test', 'run', 'package', 'clean', 'all')]
    [string]$Task = 'compile',

    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$GameArgs
)

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$OutDir = Join-Path $Root 'out'
$MainClasses = Join-Path $OutDir 'main'
$TestClasses = Join-Path $OutDir 'test'
$DistDir = Join-Path $Root 'dist'
$MainSrc = Join-Path $Root 'src/main/java'
$TestSrc = Join-Path $Root 'src/test/java'
$Resources = Join-Path $Root 'src/main/resources'

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

$Javac = (Get-Command javac -ErrorAction Stop).Source
$Java = (Get-Command java -ErrorAction Stop).Source
$Jar = (Get-Command jar -ErrorAction Stop).Source

# -Dfile.encoding 让中文在 Windows 重定向输出时仍为 UTF-8；旧版 JDK 忽略后两个属性。
$JavaFlags = @('-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8', '-Dstderr.encoding=UTF-8')

function Invoke-Compile {
    if (Test-Path $MainClasses) {
        Remove-Item -Recurse -Force $MainClasses
    }
    New-Item -ItemType Directory -Force -Path $MainClasses | Out-Null
    $sources = Get-ChildItem -Path $MainSrc -Recurse -Filter *.java | ForEach-Object { $_.FullName }
    Write-Host "编译 $($sources.Count) 个源文件 ..."
    & $Javac -encoding UTF-8 -d $MainClasses $sources
    if ($LASTEXITCODE -ne 0) {
        throw "主程序编译失败（退出码 $LASTEXITCODE）"
    }
    Copy-Item -Path (Join-Path $Resources '*') -Destination $MainClasses -Recurse -Force
    Write-Host "主程序编译完成：$MainClasses"
}

function Invoke-Test {
    Invoke-Compile
    if (Test-Path $TestClasses) {
        Remove-Item -Recurse -Force $TestClasses
    }
    New-Item -ItemType Directory -Force -Path $TestClasses | Out-Null
    $testSources = Get-ChildItem -Path $TestSrc -Recurse -Filter *.java | ForEach-Object { $_.FullName }
    Write-Host "编译 $($testSources.Count) 个测试源文件 ..."
    & $Javac -encoding UTF-8 -cp $MainClasses -d $TestClasses $testSources
    if ($LASTEXITCODE -ne 0) {
        throw "测试代码编译失败（退出码 $LASTEXITCODE）"
    }
    Write-Host "运行单元测试 ..."
    & $Java @JavaFlags -cp "$MainClasses;$TestClasses" com.sunyxc.games.test.TestRunner
    if ($LASTEXITCODE -ne 0) {
        throw "单元测试未通过（退出码 $LASTEXITCODE）"
    }
}

function Invoke-Run {
    Invoke-Compile
    & $Java @JavaFlags -cp $MainClasses com.sunyxc.games.cli.Main @GameArgs
}

function Invoke-Package {
    Invoke-Test
    if (Test-Path $DistDir) {
        Remove-Item -Recurse -Force $DistDir
    }
    New-Item -ItemType Directory -Force -Path $DistDir | Out-Null
    $jarPath = Join-Path $DistDir 'java-game-collection.jar'
    & $Jar --create --file $jarPath --main-class com.sunyxc.games.cli.Main -C $MainClasses .
    if ($LASTEXITCODE -ne 0) {
        throw "打包失败（退出码 $LASTEXITCODE）"
    }
    Write-Host "已生成：$jarPath"
    Write-Host "运行方式：java -jar `"$jarPath`""
}

function Invoke-Clean {
    foreach ($path in @($OutDir, $DistDir)) {
        if (Test-Path $path) {
            Remove-Item -Recurse -Force $path
            Write-Host "已删除 $path"
        }
    }
}

switch ($Task) {
    'compile' { Invoke-Compile }
    'test' { Invoke-Test }
    'run' { Invoke-Run }
    'package' { Invoke-Package }
    'clean' { Invoke-Clean }
    'all' {
        Invoke-Test
        Invoke-Package
    }
}
