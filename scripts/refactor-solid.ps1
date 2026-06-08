# Reorganize Java packages to SOLID / clean architecture layout
$ErrorActionPreference = "Stop"
$root = "D:\employeemanager\src\main\java\com\eya\employeemanagement"
Set-Location $root

function Move-JavaFile($from, $to) {
    $dir = Split-Path $to -Parent
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
    if (Test-Path $from) { Move-Item -Path $from -Destination $to -Force }
}

# --- Move files ---
Move-JavaFile "domain\AppUser.java" "domain\entity\AppUser.java"
Move-JavaFile "domain\Department.java" "domain\entity\Department.java"
Move-JavaFile "domain\Employee.java" "domain\entity\Employee.java"
Move-JavaFile "domain\LeaveRequest.java" "domain\entity\LeaveRequest.java"
Move-JavaFile "domain\LeaveStatus.java" "domain\enums\LeaveStatus.java"
Move-JavaFile "domain\Role.java" "domain\enums\Role.java"

Move-JavaFile "repository\AppUserRepository.java" "infrastructure\persistence\repository\AppUserRepository.java"
Move-JavaFile "repository\DepartmentRepository.java" "infrastructure\persistence\repository\DepartmentRepository.java"
Move-JavaFile "repository\EmployeeRepository.java" "infrastructure\persistence\repository\EmployeeRepository.java"
Move-JavaFile "repository\LeaveRequestRepository.java" "infrastructure\persistence\repository\LeaveRequestRepository.java"

Move-JavaFile "config\DataInitializer.java" "infrastructure\config\DataInitializer.java"
Move-JavaFile "config\DotenvLoader.java" "infrastructure\config\DotenvLoader.java"
Move-JavaFile "config\WebConfig.java" "infrastructure\config\WebConfig.java"

Move-JavaFile "security\AppUserDetails.java" "infrastructure\security\AppUserDetails.java"
Move-JavaFile "security\AppUserDetailsService.java" "infrastructure\security\AppUserDetailsService.java"
Move-JavaFile "security\JwtAuthenticationFilter.java" "infrastructure\security\JwtAuthenticationFilter.java"
Move-JavaFile "security\JwtService.java" "infrastructure\security\JwtService.java"
Move-JavaFile "security\SecurityConfig.java" "infrastructure\security\SecurityConfig.java"
Move-JavaFile "util\SecurityUtil.java" "infrastructure\security\SecurityUtil.java"

Move-JavaFile "service\FileStorageService.java" "infrastructure\storage\LocalFileStorageService.java"
Move-JavaFile "service\AuthService.java" "application\service\impl\AuthServiceImpl.java"
Move-JavaFile "service\DashboardService.java" "application\service\impl\DashboardServiceImpl.java"
Move-JavaFile "service\DepartmentService.java" "application\service\impl\DepartmentServiceImpl.java"
Move-JavaFile "service\EmployeeService.java" "application\service\impl\EmployeeServiceImpl.java"
Move-JavaFile "service\LeaveService.java" "application\service\impl\LeaveServiceImpl.java"

Move-JavaFile "controller\AdminDashboardController.java" "presentation\web\controller\AdminDashboardController.java"
Move-JavaFile "controller\AdminDepartmentController.java" "presentation\web\controller\AdminDepartmentController.java"
Move-JavaFile "controller\AdminEmployeeController.java" "presentation\web\controller\AdminEmployeeController.java"
Move-JavaFile "controller\AdminLeaveController.java" "presentation\web\controller\AdminLeaveController.java"
Move-JavaFile "controller\AuthController.java" "presentation\web\controller\AuthController.java"
Move-JavaFile "controller\MeController.java" "presentation\web\controller\MeController.java"

Get-ChildItem "dto\*.java" | ForEach-Object {
    Move-JavaFile $_.FullName "presentation\dto\$($_.Name)"
}
Move-JavaFile "util\EmployeeMapper.java" "presentation\mapper\EmployeeMapper.java"
Move-JavaFile "util\LeaveMapper.java" "presentation\mapper\LeaveMapper.java"
Move-JavaFile "exception\ApiExceptionHandler.java" "presentation\exception\ApiExceptionHandler.java"

