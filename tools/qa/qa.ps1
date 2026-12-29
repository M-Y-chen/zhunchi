<#
.SYNOPSIS
  QA helper for the Zhunchi Android ruler project (Windows PowerShell 5.1; there is no pwsh on this host).
.DESCRIPTION
  Thin wrapper around adb / emulator. Pure ASCII on purpose so encoding can never break parsing in PS 5.1.
  Artifacts default to tools/qa/artifacts/. Does not create/wipe AVDs. Defaults to emulator-5554.
.EXAMPLE
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 status
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 start -Wait
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 shot -Out tools/qa/artifacts/boot.png
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 dump -Out tools/qa/artifacts/ui.xml
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 tap -X 540 -Y 1200
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 swipe -X1 540 -Y1 1800 -X2 540 -Y2 600 -Duration 400
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 rotate -Rotation 1
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 launch -Package com.zhunchi.ruler.debug
  powershell -NoProfile -ExecutionPolicy Bypass -File tools/qa/qa.ps1 errors -Out tools/qa/artifacts/logcat-errors.log
#>
param(
  [Parameter(Position = 0)]
  [string]$Command = 'status',
  [string]$Avd = 'lh_android',
  [string]$Serial = '',
  [string]$Out = '',
  [int]$X = 0,
  [int]$Y = 0,
  [int]$X1 = 0,
  [int]$Y1 = 0,
  [int]$X2 = 0,
  [int]$Y2 = 0,
  [int]$Duration = 300,
  [ValidateSet(0, 1, 2, 3)]
  [int]$Rotation = 0,
  [string]$Package = '',
  [string]$Activity = '',
  [string]$Apk = '',
  [string]$Text = '',
  [string]$Key = '',
  [int]$Timeout = 240,
  [int]$Lines = 0,
  [string]$Gpu = 'swiftshader_indirect',
  [switch]$Wait,
  [switch]$Full,
  [switch]$Clear
)

# PS 5.1 turns native stderr into terminating errors under 'Stop'; adb prints harmless
# notices to stderr (uiautomator/logcat), so use 'Continue' and check exit codes/text explicitly.
$ErrorActionPreference = 'Continue'
$ProgressPreference = 'SilentlyContinue'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}

# ---- Fixed toolchain paths (caller does not need to set env vars) -----------
$ToolRoot = 'F:\Study\toolchains'
$QaRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$Artifacts = Join-Path $QaRoot 'artifacts'
if (-not (Test-Path $Artifacts)) { New-Item -ItemType Directory -Force -Path $Artifacts | Out-Null }

if (-not $env:JAVA_HOME -and (Test-Path "$ToolRoot\jdk-17.0.2")) { $env:JAVA_HOME = "$ToolRoot\jdk-17.0.2" }
if (-not $env:ANDROID_HOME -and (Test-Path "$ToolRoot\android-sdk")) { $env:ANDROID_HOME = "$ToolRoot\android-sdk" }
if (-not $env:ANDROID_SDK_ROOT -and $env:ANDROID_HOME) { $env:ANDROID_SDK_ROOT = $env:ANDROID_HOME }
$extraPath = @("$ToolRoot\jdk-17.0.2\bin", "$ToolRoot\android-sdk\platform-tools", "$ToolRoot\android-sdk\emulator")
foreach ($p in $extraPath) {
  if ((Test-Path $p) -and ($env:Path -notlike "*$p*")) { $env:Path = "$p;$env:Path" }
}
$AdbExe = Join-Path $env:ANDROID_HOME 'platform-tools\adb.exe'
$EmulatorExe = Join-Path $env:ANDROID_HOME 'emulator\emulator.exe'
if (-not (Test-Path $AdbExe)) { $AdbExe = 'adb' }
if (-not (Test-Path $EmulatorExe)) { $EmulatorExe = 'emulator' }

