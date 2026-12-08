# Automação de testes — QualityFlow

Projeto Maven com os testes automatizados da loja: API/HTTP com **REST Assured** (etapa 13)
e, depois, Web com **Playwright for Java** (etapa 15).

## Pré-requisitos

- **JDK 21** (`JAVA_HOME` apontando para ele). O Maven não precisa estar instalado: o
  projeto usa o Maven Wrapper (`mvnw`).
- Ambiente local no ar e massa de testes preparada (ver [environment/README.md](../environment/README.md)).

## Como rodar

```powershell
cd automation
.\mvnw.cmd test
```

| Comando | O que roda |
|---|---|
| `mvnw test` | Todos os testes, **exceto** os ligados a defeitos abertos. Deve ficar verde |
| `mvnw test -Pdefeitos-abertos` | Só os testes com a tag `defeito-aberto`. É o reteste: falha enquanto o defeito existir |
| `mvnw test -Dtestes.incluir=TC-006` | Um caso de teste específico, pela tag do TC |

## Configuração

Lida de variáveis de ambiente (no CI) ou do arquivo `environment/.env` (local, fora do Git):
`WP_URL`, `WC_API_CONSUMER_KEY`, `WC_API_CONSUMER_SECRET`, `TEST_CUSTOMER_PASSWORD`,
`MAILPIT_PORT` (ou `MAILPIT_URL`) e `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
(`DB_HOST` é opcional; padrão `localhost`).

A API REST do WooCommerce em HTTP exige **OAuth 1.0a** (HMAC-SHA1). A assinatura é feita
pelo filtro `support/OAuth1Filter`, sem bibliotecas extras.

## Estrutura

| Pacote | Conteúdo |
|---|---|
| `config` | Leitura da configuração |
| `support` | Cliente da API (`WooApi`), assinatura OAuth, formulários da loja (`LojaForm`), e-mails (`Mailpit`), banco (`BancoDeDados`), massa de testes |
| `api` | Testes da API REST `/wp-json/wc/v3` |
| `http` | Formulários da loja enviados direto ao servidor, sem navegador (PEND-011) |

### Por que testar formulários por HTTP

Na tela, o navegador bloqueia campos vazios e o medidor bloqueia senhas fracas. O
`LojaForm` faz o que o navegador faria (abre a página, guarda os cookies, lê o **nonce**,
o token que o WordPress exige contra envio forjado, e envia o POST), mas sem essa
proteção. Assim o teste verifica se a regra existe **no servidor**, que é onde ela não
pode ser contornada.

### Por que mexer no banco no TC-022

O link de redefinição vale 24 horas. Para testar o **valor limite** sem esperar um dia, o
teste "envelhece" a solicitação: altera só o horário gravado em
`wp_users.user_activation_key` (formato `horário:hash`) para 5 minutos antes e 5 minutos
depois do limite, e abre o link recebido no Mailpit.

## Rastreabilidade

Cada teste tem o ID do caso de teste na tag JUnit e no `@DisplayName`, além do bug
quando houver:

| Teste | TC | CA | Regra | Situação |
|---|---|---|---|---|
| `ClientesApiTest.recusaEmailJaCadastrado` | TC-006 | US-001-CA-04 | RN-009 | ✅ Passa |
| `ClientesApiTest.recusaSenhaFraca` | TC-008 | US-001-CA-06 | RN-010 | ❌ Falha: [BUG-001](../docs/bug-reports/BUG-001-servidor-aceita-senha-fraca.md) |
| `CadastroFormTest.recusaEmailVazio` | TC-004 (linha 2) | US-001-CA-03 | RN-011 | ✅ Passa |
| `CadastroFormTest.recusaUsuarioOuSenhaVazios` | TC-004 (linhas 1 e 3) | US-001-CA-03 | RN-013, RN-014 | ❌ Falha: [BUG-002](../docs/bug-reports/BUG-002-cadastro-aceita-campos-vazios.md) |
| `LoginFormTest.recusaCampoObrigatorioVazio` | TC-011 | US-002-CA-02 | RN-002 | ✅ Passa |
| `LoginFormTest.duracaoDaSessao` | TC-014 | US-002-CA-05 | RN-004, RN-005 | ✅ Passa |
| `RedefinicaoFormTest.recusaNovaSenhaFraca` | TC-021 | US-004-CA-03 | RN-010 | ❌ Falha: [BUG-001](../docs/bug-reports/BUG-001-servidor-aceita-senha-fraca.md) |
| `RedefinicaoFormTest.linkValeVinteEQuatroHoras` | TC-022 | US-004-CA-04 | RN-007 | ✅ Passa |

Contas criadas durante os testes, inclusive as criadas indevidamente por um defeito, são
excluídas ao final de cada teste.
