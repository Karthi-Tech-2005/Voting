$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

Write-Host 'Online Voting System - local development launcher' -ForegroundColor Cyan
Write-Host 'This script keeps passwords in the current PowerShell process only.' -ForegroundColor DarkGray

$dbPasswordSecure = Read-Host 'Enter your MySQL password for DB user root' -AsSecureString
$dbPassword = [System.Net.NetworkCredential]::new('', $dbPasswordSecure).Password

$adminUsername = Read-Host 'Admin username [admin]'
if ([string]::IsNullOrWhiteSpace($adminUsername)) { $adminUsername = 'admin' }
$adminPasswordSecure = Read-Host 'Enter the admin password (12+ characters; use the existing password if admin already exists)' -AsSecureString
$adminPassword = [System.Net.NetworkCredential]::new('', $adminPasswordSecure).Password
if ($adminPassword.Length -lt 12) {
    throw 'Admin password must contain at least 12 characters. Run the script again with a stronger password.'
}

$env:DB_URL = 'jdbc:mysql://localhost:3306/online_voting'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = $dbPassword
$env:APP_ADMIN_USERNAME = $adminUsername.Trim()
$env:APP_ADMIN_PASSWORD = $adminPassword

try {
    Write-Host 'Starting Spring Boot. Keep this terminal open.' -ForegroundColor Green
    $localMaven = Get-Command mvn -ErrorAction SilentlyContinue
    if ($null -ne $localMaven) {
        & mvn spring-boot:run
    } else {
        & .\mvnw.cmd spring-boot:run
    }
    if ($LASTEXITCODE -ne 0) {
        throw "Spring Boot exited with code $LASTEXITCODE. Review the error above."
    }
}
finally {
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:APP_ADMIN_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:APP_ADMIN_USERNAME -ErrorAction SilentlyContinue
    Remove-Item Env:DB_USERNAME -ErrorAction SilentlyContinue
    Remove-Item Env:DB_URL -ErrorAction SilentlyContinue
    $dbPassword = $null
    $adminPassword = $null
    $dbPasswordSecure.Dispose()
    $adminPasswordSecure.Dispose()
}
