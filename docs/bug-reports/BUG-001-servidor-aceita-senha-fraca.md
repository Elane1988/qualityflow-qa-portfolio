# BUG-001 — Servidor aceita senha fraca no cadastro, na redefinição e na API

| Campo | Valor |
|---|---|
| Status | **Fechado** (corrigido em 2026-12-09, reteste aprovado) |
| Severidade | **Alta** |
| Prioridade | **Alta** (PO, 2026-12-02) |
| Regra violada | RN-010: senha com força mínima 3, na tela **e** em requisições diretas |
| Critérios de aceite | US-001-CA-06, US-004-CA-03 |
| Casos de teste | TC-008, TC-021 · exploratório EX-01 · reteste: TC-007 (servidor) e TC-024 |
| Evidência | [Execução 01: E-108, E-121, EX-01](../test-evidence/v1-execucao-01.md) · [Reteste 01](../test-evidence/v1-reteste-01.md) |
| Ambiente | Local (Docker): WordPress 7.1.5 · WooCommerce 11.3.1 · Storefront 4.6.2 · Chromium |
| Encontrado em | 2026-12-02, execução 01 da V1 |
| Jira | [QF-25](https://lane123nibi.atlassian.net/browse/QF-25) |

## Descrição

A força mínima da senha (nível 3, "forte") só é verificada pelo medidor no navegador, que
desabilita o botão de envio. Quando a requisição chega ao servidor sem passar por esse
bloqueio, a senha `123456` é aceita em três pontos de entrada:

| Ponto de entrada | Resultado |
|---|---|
| API REST `POST /wp-json/wc/v3/customers` | Cliente criado (HTTP 201) |
| Formulário "Cadastre-se" em `/my-account/` | Conta criada e sessão iniciada |
| Formulário de nova senha (link de redefinição) | "Sua senha foi redefinida com êxito." |

## Passos para reproduzir

**A. Pelo navegador (cadastro)**
1. Abrir http://localhost:8080/my-account/ sem estar logado.
2. Em "Cadastre-se", preencher usuário `bug001.teste`, e-mail
   `bug001.teste@qualityflow.test` e senha `123456`.
3. Observar o medidor "Muito fraca" e o botão "Cadastre-se" desabilitado (comportamento
   correto da tela).
4. Abrir o DevTools (F12) → Console e executar:
   ```js
   document.querySelector('form.woocommerce-form-register button[type=submit]').disabled = false
   ```
5. Clicar em **"Cadastre-se"**.

**B. Pela API (Postman)**
1. `POST http://localhost:8080/wp-json/wc/v3/customers`, autorização **OAuth 1.0**
   (HMAC-SHA1) com a chave e o segredo do `.env`.
2. Corpo:
   ```json
   { "email": "bug001.api@qualityflow.test", "username": "bug001.api", "password": "123456" }
   ```

**C. Pelo navegador (redefinição)**
1. Solicitar a redefinição para um cliente de teste e abrir o link recebido no Mailpit
   (http://localhost:8025).
2. Informar `123456` nos dois campos; o botão "Salvar" fica desabilitado.
3. No Console, executar:
   ```js
   document.querySelector('form.lost_reset_password button[type=submit]').disabled = false
   ```
4. Clicar em **"Salvar"**.

## Resultado esperado

O servidor recusa a senha fraca nos três pontos de entrada, com mensagem de erro, e
nenhuma conta é criada ou alterada (RN-010).

## Resultado obtido

- A: conta criada e cliente logado.
- B: `HTTP 201`, cliente criado com papel *customer*.
- C: "Sua senha foi redefinida com êxito."; login com `123456` funciona.

## Impacto

Contas de clientes podem ter senhas triviais, criadas por integrações, scripts ou
qualquer pessoa que contorne o navegador. Isso aumenta o risco de invasão de conta,
agravado pela falta de bloqueio por tentativas (PEND-006, risco aceito).

## Causa provável (hipótese)

A política de força é aplicada apenas pelo script do medidor
(`wc-password-strength-meter`). O processamento do cadastro, da redefinição e da API não
repete a verificação no servidor.

## Observações

- Defeito da plataforma, não de configuração. A correção exige uma customização (validar a
  força no servidor) ou um plugin; a decisão é do PO, conforme o plano de testes
  (seção 13).
- Reteste: TC-008 e TC-021 (camadas API e HTTP), além do exploratório EX-01.

## Correção (2026-12-09)

| Campo | Valor |
|---|---|
| Decisão do PO | Corrigir. Regra no servidor (opção A): no mínimo **12 caracteres**, com letra maiúscula, letra minúscula, número e símbolo. É a mesma orientação que a loja já exibe abaixo do medidor |
| Onde | Plugin da QualityFlow [`environment/mu-plugins/qualityflow-politica-de-senha.php`](../../environment/mu-plugins/qualityflow-politica-de-senha.php), carregado pelo `docker-compose.yml` |
| Ponto A (cadastro) | Filtro `woocommerce_process_registration_errors`: adiciona o erro e o cadastro não é concluído |
| Ponto B (API) | Filtro `rest_pre_dispatch` nas rotas `/wc/v1`, `/wc/v2` e `/wc/v3` `customers` (criar e atualizar): HTTP 400, código `qualityflow_senha_fraca`, antes de qualquer gravação |
| Ponto C (redefinição) | Ação `validate_password_reset`: a redefinição não é concluída |
| Mensagem | "A senha deve ter pelo menos 12 caracteres, com letras maiúsculas e minúsculas, números e símbolos." |
| Fora da correção | Senha **vazia** no cadastro (BUG-002, risco aceito) e edição de senha em "Detalhes da conta" (fora do escopo da V1) |

## Reteste (2026-12-09)

| Ponto de entrada | Teste | Resultado |
|---|---|---|
| A. Formulário "Cadastre-se" | `CadastroFormTest.recusaSenhaFracaNoServidor` (TC-007, servidor) | ✅ Recusado, sem conta criada |
| B. API `/customers` | `ClientesApiTest.recusaSenhaFraca` (TC-008) + Postman | ✅ HTTP 400, sem conta no banco |
| C. Nova senha pelo link | `RedefinicaoFormTest.recusaNovaSenhaFraca` (TC-021) | ✅ Recusado; login com `123456` falha |
| Regra no limite | `ClientesApiTest.politicaDeSenhaNoServidor` (TC-024, 6 linhas) | ✅ 12 caracteres aceita; 11 caracteres e cada classe ausente recusam |

Regressão completa da V1 depois da correção: **32 testes aprovados** (API, HTTP, SQL e Web).
Os testes deste defeito saíram do grupo `defeito-aberto` e agora têm a tag `BUG-001`
(`mvnw test -Dtestes.incluir=BUG-001`), ficando na regressão permanente.
