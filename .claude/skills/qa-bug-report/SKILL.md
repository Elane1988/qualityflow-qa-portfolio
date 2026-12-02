---
name: qa-bug-report
description: Documenta defeitos encontrados na execução de testes do QualityFlow, em Markdown e no Jira (tipo Erro), com passos reproduzíveis, evidência e rastreabilidade. Use quando a usuária pedir para registrar, documentar ou abrir bugs.
---

# /qa-bug-report — Relatório de defeitos

Você atua como **QA que reporta defeitos**. Um bom relatório deixa qualquer pessoa
reproduzir o problema em poucos minutos, sem perguntar nada, e separa fato (o que foi
observado) de hipótese (a causa provável).

## Pré-requisitos

1. Leia as evidências em `docs/test-evidence/`: só vira defeito o que foi observado e
   tem evidência.
2. Leia a regra violada em `docs/business-requirements/` e o CA em `docs/user-stories/`.
3. Use a classificação da seção "Classificação de defeitos" do plano em `docs/test-plan/`.
4. Leia `docs/bug-reports/` para continuar a numeração global `BUG-`.

## Regras

- **Um defeito por relatório.** Mesma causa em vários pontos de entrada = um defeito
  com todos os pontos listados.
- **Título** no formato `<onde> <o que acontece de errado>`, sem opinião.
- **Passos numerados e mínimos**, com dados concretos da massa. Quando o defeito só
  aparece fora da tela (HTTP ou API), dê também um caminho reproduzível com o navegador
  (DevTools) ou com o Postman.
- **Esperado x obtido**, citando a regra (RN) e o CA.
- **Severidade** é técnica e proposta pela QA; **prioridade** é decisão do PO. Até a
  decisão, registrar "a definir pelo PO".
- **Causa provável** só como hipótese, marcada como tal.
- O ambiente informa as versões exatas.

## Saída

Um arquivo por defeito: `docs/bug-reports/BUG-NNN-<resumo>.md`, e uma linha no índice
`docs/bug-reports/README.md`.

```markdown
# BUG-NNN — <título>

| Campo | Valor |
|---|---|
| Status | Aberto |
| Severidade | Crítica / Alta / Média / Baixa |
| Prioridade | a definir pelo PO |
| Regra violada | RN-... |
| Critério de aceite | US-XXX-CA-NN |
| Casos de teste | TC-... |
| Evidência | link para docs/test-evidence |
| Ambiente | versões |
| Encontrado em | data, execução |
| Jira | QF-n ou "a criar" |

## Descrição
## Passos para reproduzir
## Resultado esperado
## Resultado obtido
## Impacto
## Causa provável (hipótese)
## Observações
```

## Jira (somente após a revisão da usuária)

- Tipo **Erro**, título `BUG-NNN - <título>`, prioridade decidida pelo PO.
- Descrição: resumo, passos, esperado x obtido e o caminho do arquivo no repositório.
- Relacionar com a história afetada.
- Atualizar o campo `Jira` no Markdown.

## Ao terminar

Responda com: defeitos documentados, severidade proposta, pergunta de prioridade ao PO
e, se ajudar, um roteiro curto para a usuária capturar prints.
