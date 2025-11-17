# Document Editor Build Script
Write-Host "Building Document Editor..." -ForegroundColor Green

# Create build directory
if (Test-Path "build") {
    Remove-Item -Recurse -Force "build"
}
New-Item -ItemType Directory -Path "build" -Force

# Compile Java files
Write-Host "Compiling Java source files..." -ForegroundColor Yellow
javac -d build -cp "src/main/java" (Get-ChildItem -Path "src/main/java" -Recurse -Filter "*.java").FullName

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful!" -ForegroundColor Green
} else {
    Write-Host "Compilation failed!" -ForegroundColor Red
    exit 1
}

# Copy credentials.json if exists
if (Test-Path "credentials.json") {
    Copy-Item -Path "credentials.json" -Destination "build" -Force
    Write-Host "Credentials file copied to build directory" -ForegroundColor Green
}

# Create manifest
$manifestContent = @"
Main-Class: com.documenteditor.Application
Class-Path: .
"@
$manifestContent | Out-File -FilePath "build/manifest.txt" -Encoding ASCII

# Create JAR file
Write-Host "Creating JAR file..." -ForegroundColor Yellow
jar cfm DocumentEditor.jar build/manifest.txt -C build .

if ($LASTEXITCODE -eq 0) {
    Write-Host "Build completed successfully! JAR file created: DocumentEditor.jar" -ForegroundColor Green
    Write-Host "Features: PDF Export, Google Drive Integration" -ForegroundColor Cyan
} else {
    Write-Host "JAR creation failed!" -ForegroundColor Red
    exit 1
}