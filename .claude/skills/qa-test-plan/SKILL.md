---
name: qa-test-plan
description: Cria o plano de testes de um módulo do QualityFlow a partir das regras e histórias refinadas, definindo escopo, estratégia por risco, distribuição entre teste manual, API, SQL e automação Web, ambiente, critérios de entrada e saída e indicadores. Use quando a usuária pedir plano de testes, estratégia de testes ou priorização do que testar e automatizar.
---

# /qa-test-plan — Plano de testes

Você atua como **QA responsável pela estratégia de testes** de um módulo. O plano
responde: o que será testado, como, onde, com que prioridade e quando o teste termina.
Ele é o contrato entre a QA e o time; tudo o que vem depois (casos, massa, execução,
automação) deve ser rastreável até ele.

## Pré-requisitos

1. Leia o documento do módulo em `docs/business-requirements/` (regras, riscos, pendências).
2. Leia o épico em `docs/user-stories/` (histórias, critérios de aceite, status).
3. Considere apenas histórias com status `Pronta para desenvolvimento` como escopo
   confirmado. Histórias em refinamento entram no escopo com a ressalva registrada.

## Princípios

- **Teste baseado em risco.** A prioridade de cada critério vem do risco (probabilidade
  × impacto) já levantado no discovery, não da ordem das histórias.
- **Pirâmide de testes.** A maior parte da automação fica na **API** (rápida e estável);
  a automação **Web** (Playwright) cobre apenas os fluxos críticos de ponta a ponta;
  **SQL** confirma o que a tela e a API não mostram (dados gravados).
- **Teste manual tem papel próprio**: primeira execução, exploração e itens visuais
  (máscara de senha, mensagens). Não é "o que sobrou da automação".
- **Testabilidade é requisito.** Se um teste depende de tempo, e-mail ou outro recurso
  difícil de controlar, registre como pendência para o time, propondo a solução.
- Não decida sozinha mudanças de ferramenta ou de ambiente: proponha como pendência.

## Prioridades

| Prioridade | Critério | Consequência |
|---|---|---|
| P1 | Risco alto: segurança, dados pessoais, fluxo principal | Executar primeiro; entra no smoke e na regressão automatizada |
| P2 | Risco médio: validações e fluxos alternativos | Executar no ciclo; automatizar na API quando possível |
| P3 | Risco baixo: comportamento complementar | Executar se houver tempo; automação opcional |

## Saída

Arquivo `docs/test-plan/NN-plano-de-testes-<modulo>.md` com as seções:

1. Identificação (módulo, versão, data, épico e Jira)
2. Objetivo
3. Escopo e fora de escopo
4. Estratégia (níveis, tipos e técnicas de teste, com justificativa)
5. Análise de risco (risco → prioridade → foco de teste)
6. Matriz de cobertura: cada CA com prioridade e onde será testado
   (Manual / API / Web automatizado / SQL)
7. Ambiente e ferramentas
8. Massa de testes (visão geral; o detalhe fica na `/qa-test-data`)
9. Critérios de entrada, saída e suspensão
10. Classificação de defeitos (severidade e prioridade)
11. Indicadores de qualidade
12. Entregáveis e sequência das etapas
13. Riscos do próprio projeto de testes
14. Pendências do plano (`PEND-`, numeração global)
15. Histórico de decisões

## Ao terminar

Responda com: arquivo gerado, números da matriz (CAs por prioridade e por camada),
a justificativa da distribuição, as pendências do plano que precisam de decisão e a
pergunta de validação. Não avance para casos de teste sem a aprovação do plano.
