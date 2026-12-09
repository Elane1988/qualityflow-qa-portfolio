# BUG-004 — Recuperação de senha responde diferente para e-mail não cadastrado

| Campo | Valor |
|---|---|
| Status | Aberto · **risco aceito pelo PO** (2026-12-09), correção adiada |
| Severidade | **Média** |
| Prioridade | **Média** (PO, 2026-12-02) |
| Regra violada | RN-012: a resposta da recuperação de senha não revela se a conta existe |
| Critério de aceite | US-004-CA-05 |
| Caso de teste | TC-023 |
| Evidência | [Execução 01: E-123](../test-evidence/v1-execucao-01.md) · exploração inicial E-03 ([requisitos](../business-requirements/01-v1-conta-do-cliente.md)) |
| Ambiente | Local (Docker): WordPress 7.1.5 · WooCommerce 11.3.1 · Storefront 4.6.2 · Chromium · Mailpit 1.34.1 |
| Encontrado em | 2026-12-02, exploração do discovery; confirmado na execução 01 |
| Jira | [QF-28](https://lane123nibi.atlassian.net/browse/QF-28) |

## Descrição

Ao pedir a redefinição de senha, um e-mail cadastrado recebe a confirmação de envio,
enquanto um e-mail não cadastrado recebe uma mensagem de erro. A diferença revela quais
e-mails têm conta na loja.

## Passos para reproduzir

1. Abrir http://localhost:8080/my-account/lost-password/ sem estar logado.
2. Informar `cliente.existente@qualityflow.test` e clicar em **"Redefinir senha"**.
   Anotar a mensagem.
3. Voltar à página, informar `nao.existe@qualityflow.test` e clicar em
   **"Redefinir senha"**. Anotar a mensagem.
4. Conferir a caixa no Mailpit (http://localhost:8025).

## Resultado esperado

A mesma confirmação nos dois casos. O e-mail só é enviado para a conta existente
(RN-012).

## Resultado obtido

| E-mail | Resposta |
|---|---|
| Cadastrado | "O e-mail de redefinição de senha foi enviado." |
| Não cadastrado | "Nome de usuário ou e-mail inválido." |

Mailpit: 1 e-mail, só para o cadastrado (correto).

## Impacto

O mesmo do BUG-003: enumeração de contas de clientes, agora por uma página sem limite de
tentativas e sem senha envolvida.

## Causa provável (hipótese)

O formulário de recuperação retorna o erro padrão quando o usuário não é encontrado, em vez
de exibir a mesma confirmação.

## Observações

- Mesma família do BUG-003 (RN-012), em outra tela. Mantidos separados porque são pontos
  de correção e de reteste diferentes.
- Reteste: TC-023.

## Decisão do PO (2026-12-09)

Risco aceito para a V1: o defeito continua aberto e a correção fica para uma próxima versão.
O teste automatizado continua no grupo `defeito-aberto` (`mvnw test -Pdefeitos-abertos`) e
serve de reteste quando houver correção. Reteste 01: segue reprovado, como esperado
([evidência](../test-evidence/v1-reteste-01.md)).
