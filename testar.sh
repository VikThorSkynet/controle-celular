#!/usr/bin/env bash
# Testes no computador (sem celular). Precisa de: openjdk-21, node 22, libandroid-json-java e "npm install" na pasta ponte.
set -euo pipefail
cd "$(dirname "$0")"
JSON=/usr/share/java/com.android.json.jar
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
P=app/src/br/com/agentecelular
javac -encoding UTF-8 -cp "$JSON" -d "$T" $P/{Gesto,Mapa,Protecao,Ponte}.java testes/*.java
java -cp "$T:$JSON" br.com.agentecelular.TesteLogica
node testes/ponta-a-ponta.mjs "$T" "$JSON"