# --- Bulk package/import replacements ---
$javaFiles = Get-ChildItem -Path "D:\employeemanager\src" -Filter "*.java" -Recurse
$replacements = @(
    @('com.eya.employeemanagement.domain.LeaveStatus', 'com.eya.employeemanagement.domain.enums.LeaveStatus'),
    @('com.eya.employeemanagement.domain.Role', 'com.eya.employeemanagement.domain.enums.Role'),
    @('com.eya.employeemanagement.domain.', 'com.eya.employeemanagement.domain.entity.'),
    @('com.eya.employeemanagement.repository.', 'com.eya.employeemanagement.infrastructure.persistence.repository.'),
    @('com.eya.employeemanagement.config.', 'com.eya.employeemanagement.infrastructure.config.'),
    @('com.eya.employeemanagement.security.', 'com.eya.employeemanagement.infrastructure.security.'),
    @('com.eya.employeemanagement.controller.', 'com.eya.employeemanagement.presentation.web.controller.'),
    @('com.eya.employeemanagement.dto.', 'com.eya.employeemanagement.presentation.dto.'),
    @('com.eya.employeemanagement.util.EmployeeMapper', 'com.eya.employeemanagement.presentation.mapper.EmployeeMapper'),
    @('com.eya.employeemanagement.util.LeaveMapper', 'com.eya.employeemanagement.presentation.mapper.LeaveMapper'),
    @('com.eya.employeemanagement.util.SecurityUtil', 'com.eya.employeemanagement.infrastructure.security.SecurityUtil'),
    @('com.eya.employeemanagement.exception.', 'com.eya.employeemanagement.presentation.exception.'),
    @('com.eya.employeemanagement.service.FileStorageService', 'com.eya.employeemanagement.application.port.out.FileStoragePort'),
    @('com.eya.employeemanagement.service.', 'com.eya.employeemanagement.application.service.')
)
foreach ($file in $javaFiles) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    foreach ($pair in $replacements) {
        $content = $content.Replace($pair[0], $pair[1])
    }
    Set-Content $file.FullName $content -Encoding UTF8 -NoNewline
}

# Fix package declarations in moved files (path-based)
$packageMap = @{
    'domain\entity' = 'com.eya.employeemanagement.domain.entity'
    'domain\enums' = 'com.eya.employeemanagement.domain.enums'
    'infrastructure\persistence\repository' = 'com.eya.employeemanagement.infrastructure.persistence.repository'
    'infrastructure\config' = 'com.eya.employeemanagement.infrastructure.config'
    'infrastructure\security' = 'com.eya.employeemanagement.infrastructure.security'
    'infrastructure\storage' = 'com.eya.employeemanagement.infrastructure.storage'
    'application\service\impl' = 'com.eya.employeemanagement.application.service.impl'
    'presentation\web\controller' = 'com.eya.employeemanagement.presentation.web.controller'
    'presentation\dto' = 'com.eya.employeemanagement.presentation.dto'
    'presentation\mapper' = 'com.eya.employeemanagement.presentation.mapper'
    'presentation\exception' = 'com.eya.employeemanagement.presentation.exception'
}
foreach ($rel in $packageMap.Keys) {
    $dir = Join-Path $root $rel
    if (-not (Test-Path $dir)) { continue }
    Get-ChildItem $dir -Filter "*.java" | ForEach-Object {
        $content = Get-Content $_.FullName -Raw -Encoding UTF8
        $pkg = $packageMap[$rel]
        $content = $content -replace 'package\s+com\.eya\.employeemanagement\.[^;]+;', "package $pkg;"
        Set-Content $_.FullName $content -Encoding UTF8 -NoNewline
    }
}

Write-Host "SOLID file moves done. Add interfaces and rename impl classes next."
