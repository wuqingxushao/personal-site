# Quick smoke test against a running API (default http://localhost:8080)
param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"

function Get-Json($path) {
    $r = Invoke-RestMethod -Uri "$BaseUrl$path" -Method Get
    if (-not $r.success) { throw "API error on $path : $($r.error)" }
    return $r.data
}

Write-Host "Health..."
$h = Invoke-RestMethod -Uri "$BaseUrl/actuator/health"
Write-Host "  status: $($h.status)"

Write-Host "GET /api/v1/public/site"
$site = Get-Json "/api/v1/public/site"
Write-Host "  name: $($site.name)"

Write-Host "GET /api/v1/public/about"
$about = Get-Json "/api/v1/public/about"
Write-Host "  bio length: $($about.bio.Length)"

Write-Host "GET /api/v1/public/projects?type=work"
$projects = Get-Json "/api/v1/public/projects?type=work"
Write-Host "  count: $($projects.Count)"

Write-Host "GET /api/v1/public/lab"
$lab = Get-Json "/api/v1/public/lab"
Write-Host "  count: $($lab.Count)"

Write-Host "GET /api/v1/public/posts"
$posts = Get-Json "/api/v1/public/posts"
Write-Host "  count: $($posts.Count)"

Write-Host "POST /api/v1/auth/login"
$login = Invoke-RestMethod -Uri "$BaseUrl/api/v1/auth/login" -Method Post `
    -ContentType "application/json" `
    -Body '{"username":"admin","password":"admin123"}'
if (-not $login.success) { throw "login failed" }
Write-Host "  token length: $($login.data.token.Length)"

Write-Host "Smoke OK."
