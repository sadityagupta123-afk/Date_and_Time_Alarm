# PowerShell script to download Maven (if not already present locally) and run the JavaFX Alarm Clock App.
$ErrorActionPreference = "Stop"

$mavenDir = Join-Path $PSScriptRoot "maven"
$mvnCmd = Join-Path $mavenDir "bin\mvn.cmd"

if (-not (Test-Path $mvnCmd)) {
    Write-Host "Local Maven installation not found." -ForegroundColor Yellow
    Write-Host "Downloading Apache Maven 3.9.6..." -ForegroundColor Cyan
    
    $url = "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
    $zipPath = Join-Path $PSScriptRoot "maven.zip"
    
    # Download Maven zip
    Invoke-WebRequest -Uri $url -OutFile $zipPath
    
    Write-Host "Extracting Maven..." -ForegroundColor Cyan
    # Extract zip contents to project root
    Expand-Archive -Path $zipPath -DestinationPath $PSScriptRoot
    
    # The zip contains a folder named "apache-maven-3.9.6". Let's rename it to "maven"
    $extractedFolder = Join-Path $PSScriptRoot "apache-maven-3.9.6"
    if (Test-Path $extractedFolder) {
        Rename-Item -Path $extractedFolder -NewName "maven"
    } else {
        throw "Could not find extracted maven folder: $extractedFolder"
    }
    
    # Clean up the zip file
    Remove-Item -Path $zipPath
    Write-Host "Maven installed successfully in the local 'maven' directory." -ForegroundColor Green
}

Write-Host "Building and running Alarm Clock App using local Maven..." -ForegroundColor Cyan
& $mvnCmd clean javafx:run
