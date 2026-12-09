# BUG-003 — Mensagem de erro do login revela se o e-mail está cadastrado

| Campo | Valor |
|---|---|
| Status | Aberto · **risco aceito pelo PO** (2026-12-09), correção adiada |
| Severidade | **Média** |
| Prioridade | **Média** (PO, 2026-12-02) |
| Regra violada | RN-012: mensagens de erro do login não revelam se a conta existe |
| Critério de aceite | US-002-CA-04 |
| Caso de teste | TC-013 |
| Evidência | [Execução 01: E-113](../test-evidence/v1-execucao-01.md) · exploração inicial E-01 e E-02 ([requisitos](../business-requirements/01-v1-conta-do-cliente.md)) |
| Ambiente | Local (Docker): WordPress 7.1.5 · WooCommerce 11.3.1 · Storefront 4.6.2 · Chromium |
| Encontrado em | 2026-12-02, exploração do discovery; confirmado na execução 01 |
| Jira | [QF-27](https://lane123nibi.atlassian.net/browse/QF-27) |

## Descrição

O login responde com mensagens diferentes para um e-mail cadastrado (com senha errada) e
para um e-mail que não existe. A mensagem do e-mail cadastrado ainda repete o e-mail. Com
isso, qualquer pessoa descobre quais e-mails têm conta na loja (**enumeração de
usuários**).

## Passos para reproduzir

1. Abrir http://localhost:8080/my-account/ sem estar logado.
2. Em "Entrar", informar `cliente.existente@qualityflow.test` e a senha `SenhaErrada#123`.
   Clicar em **"Acessar"** e anotar a mensagem.
3. Informar `nao.existe@qualityflow.test` e a senha `SenhaErrada#123`. Clicar em
   **"Acessar"** e anotar a mensagem.

## Resultado esperado

A mesma mensagem genérica nos dois casos, sem indicar se o e-mail está cadastrado e sem
repetir o e-mail (RN-012).

## Resultado obtido

| E-mail | Mensagem |
|---|---|
| Cadastrado | "Erro: a senha fornecida para o e-mail cliente.existente@qualityflow.test está incorreta. Perdeu a senha?" |
| Não cadastrado | "Endereço de e-mail desconhecido. Verifique novamente ou tente seu nome de usuário." |

## Impacto

Um atacante monta uma lista de e-mails de clientes reais para phishing ou tentativas de
senha direcionadas. Isso é agravado pela ausência de bloqueio por tentativas (PEND-006).

## Causa provável (hipótese)

Mensagens padrão do WordPress para os erros de e-mail inválido e senha incorreta,
exibidas sem tratamento pelo WooCommerce.

## Observações

- O mesmo ocorre com **nome de usuário** ("a senha informada para o usuário … está
  incorreta"), conforme a observação O-04 da execução 01.
- Comportamento padrão da plataforma: a correção exige customização das mensagens (filtro
  de erros de autenticação) ou um plugin de segurança. A decisão é do PO.
- Reteste: TC-013.

## Decisão do PO (2026-12-09)

Risco aceito para a V1: o defeito continua aberto e a correção fica para uma próxima versão.
O teste automatizado continua no grupo `defeito-aberto` (`mvnw test -Pdefeitos-abertos`) e
serve de reteste quando houver correção. Reteste 01: segue reprovado, como esperado
([evidência](../test-evidence/v1-reteste-01.md)).
