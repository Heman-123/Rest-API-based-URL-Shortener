param(
  [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"

Write-Host "1) Creating short link..."
$body = @{
  originalUrl = "https://www.jpmorganchase.com/"
  expiresAt   = $null
  createdBy   = "demo"
} | ConvertTo-Json

$create = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/links" -ContentType "application/json" -Body $body
$code = $create.code
Write-Host "   Code: $code"
Write-Host "   Short: $($create.shortUrl)"

Write-Host "2) Triggering redirects (5 hits)..."
1..5 | ForEach-Object {
  try {
    Invoke-WebRequest -Uri "$BaseUrl/r/$code" -MaximumRedirection 0 | Out-Null
  } catch {
    # expected: 302
  }
}

Write-Host "3) Fetching analytics..."
$stats = Invoke-RestMethod -Method Get -Uri "$BaseUrl/api/v1/analytics/links/$code"
$stats | ConvertTo-Json -Depth 5

Write-Host "Done."


