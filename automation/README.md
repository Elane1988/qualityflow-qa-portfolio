# Automação de testes — QualityFlow

Projeto Maven com os testes automatizados da loja: API/HTTP com **REST Assured** (etapa 13),
validação de dados no **MySQL** por JDBC (etapa 14) e Web com **Playwright for Java**
no Chromium (etapa 15).

## Pré-requisitos

- **JDK 21** (`JAVA_HOME` apontando para ele). O Maven não precisa estar instalado: o
  projeto usa o Maven Wrapper (`mvnw`).
- Ambiente local no ar e massa de testes preparada (ver [environment/README.md](../environment/README.md)).
- **Chromium do Playwright**, instalado uma única vez (cerca de 150 MB, fica em
  `%LOCALAPPDATA%\ms-playwright`, fora do repositório):

  ```powershell
  .\mvnw.cmd test-compile
  .\mvnw.cmd org.codehaus.mojo:exec-maven-plugin:3.5.1:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.classpathScope=test" "-Dexec.args=install chromium"
  ```

  Os testes não baixam navegadores sozinhos (`PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1` no
  `pom.xml`): o download é sempre uma ação explícita.

## Como rodar

```powershell
cd automation
.\mvnw.cmd test
```

| Comando | O que roda |
|---|---|
| `mvnw test` | Todos os testes, **exceto** os ligados a defeitos abertos. Deve ficar verde |
| `mvnw test -Pdefeitos-abertos` | Só os testes com a tag `defeito-aberto`. É o reteste: falha enquanto o defeito existir |
| `mvnw test -Dtestes.incluir=BUG-001` | Regressão de um defeito já corrigido, pela tag do bug |
| `mvnw test -Dtestes.incluir=TC-006` | Um caso de teste específico, pela tag do TC |
| `mvnw test -Dtestes.incluir=sql` | Só os testes que verificam o banco (camada SQL) |
| `mvnw test -Dtestes.incluir=web` | Só os testes Web (navegador) |
| `mvnw test -Dtestes.incluir=smoke` | Smoke: os fluxos P1 mais críticos |
| `mvnw test -Dtestes.incluir=web -Dheadless=false` | Testes Web com a janela do navegador visível |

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
| `sql` | Validação de dados no MySQL depois de uma ação na loja |
| `web` | Testes no navegador (Playwright): classe base `WebTest` e evidências em falha |
| `web.pages` | Page Objects: uma classe por tela da loja |

### Por que testar formulários por HTTP

Na tela, o navegador bloqueia campos vazios e o medidor bloqueia senhas fracas. O
`LojaForm` faz o que o navegador faria (abre a página, guarda os cookies, lê o **nonce**,
o token que o WordPress exige contra envio forjado, e envia o POST), mas sem essa
proteção. Assim o teste verifica se a regra existe **no servidor**, que é onde ela não
pode ser contornada.

### Por que validar no banco

A tela e a API mostram o que o sistema **diz** que fez; o banco mostra o que ele **gravou**.
Só no banco dá para confirmar o papel do usuário (`customer`), que a senha virou um hash
e que uma tentativa recusada não deixou uma conta escondida. Os testes de API do TC-006 e
do TC-008 conferem as duas fontes.

As consultas usam sempre `PreparedStatement` com parâmetros (nada é concatenado no SQL,
o que evita injeção de SQL). As mesmas consultas, para rodar à mão, estão em
[sql/v1-conta-do-cliente.sql](../sql/v1-conta-do-cliente.sql).

### Como os testes Web são organizados

- **Page Objects:** cada tela da loja é uma classe em `web/pages` (ex.: `MinhaContaPage`).
  O teste diz *o que* o cliente faz; o Page Object sabe *onde* fica cada elemento. Se o
  layout mudar, muda uma classe, não todos os testes.
- **Localizadores pelo que o cliente vê:** rótulo, papel e nome acessível (`getByLabel`,
  `getByRole`), sem XPath. São mais estáveis e, de quebra, conferem a acessibilidade.
- **Isolamento:** um navegador por classe e um contexto novo (cookies limpos) por teste.
- **Sem esperas fixas:** só a espera automática do Playwright e esperas por condição, nada
  de `Thread.sleep`. Exemplo: o medidor de força da senha depende da biblioteca zxcvbn,
  carregada depois da página; o Page Object espera ela estar pronta antes de digitar.
