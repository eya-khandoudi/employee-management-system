# Run in Windows PowerShell (NOT Cursor agent terminal):
#   cd D:\employeemanager
#   .\scripts\push-clean-github.ps1
#
# First delete the old repo on GitHub if it still exists, then:
#   gh repo create eya-khandoudi/employee-management-system --public --source=. --remote=origin --push

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot\..

$git = "C:\Program Files\Git\cmd\git.exe"
if (-not (Test-Path $git)) {
    throw "Git not found. Install Git for Windows first."
}

$env:GIT_AUTHOR_NAME = "Eya Khandoudi"
$env:GIT_AUTHOR_EMAIL = "khandoudiaya@gmail.com"
$env:GIT_COMMITTER_NAME = "Eya Khandoudi"
$env:GIT_COMMITTER_EMAIL = "khandoudiaya@gmail.com"

Write-Host "Creating clean single commit (no Cursor co-author)..." -ForegroundColor Cyan

& $git checkout --orphan clean-main
& $git add -A
& $git reset HEAD -- target node_modules uploads HELP.md 2>$null

$tree = & $git write-tree
$msg = "Employee Management System: Spring Boot API and Angular frontend with JWT auth and PostgreSQL."
$commit = & $git commit-tree $tree -m $msg

if (-not $commit) {
    throw "commit-tree failed. Run this script in PowerShell outside Cursor."
}

& $git reset --hard $commit
& $git branch -M main
& $git remote remove origin 2>$null

Write-Host ""
Write-Host "Done. Latest commit:" -ForegroundColor Green
& $git log -1 --format="  %h  %an <%ae>%n  %s%n%b"

Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "  1. Delete old repo on GitHub (if it exists):"
Write-Host "     https://github.com/eya-khandoudi/employee-management-system/settings"
Write-Host "  2. Create and push:"
Write-Host '     gh repo create eya-khandoudi/employee-management-system --public --source=. --remote=origin --push'