# ---- Small helpers ------------------------------------------------------------
function Fail([string]$Message) {
  Write-Host "ERROR: $Message" -ForegroundColor Red
  exit 1
}
function Info([string]$Message) { Write-Host $Message }
function Get-OnlineSerial {
  $devLines = & $AdbExe devices 2>$null
  foreach ($line in ($devLines -split "`r?`n")) {
    if ($line -match '^(\S+)\tdevice(\s|$)') {
      $s = $Matches[1]
      if (-not $Serial -or $s -eq $Serial) { return $s }
    }
  }
  return $null
}
function Get-Serial {
  $s = Get-OnlineSerial
  if (-not $s) { Fail "No online adb device (expected emulator-5554). Run: qa.ps1 start -Wait" }
  return $s
}
function Resolve-OutPath([string]$Path, [string]$DefaultName) {
  if (-not $Path) { $Path = Join-Path $Artifacts $DefaultName }
  elseif (-not [System.IO.Path]::IsPathRooted($Path)) { $Path = Join-Path (Get-Location).Path $Path }
  $dir = Split-Path -Parent $Path
  if ($dir -and -not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  return [System.IO.Path]::GetFullPath($Path)
}
function Write-BootTiming {
  $startFile = Join-Path $Artifacts 'emulator-start.txt'
  $jsonFile = Join-Path $Artifacts 'boot-completed.json'
  if (Test-Path $startFile) {
    $startedText = (Get-Content $startFile -Raw).Trim()
    if (Test-Path $jsonFile) {
      $existing = Get-Content $jsonFile -Raw -Encoding UTF8 | ConvertFrom-Json
      if ($existing.emulator_start -eq $startedText) {
        Info "BOOT_ELAPSED_SECONDS=$($existing.elapsed_seconds) (recorded for current emulator run)"
        return
      }
    }
    $started = [datetime]::Parse($startedText)
    $elapsed = [math]::Round(((Get-Date) - $started).TotalSeconds, 1)
    $now = (Get-Date).ToString('o')
    [pscustomobject]@{ emulator_start = $startedText; boot_completed_at = $now; elapsed_seconds = $elapsed } | ConvertTo-Json | Set-Content $jsonFile -Encoding utf8
    Info "BOOT_ELAPSED_SECONDS=$elapsed (since $($started.ToString('HH:mm:ss')))"
  }
}

# ---- Emulator start / wait / stop --------------------------------------------
function Start-Emulator {
  $online = Get-OnlineSerial
  if ($online) { Info "Emulator already online: $online"; return }
  $running = Get-Process -ErrorAction SilentlyContinue | Where-Object { $_.ProcessName -match '^(emulator|qemu-system-x86_64)' }
  if ($running) {
    Info ("Emulator process already exists (PID: " + (($running | ForEach-Object { "$($_.ProcessName):$($_.Id)" }) -join ', ') + '); not starting a duplicate.')
    return
  }
  $log = Join-Path $Artifacts 'emulator.log'
  $errLog = Join-Path $Artifacts 'emulator.err.log'
  $emuArgs = @('-avd', $Avd, '-no-window', '-no-audio', '-no-boot-anim', '-gpu', $Gpu, '-no-snapshot-save')
  $started = Get-Date
  $p = Start-Process -FilePath $EmulatorExe -ArgumentList $emuArgs -RedirectStandardOutput $log -RedirectStandardError $errLog -WindowStyle Hidden -PassThru
  $started.ToString('o') | Set-Content (Join-Path $Artifacts 'emulator-start.txt') -Encoding utf8
  Info "Started emulator '$Avd' PID=$($p.Id) at $($started.ToString('HH:mm:ss')); log: $log"
  Info "Args: emulator $($emuArgs -join ' ')"
}
function Wait-Boot {
  if ($Timeout -lt 1) { $Timeout = 240 }
  $sw = [System.Diagnostics.Stopwatch]::StartNew()
  $lastNote = ''
  $lastPrint = -10
  while ($sw.Elapsed.TotalSeconds -lt $Timeout) {
    $s = Get-OnlineSerial
    if ($s) {
      $bc = ((& $AdbExe -s $s shell getprop sys.boot_completed 2>$null) | Out-String).Trim()
      if ($bc -eq '1') {
        Info "Device $s boot_completed=1 after $([math]::Round($sw.Elapsed.TotalSeconds,1))s"
        Write-BootTiming
        return $s
      }
      $lastNote = "online, boot_completed='$bc'"
    } else {
      $lastNote = 'device not online yet'
    }
    $t = [math]::Round($sw.Elapsed.TotalSeconds)
    if (($t - $lastPrint) -ge 15) { Info "[$t s] $lastNote"; $lastPrint = $t }
    Start-Sleep -Seconds 3
  }
  Fail "Timed out waiting for boot (${Timeout}s, last state: $lastNote). See $Artifacts\emulator.log / emulator.err.log"
}

# ---- Commands -----------------------------------------------------------------
function Show-Status {
  $online = Get-OnlineSerial
  $procs = Get-Process -ErrorAction SilentlyContinue | Where-Object { $_.ProcessName -match '^(emulator|qemu-system-x86_64)' }
  $procText = 'none'
  if ($procs) { $procText = (($procs | ForEach-Object { "$($_.ProcessName):$($_.Id)" }) -join ', ') }
  Info "AVD=$Avd  processes=$procText"
  if (-not $online) {
    Info 'adb: no online device'
    if (Test-Path (Join-Path $Artifacts 'emulator.err.log')) { Info '--- last lines of emulator.err.log ---'; Get-Content (Join-Path $Artifacts 'emulator.err.log') -Tail 8 }
    exit 2
  }
  $s = $online
  function G([string]$cmd) { ((& $AdbExe -s $s shell $cmd 2>$null) | Out-String).Trim() }
  Info "serial=$s  state=device"
  Info "android=$(G 'getprop ro.build.version.release')  sdk=$(G 'getprop ro.build.version.sdk')  abi=$(G 'getprop ro.product.cpu.abi')"
  Info "wm_size=$(G 'wm size' | Select-String -Pattern 'Physical size:.*' | ForEach-Object { $_.Matches[0].Value } | Select-Object -First 1)"
  Info "wm_density=$(G 'wm density' | Select-String -Pattern 'Physical density:.*' | ForEach-Object { $_.Matches[0].Value } | Select-Object -First 1)"
  Info "rotation=$(G 'settings get system user_rotation')  accelerometer_rotation=$(G 'settings get system accelerometer_rotation')"
  Info "wakefulness=$(G 'dumpsys power' | Select-String -Pattern 'mWakefulness=[A-Za-z]+' | ForEach-Object { $_.Matches[0].Value } | Select-Object -First 1)"
  $focus = G 'dumpsys window' | Select-String -Pattern 'mCurrentFocus=.*' | ForEach-Object { $_.Matches[0].Value } | Select-Object -First 1
  Info "focus=$focus"
  Info "boot_completed=$(G 'getprop sys.boot_completed')  bootanim=$(G 'getprop init.svc.bootanim')"
  Info "top_activity=$(G 'dumpsys activity activities' | Select-String -Pattern 'topResumedActivity=.*' | ForEach-Object { $_.Matches[0].Value } | Select-Object -First 1)"
  if (Test-Path (Join-Path $Artifacts 'boot-completed.json')) { Info ("boot_json=" + ((Get-Content (Join-Path $Artifacts 'boot-completed.json') -Raw).Trim())) }
}

function Save-Screenshot {
  $path = Resolve-OutPath $Out 'screen.png'
  $s = Get-Serial
  $tmpErr = Join-Path $Artifacts '.screencap.err'
  $p = Start-Process -FilePath $AdbExe -ArgumentList @('-s', $s, 'exec-out', 'screencap', '-p') -RedirectStandardOutput $path -RedirectStandardError $tmpErr -NoNewWindow -Wait -PassThru
  $errText = if (Test-Path $tmpErr) { (Get-Content $tmpErr -Raw -ErrorAction SilentlyContinue) } else { '' }
  if (Test-Path $tmpErr) { Remove-Item $tmpErr -Force -ErrorAction SilentlyContinue }
  if ($p.ExitCode -ne 0) { Fail "screencap failed (exit $($p.ExitCode)): $errText" }
  $bytes = [System.IO.File]::ReadAllBytes($path)
  if ($bytes.Length -lt 24 -or $bytes[0] -ne 0x89 -or $bytes[1] -ne 0x50 -or $bytes[2] -ne 0x4E -or $bytes[3] -ne 0x47) { Fail "Not a valid PNG: $path ($($bytes.Length) bytes)" }
  $w = ([int]$bytes[16] -shl 24) -bor ([int]$bytes[17] -shl 16) -bor ([int]$bytes[18] -shl 8) -bor [int]$bytes[19]
  $h = ([int]$bytes[20] -shl 24) -bor ([int]$bytes[21] -shl 16) -bor ([int]$bytes[22] -shl 8) -bor [int]$bytes[23]
  Info "SHOT_OK path=$path bytes=$($bytes.Length) size=${w}x${h}"
}

function Save-UiDump {
  $path = Resolve-OutPath $Out 'ui.xml'
  $s = Get-Serial
  $ok = $false; $last = ''
  $errFile = Join-Path $Artifacts '.uidump.err'
  for ($i = 1; $i -le 4; $i++) {
    # First dump after boot can transiently fail with "null root node"; retry.
    $r = & $AdbExe -s $s shell uiautomator dump /sdcard/window_dump.xml 2>$errFile | Out-String
    if ($r -match 'dumped to') { $ok = $true; break }
    $errText = if (Test-Path $errFile) { (Get-Content $errFile -Raw -ErrorAction SilentlyContinue) } else { '' }
    $last = ($r + ' ' + $errText).Trim(); Start-Sleep -Milliseconds 1200
  }
  if (Test-Path $errFile) { Remove-Item $errFile -Force -ErrorAction SilentlyContinue }
  if (-not $ok) { Fail "uiautomator dump failed: $last" }
  $pull = & $AdbExe -s $s pull /sdcard/window_dump.xml $path 2>$null | Out-String
  if ($LASTEXITCODE -ne 0) { Fail "adb pull window_dump.xml failed: $($pull.Trim())" }
  $xml = Get-Content $path -Raw -Encoding UTF8
  if ($xml -notmatch '<hierarchy') { Fail "UI dump has no <hierarchy>: $path" }
  $nodes = ([regex]::Matches($xml, '<node\b')).Count
  Info "UI_DUMP_OK path=$path bytes=$((Get-Item $path).Length) nodes=$nodes"
}

function Rotate-Screen {
  $s = Get-Serial
  # On API 36, changing settings alone does not rotate the foreground launcher/app;
  # 'wm fixed-to-user-rotation enabled' is required for a real rotation in QA.
  & $AdbExe -s $s shell wm fixed-to-user-rotation enabled 2>$null | Out-Null
  & $AdbExe -s $s shell settings put system accelerometer_rotation 0 | Out-Null
  & $AdbExe -s $s shell settings put system user_rotation $Rotation | Out-Null
  Start-Sleep -Milliseconds 1200
  $u = ((& $AdbExe -s $s shell settings get system user_rotation 2>$null) | Out-String).Trim()
  $a = ((& $AdbExe -s $s shell settings get system accelerometer_rotation 2>$null) | Out-String).Trim()
  $win = ((& $AdbExe -s $s shell dumpsys window displays 2>$null) | Out-String)
  $m = [regex]::Match($win, 'mRotation=(\d)')
  $actual = if ($m.Success) { $m.Groups[1].Value } else { '?' }
  Info "ROTATE_OK requested=$Rotation user_rotation=$u accelerometer_rotation=$a display_mRotation=$actual"
}

function Start-App {
  if (-not $Package) { Fail 'launch requires -Package <pkg> (optional -Activity full or relative name)' }
  $s = Get-Serial
  # The debug package id has a '.debug' suffix while activity classes live in the
  # namespace package (e.g. com.zhunchi.ruler.MainActivity). Resolve the launcher
  # component from the system instead of naively building "$Package/$Activity".
  $res = ((& $AdbExe -s $s shell cmd package resolve-activity --brief -c android.intent.category.LAUNCHER $Package 2>$null) | Out-String).Trim()
  $resolved = ($res -split "`r?`n" | Where-Object { $_ -match '^[\w.]+/[\w.$]+' } | Select-Object -Last 1)
  if ($resolved) { $resolved = $resolved.Trim() }
  $component = ''
  if ($Activity -and $Activity -match '/') {
    $component = $Activity
  } elseif ($resolved) {
    if (-not $Activity) {
      $component = $resolved
    } elseif ($Activity.StartsWith('.')) {
      $resClass = ($resolved -split '/', 2)[1]
      $base = $resClass.Substring(0, $resClass.LastIndexOf('.'))
      $candidate = "$base$Activity"
      if ($candidate -eq $resClass) { $component = $resolved } else { $component = "$Package/$candidate" }
    } else {
      $component = "$Package/$Activity"
    }
  } elseif ($Activity) {
    $component = "$Package/$Activity"
  }
  if (-not $component) { Fail "Cannot resolve launcher activity for $Package. Installed? Try: shell -Text 'pm list packages | grep zhunchi'" }
  $out = & $AdbExe -s $s shell am start -W -n $component 2>&1 | Out-String
  Info $out.TrimEnd()
  if ($out -match '(?m)^Error|does not exist|Exception|Permission Denial') { Fail "am start failed: $($out.Trim())" }
  if ($out -notmatch 'Status: ok' -and $out -notmatch 'Warning: Activity not started') { Fail "am start did not report Status: ok: $($out.Trim())" }
  Info "LAUNCHED component=$component"
}

function Export-Logcat {
  $s = Get-Serial
  if ($Clear) { & $AdbExe -s $s logcat -c | Out-Null; Info 'logcat buffer cleared'; return }
  $path = Resolve-OutPath $Out 'logcat-errors.log'
  $filter = if ($Full) { '*:V' } else { '*:E' }
  $raw = & $AdbExe -s $s logcat -d -v threadtime -b main -b system -b crash $filter 2>$null | Out-String
  if ($LASTEXITCODE -ne 0) { Fail 'adb logcat failed' }
  $text = $raw -replace "`r`n", "`n"
  # PS variables are case-insensitive: never name a local array $lines (would overwrite $Lines).
  $logLines = @($text -split "`n" | Where-Object { $_ -ne '' })
  if ($Lines -gt 0 -and $logLines.Count -gt $Lines) { $logLines = $logLines | Select-Object -Last $Lines }
  if ($logLines.Count -eq 0) { Set-Content -Path $path -Value '' -Encoding utf8 }
  else { $logLines | Set-Content -Path $path -Encoding utf8 }
  Info "LOGCAT_OK path=$path lines=$($logLines.Count) filter=$filter full=$([bool]$Full)"
  if (-not $Full) {
    Info '--- logcat errors (last 6 lines) ---'
    $logLines | Select-Object -Last 6 | ForEach-Object { Info $_ }
  }
}

function Export-CrashLog {
  $s = Get-Serial
  $path = Resolve-OutPath $Out 'logcat-crash.log'
  $raw = & $AdbExe -s $s logcat -d -v threadtime -b crash 2>$null | Out-String
  if ($LASTEXITCODE -ne 0) { Fail 'adb logcat -b crash failed' }
  $crashLines = @(($raw -replace "`r`n", "`n") -split "`n" | Where-Object { $_ -ne '' })
  if ($crashLines.Count -eq 0) { Set-Content -Path $path -Value '' -Encoding utf8 }
  else { $crashLines | Set-Content -Path $path -Encoding utf8 }
  Info "CRASHLOG_OK path=$path lines=$($crashLines.Count)"
  $crashLines | Select-Object -Last 15 | ForEach-Object { Info $_ }
}

function Install-Apk {
  if (-not $Apk) { Fail 'install requires -Apk <apk path>' }
  $apkPath = $Apk
  if (-not [System.IO.Path]::IsPathRooted($apkPath)) { $apkPath = Join-Path (Get-Location).Path $apkPath }
  if (-not (Test-Path $apkPath)) { Fail "APK not found: $apkPath" }
  $s = Get-Serial
  $out = & $AdbExe -s $s install -r -t $apkPath 2>&1 | Out-String
  Info $out.TrimEnd()
  if ($LASTEXITCODE -ne 0 -or $out -notmatch 'Success') { Fail "adb install failed: $($out.Trim())" }
  Info "INSTALL_OK apk=$apkPath"
}

# ---- Dispatch -----------------------------------------------------------------
switch ($Command.ToLowerInvariant()) {
  'start' { Start-Emulator; if ($Wait) { [void](Wait-Boot) } }
  'start-emulator' { Start-Emulator; if ($Wait) { [void](Wait-Boot) } }
  'wait' { [void](Wait-Boot) }
  'wait-boot' { [void](Wait-Boot) }
  'status' { Show-Status }
  'devices' { & $AdbExe devices }
  'stop' {
    $s = Get-OnlineSerial
    if ($s) { & $AdbExe -s $s emu kill | Out-Null; Info "Sent 'emu kill' to $s" }
    else { Info 'No online adb device; nothing to kill via adb.' }
  }
  'shot' { Save-Screenshot }
  'screenshot' { Save-Screenshot }
  'dump' { Save-UiDump }
  'uiautomator' { Save-UiDump }
  'tap' {
    $s = Get-Serial
    & $AdbExe -s $s shell input tap $X $Y | Out-Null
    Info "TAP_OK x=$X y=$Y"
  }
  'swipe' {
    $s = Get-Serial
    & $AdbExe -s $s shell input swipe $X1 $Y1 $X2 $Y2 $Duration | Out-Null
    Info "SWIPE_OK x1=$X1 y1=$Y1 x2=$X2 y2=$Y2 duration=$Duration"
  }
  'rotate' { Rotate-Screen }
  'launch' { Start-App }
  'errors' { Export-Logcat }
  'logcat-errors' { Export-Logcat }
  'logcat' { Export-Logcat }
  'crashes' { Export-CrashLog }
  'crashlog' { Export-CrashLog }
  'install' { Install-Apk }
  'key' {
    if (-not $Key) { $Key = '82' }
    $s = Get-Serial
    & $AdbExe -s $s shell input keyevent $Key | Out-Null
    Info "KEY_OK key=$Key"
  }
  'text' {
    if (-not $Text) { Fail 'text requires -Text' }
    $s = Get-Serial
    $encoded = $Text -replace ' ', '%s'
    & $AdbExe -s $s shell input text $encoded | Out-Null
    Info "TEXT_OK text=$Text"
  }
  'unlock' {
    $s = Get-Serial
    & $AdbExe -s $s shell input keyevent 224 2>$null | Out-Null
    & $AdbExe -s $s shell wm dismiss-keyguard 2>$null | Out-Null
    & $AdbExe -s $s shell input keyevent 82 2>$null | Out-Null
    Start-Sleep -Milliseconds 700
    Info 'UNLOCK_SENT (KEYCODE_WAKEUP + wm dismiss-keyguard + MENU)'
  }
  'shell' {
    $s = Get-Serial
    & $AdbExe -s $s shell $Text
  }
  default { Fail "Unknown command '$Command'. Available: start, wait, status, devices, stop, shot, dump, tap, swipe, rotate, launch, errors, crashes, install, key, text, unlock, shell" }
}
