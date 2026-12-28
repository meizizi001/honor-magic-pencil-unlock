#!/bin/bash
set -e
cd /home/hatch/workspace/honor-tablet-pen/lsp
export PATH=/home/hatch/workspace/android-build/jdk-17.0.21.1+2/bin:$PATH
BT=/home/hatch/workspace/android-build/sdk/build-tools-tmp/android-14
AJ=/home/hatch/workspace/android-build/sdk/platforms-tmp/android-34/android.jar
chmod +x $BT/*
mkdir -p build/classes build/stub-classes
javac -encoding UTF-8 -cp $AJ:libs/classes.jar:libs/svc/classes.jar -d build/classes $(find src -name '*.java')
/home/hatch/workspace/android-sdk/build-tools/35.0.0/d8 --lib $AJ --output build $(find build/classes -name '*.class') libs/svc/classes.jar
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/unsigned.apk -I $AJ --manifest AndroidManifest.xml -A assets build/res.zip
(cd build && zip -q unsigned.apk classes.dex)
zip -q build/unsigned.apk META-INF/xposed/module.prop META-INF/xposed/java_init.list META-INF/xposed/scope.list
[ -f build/debug.keystore ] || keytool -genkeypair -keystore build/debug.keystore -storepass android -keypass android -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=PenFlip"
$BT/zipalign -f 4 build/unsigned.apk build/aligned.apk
$BT/apksigner sign --ks build/debug.keystore --ks-pass pass:android --key-pass pass:android --out "解锁荣耀手写笔.apk" build/aligned.apk
$BT/apksigner verify "解锁荣耀手写笔.apk"
ls -lh "解锁荣耀手写笔.apk"
