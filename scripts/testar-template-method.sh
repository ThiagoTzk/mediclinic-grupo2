#!/usr/bin/env bash
# Compila o projeto e roda os testes do Template Method + a demonstração no ClinicaMain.
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf out && mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name '*.java')
echo "=== Testes automatizados (Template Method) ==="
java -cp out br.edu.clinica.service.relatorio.RelatorioTemplateTest
echo
echo "=== Demonstração no sistema (seção Template Method do ClinicaMain) ==="
java -Dstdout.encoding=UTF-8 -cp out br.edu.clinica.main.ClinicaMain | sed -n '/Template Method/,/Visitor/p' | sed '$d'
