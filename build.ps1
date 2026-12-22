param(
  [Parameter(Mandatory=$true)][string]$SdkRoot,
  [Parameter(Mandatory=$true)][string]$JavaHome,
  [Parameter(Mandatory=$true)][string]$DepsDir
)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$SdkRoot = (Resolve-Path -LiteralPath $SdkRoot).Path
$JavaHome = (Resolve-Path -LiteralPath $JavaHome).Path
$DepsDir = (Resolve-Path -LiteralPath $DepsDir).Path
Set-Location $PSScriptRoot
$bin = Join-Path $JavaHome 'bin'
$t = Join-Path $SdkRoot 'build-tools/35.0.0'
$android = Join-Path $SdkRoot 'platforms/android-35/android.jar'
$deps = @('api','provider','shared','aidl') | ForEach-Object {Join-Path $DepsDir "$_/classes.jar"}
foreach ($p in @($android, "$t/aapt2.exe", "$t/lib/d8.jar", "$t/zipalign.exe", "$bin/javac.exe", "$bin/java.exe", "$bin/jar.exe") + $deps) {
  if (!(Test-Path -LiteralPath $p -PathType Leaf)) { throw "Missing dependency: $p" }
}
if (Test-Path -LiteralPath obj) { throw 'Existing obj directory: move it aside or remove it yourself before a clean build.' }
New-Item -ItemType Directory -Force obj/cls,obj/dex | Out-Null
& "$t/aapt2.exe" compile --dir res -o obj/res.zip
& "$t/aapt2.exe" link -A assets -I $android --manifest AndroidManifest.xml -o obj/base.apk obj/res.zip
& "$bin/javac.exe" -encoding UTF-8 --release 11 -cp ($android+';'+($deps -join ';')) -d obj/cls @(Get-ChildItem src/*.java -Name | ForEach-Object {"src/$_"})
& "$bin/jar.exe" cf obj/app.jar -C obj/cls .
& "$bin/java.exe" -cp "$t/lib/d8.jar" com.android.tools.r8.D8 --min-api 30 --lib $android --output obj/dex obj/app.jar @deps
& "$bin/jar.exe" uf obj/base.apk -C obj/dex classes.dex Shizuku-API-LICENSE.txt
& "$t/zipalign.exe" -f 4 obj/base.apk obj/aligned.apk
Write-Host 'Unsigned APK: obj/aligned.apk — sign it with your own key.'
