# BUG-002 — Cadastro aceita nome de usuário ou senha vazios e gera os valores sozinho

| Campo | Valor |
|---|---|
| Status | Aberto · **risco aceito pelo PO** (2026-12-09), correção adiada |
| Severidade | **Média** |
| Prioridade | **Baixa** (PO, 2026-12-02) |
| Regra violada | RN-013 (o cliente escolhe o nome de usuário) e RN-014 (o cliente digita a senha) |
| Critério de aceite | US-001-CA-03 |
| Caso de teste | TC-004 (camada HTTP) |
| Evidência | [Execução 01: E-104](../test-evidence/v1-execucao-01.md) |
| Ambiente | Local (Docker): WordPress 7.1.5 · WooCommerce 11.3.1 · Storefront 4.6.2 · Chromium |
| Encontrado em | 2026-12-02, execução 01 da V1 |
| Jira | [QF-26](https://lane123nibi.atlassian.net/browse/QF-26) |

## Descrição

Na tela, os campos "Nome de usuário" e "Senha" do cadastro são obrigatórios e o navegador
bloqueia o envio vazio. Quando o formulário chega ao servidor com um desses campos vazio,
o cadastro é concluído mesmo assim:

| Campo vazio | Resultado |
|---|---|
| Nome de usuário | Conta criada com o nome gerado a partir do e-mail; cliente logado |
| Senha | Conta criada com senha temporária gerada pelo sistema; cliente logado com o aviso "Sua conta está usando uma senha temporária…" |
| E-mail | Recusado corretamente: "Erro: Informe um endereço de e-mail válido." |

Esse é o comportamento das opções "Gerar nome de usuário automaticamente" e "Enviar link
para definir senha", que o PO **desativou** (PEND-002 e PEND-003).

## Passos para reproduzir

1. Abrir http://localhost:8080/my-account/ sem estar logado.
2. Abrir o DevTools (F12) → Console e remover a validação do navegador:
   ```js
   document.querySelectorAll('form.woocommerce-form-register [required]').forEach(c => c.removeAttribute('required'))
   ```
3. Em "Cadastre-se", deixar **"Nome de usuário" vazio**, preencher o e-mail
   `bug002.teste@qualityflow.test` e uma senha forte (`Qf#Teste-2026!forte`).
4. Clicar em **"Cadastre-se"**.
5. Repetir com o nome de usuário preenchido e a **senha vazia**.

## Resultado esperado

O servidor recusa o cadastro e informa que o campo é obrigatório. Nenhuma conta é criada
(US-001-CA-03).

## Resultado obtido

- Passo 4: conta criada com o usuário `bug002.teste`, gerado a partir do e-mail; o cliente
  entra logado.
- Passo 5: conta criada com senha temporária; o cliente entra logado e recebe o aviso de
  senha temporária.

## Impacto

A regra de negócio escolhida pelo PO pode ser contornada: contas são criadas com
identificador ou senha que o cliente não escolheu. A senha temporária depende do e-mail
para ser trocada.

## Causa provável (hipótese)

A função de criação de clientes do WooCommerce gera usuário e senha quando eles chegam
vazios, sem verificar se as opções de geração automática estão ativas.

## Observações

- Só acontece fora da validação do navegador (requisição direta ou DevTools). Por isso a
  severidade proposta é Média, e não Alta.
- Reteste: TC-004 (camada HTTP).

## Decisão do PO (2026-12-09)

Risco aceito para a V1: o defeito continua aberto e a correção fica para uma próxima versão.
O teste automatizado continua no grupo `defeito-aberto` (`mvnw test -Pdefeitos-abertos`) e
serve de reteste quando houver correção. Reteste 01: segue reprovado, como esperado
([evidência](../test-evidence/v1-reteste-01.md)).
