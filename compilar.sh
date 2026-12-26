#!/usr/bin/env bash
# Gera saida/agente-celular.apk no Ubuntu 24.04, só com pacotes do sistema:
#   sudo apt install openjdk-21-jdk-headless aapt apksigner zipalign dalvik-exchange libandroid-23-java android-framework-res
# A chave de assinatura fica em $ASSINATURA (padrão: saida/assinatura.jks). Guarde-a: sem ela, atualizar exige desinstalar.
set -euo pipefail
cd "$(dirname "$0")"
ANDROID=/usr/lib/android-sdk/platforms/android-23/android.jar
RECURSOS=/usr/share/android-framework-res/framework-res.apk
ASSINATURA="${ASSINATURA:-$PWD/saida/assinatura.jks}"
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
mkdir -p saida "$T"/{stubs,classes}

javac --release 8 -nowarn -Xlint:-options -encoding UTF-8 -cp "$ANDROID" -d "$T/stubs" $(find app/stubs -name '*.java')
javac --release 8 -Xlint:-options -encoding UTF-8 -cp "$T/stubs:$ANDROID" -d "$T/classes" $(find app/src -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output="$T/classes.dex" "$T/classes"
aapt package -f -M app/AndroidManifest.xml -S app/res -I "$RECURSOS" -F "$T/base.apk"
(cd "$T" && zip -q base.apk classes.dex)
zipalign -f 4 "$T/base.apk" "$T/alinhado.apk"
[ -f "$ASSINATURA" ] || keytool -genkeypair -keystore "$ASSINATURA" -storepass agente -alias agente \
  -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Agente Celular" 2>/dev/null
apksigner sign --ks "$ASSINATURA" --ks-pass pass:agente --out saida/agente-celular.apk "$T/alinhado.apk"
rm -f saida/agente-celular.apk.idsig
apksigner verify --min-sdk-version 30 saida/agente-celular.apk
ls -l saida/agente-celular.apk
