#!/usr/bin/env bash
# Uso: ./publicar.sh https://github.com/SEU_USUARIO/transferencias-api.git
set -euo pipefail
[ $# -eq 1 ] || { echo "Uso: $0 <url-do-repositorio>"; exit 1; }
mvn -B verify
git init
git config user.name "Gustavo"
git config user.email "gustavo.oliveira.jj2@gmail.com"
git add .
git commit -m "feat: api de transferencias"
git branch -M main
git remote add origin "$1"
git push -u origin main
