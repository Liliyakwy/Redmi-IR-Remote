$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:JAVA_HOME=(Get-Item tools/jdk* -Exclude *.zip | Select-Object -First 1).FullName
$bin="$env:JAVA_HOME/bin"
$b="tools/android-14"
$jar="tools/android-34/android.jar"
function Confirm-Result {if($LASTEXITCODE){throw "Build failed $LASTEXITCODE"}}
New-Item -ItemType Directory -Force out/classes | Out-Null
& "$b/aapt.exe" package -f -M AndroidManifest.xml -S res -A releaseAssets -I $jar -F out/base.apk
Confirm-Result
& "$bin/javac.exe" -encoding UTF-8 --release 8 -classpath $jar -d out/classes Main.java
Confirm-Result
& "$bin/jar.exe" cf out/app.jar -C out/classes .
& "$bin/java.exe" -cp "$b/lib/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib $jar --output out out/app.jar
Confirm-Result
Push-Location out
& "../$b/aapt.exe" add base.apk classes.dex
Pop-Location
Confirm-Result
& "$b/zipalign.exe" -f 4 out/base.apk out/aligned.apk
Confirm-Result
if(!(Test-Path tools/local.p12)){
$pass=[Guid]::NewGuid().ToString('N')
Set-Content tools/local.pass $pass -Encoding ascii
& "$bin/keytool.exe" -genkeypair -alias lamp -keystore tools/local.p12 -storepass $pass -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Local Lamp"
Confirm-Result
}
& "$bin/java.exe" -jar "$b/lib/apksigner.jar" sign --ks tools/local.p12 --ks-pass file:tools/local.pass --out Remote-K60-K70-K80.apk out/aligned.apk
Confirm-Result
& "$bin/java.exe" -jar "$b/lib/apksigner.jar" verify --verbose Remote-K60-K70-K80.apk
Confirm-Result


