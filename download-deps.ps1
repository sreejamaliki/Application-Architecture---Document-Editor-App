# Dependency Download Script for Document Editor
Write-Host "Downloading required dependencies for real PDF and Google Drive functionality..." -ForegroundColor Green

# Create lib directory
if (!(Test-Path "lib")) {
    New-Item -ItemType Directory -Path "lib" -Force
    Write-Host "Created 'lib' directory for dependencies" -ForegroundColor Green
}

# Base URL for Maven Central
$baseUrl = "https://repo1.maven.org/maven2"

# List of required dependencies for PDFBox and Google Drive
$dependencies = @(
    # PDFBox for PDF export
    @{ GroupId = "org.apache.pdfbox"; ArtifactId = "pdfbox"; Version = "3.0.0" },
    @{ GroupId = "org.apache.pdfbox"; ArtifactId = "fontbox"; Version = "3.0.0" },
    @{ GroupId = "commons-logging"; ArtifactId = "commons-logging"; Version = "1.2" },
    
    # Google Drive API
    @{ GroupId = "com.google.api-client"; ArtifactId = "google-api-client"; Version = "2.0.0" },
    @{ GroupId = "com.google.oauth-client"; ArtifactId = "google-oauth-client"; Version = "1.34.1" },
    @{ GroupId = "com.google.http-client"; ArtifactId = "google-http-client"; Version = "1.43.0" },
    @{ GroupId = "com.google.apis"; ArtifactId = "google-api-services-drive"; Version = "v3-rev20220815-2.0.0" },
    @{ GroupId = "com.google.code.gson"; ArtifactId = "gson"; Version = "2.10.1" },
    
    # Additional dependencies for Google APIs
    @{ GroupId = "com.google.guava"; ArtifactId = "guava"; Version = "31.1-jre" },
    @{ GroupId = "com.fasterxml.jackson.core"; ArtifactId = "jackson-core"; Version = "2.14.2" }
)

$successCount = 0
$failCount = 0

foreach ($dep in $dependencies) {
    $groupId = $dep.GroupId -replace '\.', '/'
    $artifactId = $dep.ArtifactId
    $version = $dep.Version
    $filename = "$artifactId-$version.jar"
    $url = "$baseUrl/$groupId/$artifactId/$version/$filename"
    
    Write-Host "Downloading $filename..." -ForegroundColor Yellow
    try {
        Invoke-WebRequest -Uri $url -OutFile "lib\$filename"
        Write-Host "  ✓ Downloaded successfully" -ForegroundColor Green
        $successCount++
    } catch {
        Write-Host "  ✗ Failed to download: $filename" -ForegroundColor Red
        Write-Host "  Please download manually from: $url" -ForegroundColor Yellow
        $failCount++
    }
}

Write-Host "`nDependency download completed!" -ForegroundColor Green
Write-Host "Successfully downloaded: $successCount files" -ForegroundColor Green
if ($failCount -gt 0) {
    Write-Host "Failed to download: $failCount files" -ForegroundColor Red
}
Write-Host "Files downloaded to 'lib' directory" -ForegroundColor Cyan
Write-Host "`nNext steps:" -ForegroundColor Yellow
Write-Host "1. Run: .\build.ps1" -ForegroundColor White
Write-Host "2. Run: .\run.ps1" -ForegroundColor White