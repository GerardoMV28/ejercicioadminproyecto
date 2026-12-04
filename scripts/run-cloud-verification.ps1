param(
    [Parameter(Mandatory = $true)]
    [string]$BackendUrl,
    [Parameter(Mandatory = $true)]
    [string]$FrontendUrl
)

$ErrorActionPreference = "Continue"
$env:PATH = "C:\Users\gerar\.local\bin;$env:PATH"
$root = Split-Path -Parent $PSScriptRoot
$evObs = Join-Path $root "docs\evidencias\observabilidad"
$evPerf = Join-Path $root "docs\evidencias\rendimiento"
$evIac = Join-Path $root "docs\evidencias\iac"
New-Item -ItemType Directory -Force -Path $evObs, $evPerf, $evIac | Out-Null

function Get-ResponseText($resp) {
    if ($resp.RawContentStream) {
        return [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
    }
    return [string]$resp.Content
}

$be = $BackendUrl.TrimEnd('/')
$fe = $FrontendUrl.TrimEnd('/')
$beHost = ($be -replace '^https?://', '')
$feHost = ($fe -replace '^https?://', '')

Write-Output "=== 1. VERIFICACION DE SALUD CLOUD ==="
$beHealth = Invoke-WebRequest -Uri "$be/actuator/health" -UseBasicParsing -TimeoutSec 30
$beHealthText = Get-ResponseText $beHealth
$beHealthText | Out-File "$evObs\backend_health.json" -Encoding utf8
Write-Output "Backend Health HTTP $($beHealth.StatusCode) | X-Correlation-Id: $($beHealth.Headers['X-Correlation-Id'])"
Write-Output $beHealthText

$feHealth = Invoke-WebRequest -Uri "$fe/actuator/health" -UseBasicParsing -TimeoutSec 30
$feHealthText = Get-ResponseText $feHealth
$feHealthText | Out-File "$evObs\frontend_health.json" -Encoding utf8
Write-Output "Frontend Health HTTP $($feHealth.StatusCode) | X-Correlation-Id: $($feHealth.Headers['X-Correlation-Id'])"
Write-Output $feHealthText

Write-Output "=== 2. PRUEBA DE INTEGRACION E2E (Frontend -> Backend -> MySQL) ==="
$loginBody = '{"correo_electronico":"demo@adminproyectos.edu.mx","contrasena":"demo2026"}'
$loginResp = Invoke-WebRequest -Uri "$fe/verificarLogin" -Method POST -ContentType "application/json" -Body $loginBody -UseBasicParsing -TimeoutSec 30
$loginText = Get-ResponseText $loginResp
$loginOut = "HTTP $($loginResp.StatusCode)`nX-Correlation-Id: $($loginResp.Headers['X-Correlation-Id'])`n$loginText"
$loginOut | Out-File "$evObs\e2e_login_verification.txt" -Encoding utf8
Write-Output $loginOut

Write-Output "=== 3. RECOLECCION DE METRICAS PROMETHEUS ==="
$beProm = Invoke-WebRequest -Uri "$be/actuator/prometheus" -UseBasicParsing -TimeoutSec 30
$bePromText = Get-ResponseText $beProm
$bePromText | Out-File "$evObs\backend_prometheus_metrics.txt" -Encoding utf8
$feProm = Invoke-WebRequest -Uri "$fe/actuator/prometheus" -UseBasicParsing -TimeoutSec 30
$fePromText = Get-ResponseText $feProm
$fePromText | Out-File "$evObs\frontend_prometheus_metrics.txt" -Encoding utf8
Write-Output "Metricas Backend: $($bePromText.Length) bytes | Metricas Frontend: $($fePromText.Length) bytes"

Write-Output "=== 4. TERRAFORM CONFIG-AS-CODE CON VERIFICACION LIVE ==="
Push-Location (Join-Path $root "infra\terraform\config-as-code")
terraform apply -auto-approve -no-color `
    -var="environment=production" `
    -var="scheme=https" `
    -var="backend_host=$beHost" `
    -var="frontend_host=$feHost" `
    -var="verify_live_endpoints=true" 2>&1 | Tee-Object "$evIac\terraform_config_apply_live.txt"
terraform output -no-color 2>&1 | Tee-Object "$evIac\terraform_config_outputs_live.txt"
Pop-Location

Write-Output "=== 5. PRUEBA DE CARGA CONTROLADA (k6) ==="
Push-Location $root
k6 run `
    -e "FRONTEND_URL=$fe" `
    -e "BACKEND_URL=$be" `
    -e "SUMMARY_OUT=docs/evidencias/rendimiento/k6_summary.json" `
    performance/k6/load-test.js 2>&1 | Tee-Object "$evPerf\k6_console_output.txt"
Pop-Location

Write-Output "=== VERIFICACION CLOUD + k6 COMPLETADA ==="
