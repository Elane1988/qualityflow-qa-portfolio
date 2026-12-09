#!/bin/sh
# Monta o resumo da execução (Markdown) a partir dos relatórios XML do JUnit (Surefire).
# Uso: sh .github/scripts/resumo.sh >> "$GITHUB_STEP_SUMMARY"

somar() { # $1 = pasta, $2 = atributo (tests, failures, errors, skipped)
  total=0
  for arquivo in "$1"/TEST-*.xml; do
    [ -f "$arquivo" ] || continue
    valor=$(grep -o "<testsuite [^>]*" "$arquivo" | grep -o " $2=\"[0-9]*\"" | head -1 | grep -o "[0-9]*")
    total=$((total + ${valor:-0}))
  done
  echo "$total"
}

linha() { # $1 = nome, $2 = pasta
  testes=$(somar "$2" tests)
  falhas=$(( $(somar "$2" failures) + $(somar "$2" errors) ))
  ignorados=$(somar "$2" skipped)
  aprovados=$((testes - falhas - ignorados))
  echo "| $1 | $testes | $aprovados | $falhas |"
}

echo "## QualityFlow · V1 Conta do cliente"
echo
echo "| Execução | Testes | Aprovados | Reprovados |"
echo "|---|---|---|---|"
linha "Regressão (decide o resultado)" resultados/regressao
linha "Reteste dos defeitos conhecidos (informativo)" resultados/reteste
echo
echo "O reteste cobre os defeitos com risco aceito pelo PO (BUG-002, BUG-003 e BUG-004):"
echo "enquanto eles existirem, esses testes **devem** falhar. Se algum passar, o defeito"
echo "deixou de acontecer e pode ser retestado e fechado."
echo
echo "Relatórios do JUnit e evidências do Playwright (capturas e *traces*) estão no"
echo "artefato **resultados-dos-testes**."
