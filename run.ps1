param(
    [switch]$CompileOnly
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$SrcDir = Join-Path $ProjectRoot "src"
$BinDir = Join-Path $ProjectRoot "bin"

function Find-JavaBinDir {
    $javacCmd = Get-Command "javac.exe" -ErrorAction SilentlyContinue
    if ($javacCmd) {
        return Split-Path -Parent $javacCmd.Source
    }
    $vsCodeJavac = Get-ChildItem -Path "$env:USERPROFILE\.vscode\extensions" -Filter "javac.exe" -Recurse -ErrorAction SilentlyContinue |
        Select-Object -First 1 -ExpandProperty FullName
    if ($vsCodeJavac) {
        return Split-Path -Parent $vsCodeJavac
    }
    $stdRoots = @("C:\Program Files\Java", "C:\Program Files\Eclipse Adoptium", "C:\Program Files\Microsoft", "$env:USERPROFILE\.jdks")
    foreach ($root in $stdRoots) {
        if (Test-Path $root) {
            $found = Get-ChildItem -Path $root -Filter "javac.exe" -Recurse -ErrorAction SilentlyContinue |
                Select-Object -First 1 -ExpandProperty FullName
            if ($found) {
                return Split-Path -Parent $found
            }
        }
    }
    throw "JDK (javac.exe) not found. Please install JDK or open the project in VS Code with Extension Pack for Java."
}

$JavaBin = Find-JavaBinDir
$Javac = Join-Path $JavaBin "javac.exe"
$Java = Join-Path $JavaBin "java.exe"
$Javaw = Join-Path $JavaBin "javaw.exe"

if (-not (Test-Path $BinDir)) {
    New-Item -ItemType Directory -Path $BinDir | Out-Null
}

$Sources = Get-ChildItem -Path $SrcDir -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
Write-Host "Compiling $($Sources.Count) Java source files using $Javac ..."
& $Javac -encoding UTF-8 -d $BinDir $Sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
Write-Host "Compilation succeeded."

if (-not $CompileOnly) {
    Write-Host "Launching Campus Library System..."
    $Launcher = if (Test-Path $Javaw) { $Javaw } else { $Java }
    Start-Process -FilePath $Launcher -ArgumentList "-cp", $BinDir, "Main" -WorkingDirectory $ProjectRoot -WindowStyle Normal
}
