# PowerShell script to download JavaFX SDK (if not present) and compile/run the application in classpath mode.
$ErrorActionPreference = "Stop"

$fxDir = Join-Path $PSScriptRoot "javafx-sdk"
$fxLib = Join-Path $fxDir "javafx-sdk-21.0.2\lib"

if (-not (Test-Path $fxLib)) {
    Write-Host "Local JavaFX SDK not found." -ForegroundColor Yellow
    Write-Host "Downloading JavaFX SDK 21.0.2..." -ForegroundColor Cyan
    
    $url = "https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_windows-x64_bin-sdk.zip"
    $zipPath = Join-Path $PSScriptRoot "javafx-sdk.zip"
    
    # Download JavaFX SDK zip using system WebClient
    Invoke-WebRequest -Uri $url -OutFile $zipPath
    
    Write-Host "Extracting JavaFX SDK..." -ForegroundColor Cyan
    
    # Extract to javafx-sdk folder. Since Expand-Archive may lock, we wait a moment
    Expand-Archive -Path $zipPath -DestinationPath $fxDir
    Start-Sleep -Seconds 1
    
    # Clean up the zip file
    Remove-Item -Path $zipPath
    Write-Host "JavaFX SDK downloaded and extracted successfully." -ForegroundColor Green
}

# Create output bin directory
$binDir = Join-Path $PSScriptRoot "bin"
if (-not (Test-Path $binDir)) {
    New-Item -ItemType Directory -Path $binDir | Out-Null
}

# Copy stylesheet to bin root so it can be loaded from classpath
$srcCss = Join-Path $PSScriptRoot "src\main\resources\styles.css"
$destCss = Join-Path $binDir "styles.css"
Copy-Item -Path $srcCss -Destination $destCss -Force

Write-Host "Compiling application files..." -ForegroundColor Cyan

# Gather Java source files (excluding module-info for classpath execution compatibility)
$sources = Get-ChildItem -Path (Join-Path $PSScriptRoot "src\main\java") -Filter "*.java" -Recurse | 
           Where-Object { $_.Name -ne "module-info.java" } | 
           ForEach-Object { $_.FullName }

& javac --module-path $fxLib --add-modules javafx.controls -d $binDir $sources

Write-Host "Launching Alarm Clock Application..." -ForegroundColor Green
& java --module-path $fxLib --add-modules javafx.controls -cp $binDir com.alarmclock.AlarmClockApp
