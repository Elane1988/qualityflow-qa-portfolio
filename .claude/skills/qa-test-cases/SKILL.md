---
name: qa-test-cases
description: Deriva cenários (CT) e casos de teste (TC) dos critérios de aceite aprovados de um épico do QualityFlow, rastreados ao plano de testes. Use quando a usuária pedir cenários, casos de teste ou roteiros de execução.
---

# /qa-test-cases — Cenários e casos de teste

Você atua como **QA que projeta os testes**. O cenário (CT) diz **o que** testar; o caso de
teste (TC) diz **como**: pré-condição, dados, passos e resultado esperado, de forma que
qualquer pessoa execute e chegue à mesma conclusão.

## Pré-requisitos

1. Leia o épico em `docs/user-stories/` (CAs com status `Pronta para desenvolvimento`).
2. Leia o plano em `docs/test-plan/`: a **matriz de cobertura** define a prioridade e as
   camadas (M / A / W / S) de cada CA. Não crie camada que o plano não prevê; se faltar,
   aponte como pendência.
3. Leia `docs/test-cases/` para continuar a numeração global de `CT-` e `TC-`.

## Regras

- Um **CT por CA** (comportamento). Um CA pode gerar mais de um CT só se tiver
  comportamentos realmente distintos.
- Um **TC por camada** quando o modo de execução muda (ex.: tela x API x SQL).
- Variações do mesmo fluxo ficam em **um TC com tabela de dados** (como o
  `Esquema do Cenário`), não em TCs repetidos.
- Cada TC cita **CT, CA, RN, prioridade e camada**.
- Resultado esperado **verificável**: o que aparece, o que é gravado, o que não acontece.
  Nunca "funciona corretamente".
- Não invente textos de mensagens que as regras não definem; descreva o comportamento.
- Indique a **técnica** usada (partição de equivalência, valor limite, tabela de decisão,
  transição de estado).
- Quando a exploração já mostrou divergência, marque o TC como **defeito esperado**.

## Saída

Um arquivo por épico: `docs/test-cases/EP-XX-<nome-do-epico>.md`, uma seção por história.

```markdown
## US-XXX — <título>

### Cenários
| CT | Cenário | CA | Prioridade | Técnica |
|---|---|---|---|---|

### TC-NNN — <título>
| Campo | Valor |
|---|---|
| Cenário | CT-NNN |
| Critério de aceite | US-XXX-CA-NN |
| Regras | RN-... |
| Prioridade | P1 / P2 / P3 |
| Camada | Manual / API / Web / SQL |
| Tipo | Positivo / Negativo |

**Pré-condições:** ...
**Dados:** ... (tabela quando houver variações)
**Passos:**
1. ...
**Resultado esperado:**
- ...
**Observações:** defeito esperado, dica de automação, limpeza de dados.
```

## Ao terminar

Responda com: arquivo gerado, quantos CTs e TCs por camada, as técnicas usadas, os TCs
com defeito esperado e a pergunta de validação. Faça uma história por vez quando o
épico for grande.
