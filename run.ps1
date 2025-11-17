# Document Editor Run Script
Write-Host "Starting Document Editor..." -ForegroundColor Green

if (Test-Path "DocumentEditor.jar") {
    java -jar DocumentEditor.jar
} else {
    Write-Host "JAR file not found. Please build the project first using build.ps1" -ForegroundColor Red
}