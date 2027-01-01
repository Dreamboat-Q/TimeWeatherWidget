# TimeWeatherWidget 一键构建：aapt2 -> javac -> d8 -> zipalign -> apksigner（不依赖 Gradle / 联网）
$ErrorActionPreference = 'Stop'
$proj = $PSScriptRoot
$sdk = 'C:\Android\sdk'
$bt = Join-Path $sdk 'build-tools\37.0.0'
$androidJar = Join-Path $sdk 'platforms\android-37.2\android.jar'
$build = Join-Path $proj 'build'
$versionName = '1.7'
$versionCode = 10
$outApk = Join-Path $proj ("TimeWeather-{0}.apk" -f $versionName)

if (Test-Path -LiteralPath $build) { Remove-Item -LiteralPath $build -Recurse -Force }
New-Item -ItemType Directory -Force -Path "$build\res-flat", "$build\gen", "$build\classes", "$build\dex" | Out-Null

Write-Host '[1/6] aapt2 compile'
& "$bt\aapt2.exe" compile --dir "$proj\app\res" -o "$build\res-flat\res.zip"
if ($LASTEXITCODE -ne 0) { throw 'aapt2 compile failed' }

Write-Host '[2/6] aapt2 link'
& "$bt\aapt2.exe" link -o "$build\base.apk" -I $androidJar --manifest "$proj\app\AndroidManifest.xml" -R "$build\res-flat\res.zip" --java "$build\gen" --min-sdk-version 30 --target-sdk-version 34 --version-code $versionCode --version-name $versionName --auto-add-overlay
if ($LASTEXITCODE -ne 0) { throw 'aapt2 link failed' }

Write-Host '[3/6] javac'
$sources = @()
$sources += (Get-ChildItem "$proj\app\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
$sources += (Get-ChildItem "$build\gen" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 -source 11 -target 11 -classpath $androidJar -d "$build\classes" @sources 2>&1 | ForEach-Object { Write-Host $_ }
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

Write-Host '[4/6] d8'
$classes = Get-ChildItem "$build\classes" -Recurse -Filter *.class | ForEach-Object { $_.FullName }
& "$bt\d8.bat" --release --lib $androidJar --min-api 30 --output "$build\dex" @classes 2>&1 | ForEach-Object { Write-Host $_ }
if ($LASTEXITCODE -ne 0) { throw 'd8 failed' }
if (-not (Test-Path "$build\dex\classes.dex")) { throw 'classes.dex missing' }

Write-Host '[5/6] add classes.dex to apk'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open("$build\base.apk", 'Update')
[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$build\dex\classes.dex", 'classes.dex') | Out-Null
$zip.Dispose()

Write-Host '[6/6] zipalign + sign'
& "$bt\zipalign.exe" -f -p 4 "$build\base.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw 'zipalign failed' }

$ks = Join-Path $proj 'keystore.jks'
if (-not (Test-Path -LiteralPath $ks)) {
    & "$env:JAVA_HOME\bin\keytool.exe" -genkeypair -keystore $ks -storepass timeweather -keypass timeweather -alias timeweather -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=TimeWeather, OU=Quanye, O=Quanye, L=Changsha, ST=Hunan, C=CN" 2>&1 | ForEach-Object { Write-Host $_ }
    if ($LASTEXITCODE -ne 0) { throw 'keytool failed' }
}
if (Test-Path -LiteralPath $outApk) { Remove-Item -LiteralPath $outApk -Force }
& "$bt\apksigner.bat" sign --ks $ks --ks-key-alias timeweather --ks-pass pass:timeweather --key-pass pass:timeweather --out $outApk "$build\aligned.apk" 2>&1 | ForEach-Object { Write-Host $_ }
if ($LASTEXITCODE -ne 0) { throw 'apksigner sign failed' }

& "$bt\apksigner.bat" verify --print-certs $outApk 2>&1 | Select-Object -First 3
& "$bt\aapt2.exe" dump badging $outApk | Select-String -Pattern "^package:|^sdkVersion|^targetSdkVersion|^application-label:|^launchable-activity" | ForEach-Object { Write-Host $_ }
Write-Host ("OK -> " + $outApk + " (" + (Get-Item -LiteralPath $outApk).Length + " bytes)")
