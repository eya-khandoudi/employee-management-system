param(
  [string]$EnvFile = ".env",
  [string]$SqlFile = "scripts/seed_test_data.sql"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $EnvFile)) {
  throw "Env file '$EnvFile' not found."
}

if (-not (Test-Path $SqlFile)) {
  throw "SQL file '$SqlFile' not found."
}

# Parse simple KEY=VALUE lines (supports quoted values)
$envMap = @{}
Get-Content $EnvFile | ForEach-Object {
  $line = $_.Trim()
  if (-not $line -or $line.StartsWith("#")) { return }
  $idx = $line.IndexOf("=")
  if ($idx -le 0) { return }
  $k = $line.Substring(0, $idx).Trim()
  $v = $line.Substring($idx + 1).Trim()
  if (($v.StartsWith('"') -and $v.EndsWith('"')) -or ($v.StartsWith("'") -and $v.EndsWith("'"))) {
    if ($v.Length -ge 2) { $v = $v.Substring(1, $v.Length - 2) }
  }
  $envMap[$k] = $v
}

$databaseUrl = $null
if ($envMap.ContainsKey("DATABASE_URL") -and $envMap["DATABASE_URL"]) {
  $databaseUrl = $envMap["DATABASE_URL"]
}
elseif ($envMap.ContainsKey("SPRING_DATASOURCE_URL") -and $envMap["SPRING_DATASOURCE_URL"]) {
  # Support jdbc URL by stripping jdbc:
  $u = $envMap["SPRING_DATASOURCE_URL"]
  if ($u.StartsWith("jdbc:")) { $u = $u.Substring(5) }
  $databaseUrl = $u
}

if (-not $databaseUrl) {
  throw "No DATABASE_URL (or SPRING_DATASOURCE_URL) found in $EnvFile"
}

$psql = Get-Command psql -ErrorAction SilentlyContinue
if (-not $psql) {
  throw "psql is not installed or not in PATH. Install PostgreSQL client tools, then retry."
}

Write-Host "Seeding Neon/PostgreSQL using $SqlFile ..."
& psql "$databaseUrl" -v ON_ERROR_STOP=1 -f "$SqlFile"

if ($LASTEXITCODE -ne 0) {
  throw "psql failed with exit code $LASTEXITCODE"
}

Write-Host "Seed completed successfully."