- **Evidência em falha:** captura da tela e *trace* do Playwright em `target/evidencias`.
  O trace mostra passo a passo o que aconteceu (abrir em https://trace.playwright.dev).

### Por que mexer no banco no TC-022

O link de redefinição vale 24 horas. Para testar o **valor limite** sem esperar um dia, o
teste "envelhece" a solicitação: altera só o horário gravado em
`wp_users.user_activation_key` (formato `horário:hash`) para 5 minutos antes e 5 minutos
depois do limite, e abre o link recebido no Mailpit.

## Integração contínua (GitHub Actions)

O workflow [`.github/workflows/testes.yml`](../.github/workflows/testes.yml) roda a cada
push ou pull request na `main` (e manualmente, em **Actions → Testes → Run workflow**):

| Passo | O que faz |
|---|---|
| Credenciais descartáveis | Gera senhas e chave da API aleatórias para esta execução (mascaradas no log). Não há secrets para guardar: a loja do CI nasce e morre na execução |
| Loja | `docker compose up`, `setup.sh` e `test-data.sh`, como no ambiente local |
| Java e navegador | JDK 21 (Temurin, com cache do Maven) e Chromium do Playwright |
| Regressão | `mvnw test`. **Decide a cor da execução** |
| Reteste informativo | `mvnw test -Pdefeitos-abertos`: defeitos com risco aceito. Falha de propósito e não muda a cor |
| Resumo e evidências | Tabela de resultados na página da execução; relatórios do JUnit e capturas/*traces* do Playwright no artefato `resultados-dos-testes` |

O selo no README principal mostra o resultado da última execução na `main`.

## Rastreabilidade

Cada teste tem o ID do caso de teste na tag JUnit e no `@DisplayName`, além do bug
quando houver:

| Teste | TC | CA | Regra | Situação |
|---|---|---|---|---|
| `ContaNoBancoSqlTest.cadastroGravaContaComPapelCliente` | TC-003 | US-001-CA-02 | RN-011, RN-013 | ✅ Passa |
| `ContaNoBancoSqlTest.emailExistenteNaoDuplicaConta` | TC-005 | US-001-CA-04 | RN-009 | ✅ Passa |
| `ClientesApiTest.recusaEmailJaCadastrado` (API + SQL) | TC-006 | US-001-CA-04 | RN-009 | ✅ Passa |
| `ClientesApiTest.recusaSenhaFraca` (API + SQL) | TC-008 | US-001-CA-06 | RN-010 | ✅ Passa (regressão do [BUG-001](../docs/bug-reports/BUG-001-servidor-aceita-senha-fraca.md), corrigido) |
| `ClientesApiTest.politicaDeSenhaNoServidor` (API + SQL) | TC-024 | US-001-CA-06 | RN-010 | ✅ Passa (6 linhas: limite e combinações) |
| `CadastroFormTest.recusaEmailVazio` | TC-004 (linha 2) | US-001-CA-03 | RN-011 | ✅ Passa |
| `CadastroFormTest.recusaSenhaFracaNoServidor` | TC-007 (servidor) | US-001-CA-05 | RN-010 | ✅ Passa (regressão do BUG-001) |
| `CadastroFormTest.recusaUsuarioOuSenhaVazios` | TC-004 (linhas 1 e 3) | US-001-CA-03 | RN-013, RN-014 | ❌ Falha: [BUG-002](../docs/bug-reports/BUG-002-cadastro-aceita-campos-vazios.md) (risco aceito) |
| `LoginFormTest.recusaCampoObrigatorioVazio` | TC-011 | US-002-CA-02 | RN-002 | ✅ Passa |
| `LoginFormTest.duracaoDaSessao` | TC-014 | US-002-CA-05 | RN-004, RN-005 | ✅ Passa |
| `ContaNoBancoSqlTest.redefinicaoGravaNovoHash` | TC-020 | US-004-CA-02 | RN-006 | ✅ Passa |
| `RedefinicaoFormTest.recusaNovaSenhaFraca` | TC-021 | US-004-CA-03 | RN-010 | ✅ Passa (regressão do BUG-001) |
| `RedefinicaoFormTest.linkValeVinteEQuatroHoras` | TC-022 | US-004-CA-04 | RN-007 | ✅ Passa |
| `CadastroWebTest.cadastroComDadosValidos` (Web) | TC-002 | US-001-CA-02 | RN-011, RN-013 | ✅ Passa |
| `CadastroWebTest.senhaFracaBloqueiaCadastro` (Web) | TC-007 | US-001-CA-05 | RN-010 | ✅ Passa (a tela bloqueia; o servidor também, desde a correção do BUG-001) |
| `LoginLogoutWebTest.loginComCredenciaisValidas` (Web) | TC-010 | US-002-CA-01 | RN-001 | ✅ Passa |
| `LoginLogoutWebTest.erroDeLoginNaoRevelaContas` (Web) | TC-013 | US-002-CA-04 | RN-012 | ❌ Falha: [BUG-003](../docs/bug-reports/BUG-003-login-revela-email-cadastrado.md) (risco aceito) |
| `LoginLogoutWebTest.sairDaConta` (Web) | TC-016 | US-003-CA-01 | RN-008 | ✅ Passa |
| `LoginLogoutWebTest.areaDoClienteBloqueadaAposSair` (Web) | TC-017 | US-003-CA-02 | RN-008 | ✅ Passa |
| `RecuperacaoDeSenhaWebTest.solicitarRedefinicao` (Web) | TC-018 | US-004-CA-01 | RN-006 | ✅ Passa |
| `RecuperacaoDeSenhaWebTest.definirNovaSenhaPeloLink` (Web) | TC-019 | US-004-CA-02 | RN-006, RN-010 | ✅ Passa |
| `RecuperacaoDeSenhaWebTest.solicitacaoNaoRevelaContas` (Web) | TC-023 | US-004-CA-05 | RN-012 | ❌ Falha: [BUG-004](../docs/bug-reports/BUG-004-recuperacao-revela-email-inexistente.md) (risco aceito) |

Contas criadas durante os testes, inclusive as criadas indevidamente por um defeito, são
excluídas ao final de cada teste.
