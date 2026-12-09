# Casos de teste — EP-01 Conta do cliente

| Campo | Valor |
|---|---|
| Versão do portfólio | V1 |
| Histórias | [EP-01-conta-do-cliente](../user-stories/EP-01-conta-do-cliente.md) |
| Plano de testes | [01-plano-de-testes-v1-conta-do-cliente](../test-plan/01-plano-de-testes-v1-conta-do-cliente.md) |
| Ambiente | Loja http://localhost:8080 · Mailpit http://localhost:8025 · MySQL `localhost:3307` |
| Versão do documento | 1.1 (TC-024 incluído após a correção do BUG-001) |
| Data | 2026-12-02 · revisão 2026-12-09 |
| Status | Aprovado |

**Convenções**
- `{novo}`: texto único gerado na execução (ex.: data e hora `20261202153000`), para que
  cada execução use um usuário e um e-mail que ainda não existem.
- **Senha forte da massa:** `Qf#Teste-2026!forte` (passa no medidor de força nível 3).
- Dados de teste usam apenas o domínio `qualityflow.test` e existem só no ambiente local.
- Tabelas do banco têm o prefixo padrão `wp_`.

---

## US-001 — Cadastro de cliente

### Cenários

| CT | Cenário | CA | Prioridade | Técnica |
|---|---|---|---|---|
| CT-001 | Visitante encontra o formulário de cadastro com os campos obrigatórios | US-001-CA-01 | P2 | Verificação de interface |
| CT-002 | Visitante cria conta com dados válidos | US-001-CA-02 | P1 | Partição de equivalência (classe válida) |
| CT-003 | Cadastro com campo obrigatório vazio é recusado | US-001-CA-03 | P2 | Tabela de decisão |
| CT-004 | Cadastro com e-mail já existente é recusado | US-001-CA-04 | P2 | Partição de equivalência (e-mail novo x existente) |
| CT-005 | Cadastro com senha fraca é recusado na tela | US-001-CA-05 | P1 | Partição de equivalência (senha fraca x forte) |
| CT-006 | Criação de cliente com senha fraca é recusada pela API | US-001-CA-06 | P1 | Partição de equivalência |
| CT-007 | Cadastro exibe o aviso de privacidade com link válido | US-001-CA-07 | P2 | Verificação de interface |

---

### TC-001 — Formulário de cadastro exibido ao visitante

| Campo | Valor |
|---|---|
| Cenário | CT-001 |
| Critério de aceite | US-001-CA-01 |
| Regras | RN-011, RN-013, RN-014 |
| Prioridade | P2 |
| Camada | Manual |
| Tipo | Positivo |

**Pré-condições:** navegador sem sessão na loja (janela anônima).

**Passos:**
1. Acessar http://localhost:8080/my-account/.

**Resultado esperado:**
- A página exibe a seção **"Cadastre-se"** ao lado do login.
- O formulário tem os campos **"Nome de usuário"**, **"Endereço de e-mail"** e **"Senha"**,
  todos marcados como obrigatórios (*).
- Há o botão **"Cadastre-se"**.

---

### TC-002 — Cadastro com dados válidos pela loja

| Campo | Valor |
|---|---|
| Cenário | CT-002 |
| Critério de aceite | US-001-CA-02 |
| Regras | RN-011, RN-013, RN-014 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright) |
| Tipo | Positivo |

**Pré-condições:** navegador sem sessão na loja.

**Dados:**
| Campo | Valor |
|---|---|
| Nome de usuário | `cliente.{novo}` |
| E-mail | `cliente.{novo}@qualityflow.test` |
| Senha | senha forte da massa |

**Passos:**
1. Acessar http://localhost:8080/my-account/.
2. Na seção "Cadastre-se", preencher nome de usuário, e-mail e senha.
3. Clicar em **"Cadastre-se"**.
4. Sair da conta, caso a loja tenha entrado automaticamente.
5. Entrar com o **nome de usuário** e a senha cadastrados.

**Resultado esperado:**
- Passo 3: o cadastro é concluído, sem mensagem de erro.
- Passo 5: o login é realizado e o painel da conta é exibido.

**Observações:**
- Registrar na evidência o que acontece logo após o cadastro (entrada automática na conta,
  e-mail de boas-vindas no Mailpit). Não é regra aprovada; é informação para o PO.
- Fluxo P1 de ponta a ponta: entra no smoke da automação Web.

---

### TC-003 — Conta gravada no banco após o cadastro

| Campo | Valor |
|---|---|
| Cenário | CT-002 |
| Critério de aceite | US-001-CA-02 |
| Regras | RN-011, RN-013 |
| Prioridade | P1 |
| Camada | SQL |
| Tipo | Positivo |

**Pré-condições:** TC-002 executado; anotar o `{novo}` usado.

**Passos:**
1. Consultar o usuário e o papel:
   ```sql
   SELECT u.ID, u.user_login, u.user_email, m.meta_value AS papel
   FROM wp_users u
   JOIN wp_usermeta m ON m.user_id = u.ID AND m.meta_key = 'wp_capabilities'
   WHERE u.user_email = 'cliente.{novo}@qualityflow.test';
   ```

**Resultado esperado:**
- Exatamente **1 linha**.
- `user_login` = `cliente.{novo}` (o nome escolhido pelo cliente, não gerado a partir do
  e-mail).
- `papel` contém `customer` (papel *Cliente*, conforme a seção 2 dos requisitos).

---

### TC-004 — Cadastro com campo obrigatório vazio

| Campo | Valor |
|---|---|
| Cenário | CT-003 |
| Critério de aceite | US-001-CA-03 |
| Regras | RN-011, RN-013, RN-014 |
| Prioridade | P2 |
| Camada | Manual e API/HTTP (REST Assured) |
| Tipo | Negativo |

**Pré-condições:** navegador sem sessão na loja.

**Dados (tabela de decisão: um campo vazio por vez):**
| # | Nome de usuário | E-mail | Senha |
|---|---|---|---|
| 1 | *(vazio)* | `vazio1.{novo}@qualityflow.test` | senha forte |
| 2 | `vazio2.{novo}` | *(vazio)* | senha forte |
| 3 | `vazio3.{novo}` | `vazio3.{novo}@qualityflow.test` | *(vazio)* |

**Passos (para cada linha):**
1. Acessar http://localhost:8080/my-account/.
2. Preencher o formulário "Cadastre-se" conforme a linha, deixando um campo vazio.
3. Clicar em **"Cadastre-se"**.

**Resultado esperado:**
- O cadastro não é concluído e o visitante continua sem sessão.
- O campo vazio é apontado como obrigatório.
- Nenhuma conta é criada com os dados da linha (conferir no painel ou via SQL).

**Observações:**
- Na tela, o próprio navegador pode bloquear o envio (validação HTML). O teste HTTP envia
  o formulário direto ao servidor e confirma que **o servidor** também recusa (PEND-011).

---

### TC-005 — Cadastro com e-mail já existente pela loja

| Campo | Valor |
|---|---|
| Cenário | CT-004 |
| Critério de aceite | US-001-CA-04 |
| Regras | RN-009 |
| Prioridade | P2 |
| Camada | Manual e SQL |
| Tipo | Negativo |

**Pré-condições:** existe o cliente `cliente.existente@qualityflow.test` (massa fixa).

**Dados:**
| Campo | Valor |
|---|---|
| Nome de usuário | `outro.{novo}` |
| E-mail | `cliente.existente@qualityflow.test` |
| Senha | senha forte da massa |

**Passos:**
1. Acessar http://localhost:8080/my-account/.
2. Preencher o formulário "Cadastre-se" com os dados acima.
3. Clicar em **"Cadastre-se"**.
4. Consultar no banco:
   ```sql
   SELECT COUNT(*) FROM wp_users WHERE user_email = 'cliente.existente@qualityflow.test';
   ```

**Resultado esperado:**
- O cadastro não é concluído e é exibida uma mensagem de erro.
- A consulta retorna **1** (nenhuma segunda conta com o mesmo e-mail).
- Não existe usuário `outro.{novo}`.

**Observações:**
- Registrar o texto da mensagem: se ela confirmar que o e-mail já está cadastrado, anotar
  na evidência (ver nota da US-001 sobre a RN-012).

---

### TC-006 — Criação de cliente com e-mail já existente pela API

| Campo | Valor |
|---|---|
| Cenário | CT-004 |
| Critério de aceite | US-001-CA-04 |
| Regras | RN-009 |
| Prioridade | P2 |
| Camada | API (REST Assured) e SQL |
| Tipo | Negativo |

**Pré-condições:** cliente `cliente.existente@qualityflow.test` existe; chave de API de
administrador configurada no `.env`.

**Passos:**
1. Enviar:
   ```http
   POST /wp-json/wc/v3/customers
   Content-Type: application/json

   { "email": "cliente.existente@qualityflow.test",
     "username": "outro.{novo}",
     "password": "Qf#Teste-2026!forte" }
   ```
2. Executar a mesma consulta de contagem do TC-005.

**Resultado esperado:**
- Resposta com status de erro **4xx** e corpo com código e mensagem de erro.
- Contagem = **1**.

---

### TC-007 — Cadastro com senha fraca pela loja

| Campo | Valor |
|---|---|
| Cenário | CT-005 |
| Critério de aceite | US-001-CA-05 |
| Regras | RN-010 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright) |
| Tipo | Negativo |

**Pré-condições:** navegador sem sessão na loja.

**Dados (classe inválida da partição; a classe válida é coberta pelo TC-002):**
| # | Senha | Por que é fraca |
|---|---|---|
| 1 | `123456` | Sequência numérica comum |
| 2 | `senha` | Palavra de dicionário, curta |
| 3 | `qualityflow` | Nome da loja, só letras minúsculas |

**Passos (para cada linha):**
1. Acessar http://localhost:8080/my-account/.
2. Preencher nome de usuário `fraca{n}.{novo}` e e-mail `fraca{n}.{novo}@qualityflow.test`.
3. Digitar a senha da linha.
4. Tentar clicar em **"Cadastre-se"**.

**Resultado esperado:**
- É exibida uma indicação de que a senha é fraca.
- O cadastro não é concluído (o botão fica bloqueado ou o envio é recusado).
- Nenhuma conta é criada com o e-mail da linha.

---

### TC-008 — Criação de cliente com senha fraca pela API

| Campo | Valor |
|---|---|
| Cenário | CT-006 |
| Critério de aceite | US-001-CA-06 |
| Regras | RN-010 |
| Prioridade | P1 |
| Camada | API (REST Assured) e SQL |
| Tipo | Negativo |

**Pré-condições:** chave de API de administrador configurada no `.env`.

**Passos:**
1. Enviar:
   ```http
   POST /wp-json/wc/v3/customers
   Content-Type: application/json

   { "email": "api.fraca.{novo}@qualityflow.test",
     "username": "api.fraca.{novo}",
     "password": "123456" }
   ```
2. Consultar:
   ```sql
   SELECT COUNT(*) FROM wp_users WHERE user_email = 'api.fraca.{novo}@qualityflow.test';
   ```

**Resultado esperado:**
- Resposta com status de erro **4xx**.
- Contagem = **0**.

**Observações:**
- **Possível defeito:** não se sabe se o servidor valida a força da senha (requisitos,
  seção 7). Se a API responder 201 e a contagem for 1, abrir defeito contra a RN-010.
  Confirmado como **BUG-001** na execução 01; corrigido e retestado em 2026-12-09
  (agora a API responde 400 com o código `qualityflow_senha_fraca`).
- Primeira execução exploratória no Postman; depois, automatizado com REST Assured.
- Limpeza: se o cliente for criado, remover com `DELETE /wp-json/wc/v3/customers/{id}?force=true`.

---

### TC-009 — Aviso de privacidade no cadastro

| Campo | Valor |
|---|---|
| Cenário | CT-007 |
| Critério de aceite | US-001-CA-07 |
| Regras | RN-015 |
| Prioridade | P2 |
| Camada | Manual |
| Tipo | Positivo |

**Pré-condições:** navegador sem sessão na loja.

**Passos:**
1. Acessar http://localhost:8080/my-account/.
2. Ler o texto abaixo do formulário "Cadastre-se".
3. Clicar no link **"política de privacidade"**.

**Resultado esperado:**
- Passo 2: o aviso informa que os dados pessoais serão usados conforme a política de
  privacidade, em português.
- Passo 3: abre a página **"Política de privacidade"**, publicada (sem "Página não
  encontrada" e sem exigir login).

---

### TC-024 — Política de senha no servidor: limite e combinações

| Campo | Valor |
|---|---|
| Cenário | CT-006 |
| Critério de aceite | US-001-CA-06 |
| Regras | RN-010 (regra do servidor aprovada em 2026-12-09) |
| Prioridade | P1 |
| Camada | API (REST Assured) e SQL |
| Tipo | Positivo e negativo (valor limite + tabela de decisão) |

**Origem:** criado na correção do BUG-001, para fixar a regra do servidor: no mínimo
**12 caracteres**, com maiúscula, minúscula, número e símbolo.

**Técnicas:** **valor limite** no tamanho (11 x 12 caracteres) e **tabela de decisão** nas
classes de caractere: cada linha negativa tira **uma única** condição da senha aceita, para
que a causa da recusa seja inequívoca.

**Dados:**
| # | Senha | O que muda | Esperado |
|---|---|---|---|
| 1 | `Ab1#efghijkl` | 12 caracteres, todas as classes (limite aceito) | HTTP 201 |
| 2 | `Ab1#efghijk` | 11 caracteres (limite recusado) | HTTP 400 |
| 3 | `ab1#efghijkl` | Sem maiúscula | HTTP 400 |
| 4 | `AB1#EFGHIJKL` | Sem minúscula | HTTP 400 |
| 5 | `Abc#efghijkl` | Sem número | HTTP 400 |
| 6 | `Ab1defghijkl` | Sem símbolo | HTTP 400 |

**Passos (para cada linha):** `POST /wp-json/wc/v3/customers` com e-mail
`politica.{novo}@qualityflow.test` e a senha da linha; nas linhas recusadas, contar as
contas com o e-mail no banco.

**Resultado esperado:**
- Linha 1: cliente criado (remover ao final).
- Linhas 2 a 6: HTTP **400**, código `qualityflow_senha_fraca`, mensagem citando os
  12 caracteres; contagem no banco = **0**.

---

### Resumo da US-001

| Camada | TCs |
|---|---|
| Manual | TC-001, TC-002, TC-004, TC-005, TC-007, TC-009 |
| API/HTTP | TC-004, TC-006, TC-008, TC-024 |
| Web (Playwright) | TC-002, TC-007 |
| SQL | TC-003, TC-005, TC-006, TC-008, TC-024 |

Todos os 7 CAs da US-001 cobertos, nas camadas previstas na matriz do plano de testes.

---

## US-002 — Login do cliente

### Cenários

| CT | Cenário | CA | Prioridade | Técnica |
|---|---|---|---|---|
| CT-008 | Cliente entra com e-mail ou nome de usuário e senha corretos | US-002-CA-01 | P1 | Partição de equivalência (identificador) |
| CT-009 | Login com campo obrigatório vazio é recusado | US-002-CA-02 | P2 | Tabela de decisão |
| CT-010 | Senha mascarada pode ser exibida | US-002-CA-03 | P3 | Verificação de interface |
| CT-011 | Erro de login não revela se o e-mail está cadastrado | US-002-CA-04 | P1 | Partição de equivalência (e-mail existente x inexistente) |
| CT-012 | Sessão dura 2 dias, ou 14 com "Lembre-me" | US-002-CA-05 | P2 | Valor limite |
| CT-013 | Menu e página da conta em português | US-002-CA-06 | P3 | Verificação de interface |

---

### TC-010 — Login com credenciais válidas

| Campo | Valor |
|---|---|
| Cenário | CT-008 |
| Critério de aceite | US-002-CA-01 |
| Regras | RN-001 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright) |
| Tipo | Positivo |

**Pré-condições:** cliente `cliente.existente` / `cliente.existente@qualityflow.test` com a
senha forte da massa; navegador sem sessão.

**Dados:**
| # | Identificador |
|---|---|
| 1 | `cliente.existente@qualityflow.test` (e-mail) |
| 2 | `cliente.existente` (nome de usuário) |

**Passos (para cada linha):**
1. Acessar http://localhost:8080/my-account/.
2. Em "Entrar", informar o identificador da linha e a senha forte da massa.
3. Clicar em **"Acessar"**.

**Resultado esperado:**
- O painel da conta é exibido, com a saudação ao cliente e o link **"Sair"**.
- O formulário de login não aparece mais.

**Observações:** smoke da automação Web. Sair da conta entre as linhas.

---

### TC-011 — Login com campo obrigatório vazio

| Campo | Valor |
|---|---|
| Cenário | CT-009 |
| Critério de aceite | US-002-CA-02 |
| Regras | RN-002 |
| Prioridade | P2 |
| Camada | Manual e API/HTTP (REST Assured) |
| Tipo | Negativo |

**Pré-condições:** navegador sem sessão.

**Dados:**
| # | Nome de usuário ou e-mail | Senha |
|---|---|---|
| 1 | *(vazio)* | senha forte da massa |
| 2 | `cliente.existente@qualityflow.test` | *(vazio)* |

**Passos (para cada linha):**
1. Acessar http://localhost:8080/my-account/.
2. Preencher conforme a linha e clicar em **"Acessar"**.

**Resultado esperado:**
- O login não é realizado; o formulário continua na tela.
- O visitante é avisado de que o campo é obrigatório.

**Observações:** o teste HTTP envia o formulário direto ao servidor, sem a validação do
navegador, e confirma que não é criada sessão (nenhum cookie `wordpress_logged_in_*`).

---

### TC-012 — Mostrar senha no login

| Campo | Valor |
|---|---|
| Cenário | CT-010 |
| Critério de aceite | US-002-CA-03 |
| Regras | RN-003 |
| Prioridade | P3 |
| Camada | Manual |
| Tipo | Positivo |

**Pré-condições:** navegador sem sessão.

**Passos:**
1. Acessar http://localhost:8080/my-account/.
2. Digitar `Qf#Teste-2026!forte` no campo "Senha".
3. Clicar em **"Mostrar senha"**.
4. Clicar novamente no mesmo botão.

**Resultado esperado:**
- Passo 2: a senha aparece mascarada (pontos).
- Passo 3: a senha aparece legível.
- Passo 4: a senha volta a ficar mascarada.

---

### TC-013 — Mensagem de erro de login não revela contas

| Campo | Valor |
|---|---|
| Cenário | CT-011 |
| Critério de aceite | US-002-CA-04 |
| Regras | RN-012 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright) |
| Tipo | Negativo (segurança) |

**Pré-condições:** existe `cliente.existente@qualityflow.test`; não existe
`nao.existe@qualityflow.test`; navegador sem sessão.

**Dados:**
| # | E-mail | Senha |
|---|---|---|
| 1 | `cliente.existente@qualityflow.test` | `SenhaErrada#123` |
| 2 | `nao.existe@qualityflow.test` | `SenhaErrada#123` |

**Passos:**
1. Tentar entrar com a linha 1 e anotar a mensagem exibida.
2. Tentar entrar com a linha 2 e anotar a mensagem exibida.
3. Comparar as duas mensagens.

**Resultado esperado:**
- As duas mensagens são **idênticas**.
- Nenhuma delas indica se o e-mail está cadastrado nem repete o e-mail informado.

**Observações:**
- **Defeito esperado:** a exploração mostrou mensagens diferentes (evidências E-01 e E-02
  dos requisitos). Abrir defeito contra a RN-012.
- Exploratório: repetir com nome de usuário existente e inexistente.

---

### TC-014 — Duração da sessão com e sem "Lembre-me"

| Campo | Valor |
|---|---|
| Cenário | CT-012 |
| Critério de aceite | US-002-CA-05 |
| Regras | RN-004, RN-005 |
| Prioridade | P2 |
| Camada | Manual e API/HTTP (REST Assured) |
| Tipo | Positivo |

**Pré-condições:** cliente `cliente.existente` ativo; navegador sem sessão.

**Dados (valor limite da duração):**
| # | "Lembre-me" | Duração esperada | Em segundos |
|---|---|---|---|
| 1 | Desmarcado | 2 dias | 172800 |
| 2 | Marcado | 14 dias | 1209600 |

**Passos (para cada linha):**
1. Anotar o horário atual (`agora`, em Unix timestamp).
2. Entrar com o cliente, marcando ou não "Lembre-me".
3. Ler o cookie `wordpress_logged_in_*` (navegador: DevTools → Application → Cookies;
   HTTP: cabeçalho `Set-Cookie` da resposta do login).
4. O valor do cookie tem o formato `usuário|expiração|token|assinatura`. Calcular
   `expiração − agora`.

**Resultado esperado:**
- A diferença é igual à duração esperada, com tolerância de 60 segundos.
- Linha 1: o cookie é de sessão do navegador (sem data de expiração própria).
- Linha 2: o cookie tem data de expiração própria, posterior à expiração da sessão.

**Observações:** o teste lê a expiração sem esperar dias.

---

### TC-015 — Menu e página da conta em português

| Campo | Valor |
|---|---|
| Cenário | CT-013 |
| Critério de aceite | US-002-CA-06 |
| Regras | RN-016 |
| Prioridade | P3 |
| Camada | Manual |
| Tipo | Positivo |

**Passos:**
1. Acessar http://localhost:8080/.
2. Ler os itens do menu principal.
3. Clicar em **"Minha conta"**.

**Resultado esperado:**
- O menu exibe **"Loja"**, **"Carrinho"**, **"Finalizar compra"** e **"Minha conta"**.
- A página aberta tem o título **"Minha conta"** (no conteúdo e na aba do navegador).

---

## US-003 — Logout do cliente

### Cenários

| CT | Cenário | CA | Prioridade | Técnica |
|---|---|---|---|---|
| CT-014 | Cliente sai da conta | US-003-CA-01 | P1 | Transição de estado (autenticado → visitante) |
| CT-015 | Área do cliente exige login depois de sair | US-003-CA-02 | P1 | Transição de estado |

---

### TC-016 — Sair da conta

| Campo | Valor |
|---|---|
| Cenário | CT-014 |
| Critério de aceite | US-003-CA-01 |
| Regras | RN-008 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright) |
| Tipo | Positivo |

**Pré-condições:** cliente `cliente.existente` autenticado.

**Passos:**
1. Em "Minha conta", clicar em **"Sair"** no menu da conta.
2. Recarregar a página "Minha conta".

**Resultado esperado:**
- O cliente é desconectado.
- A página exibe o formulário de login.
- O cookie `wordpress_logged_in_*` deixa de existir no navegador.

---

### TC-017 — Área do cliente bloqueada após sair

| Campo | Valor |
|---|---|
| Cenário | CT-015 |
| Critério de aceite | US-003-CA-02 |
| Regras | RN-008 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright) |
| Tipo | Negativo (segurança) |

**Pré-condições:** TC-016 executado (cliente acabou de sair), mesma aba do navegador.

**Dados:**
| # | Endereço da área do cliente |
|---|---|
| 1 | http://localhost:8080/my-account/orders/ |
| 2 | http://localhost:8080/my-account/edit-account/ |

**Passos (para cada linha):**
1. Acessar o endereço diretamente pela barra do navegador.

**Resultado esperado:**
- É exibido o formulário de login.
- Nenhum dado do cliente (nome, e-mail, pedidos) aparece na página.

**Observações:** exploratório: usar o botão "Voltar" do navegador após sair e registrar o
que aparece (página em cache x dados reais).

---

## US-004 — Recuperação de senha

> Antes de cada TC desta história, limpar a caixa do Mailpit
> (`DELETE http://localhost:8025/api/v1/messages`) para não confundir e-mails de execuções
> anteriores.

### Cenários

| CT | Cenário | CA | Prioridade | Técnica |
|---|---|---|---|---|
| CT-016 | Cliente solicita a redefinição e recebe o link | US-004-CA-01 | P1 | Partição de equivalência (identificador) |
| CT-017 | Cliente define nova senha forte pelo link | US-004-CA-02 | P1 | Transição de estado (senha antiga → nova) |
| CT-018 | Nova senha fraca é recusada | US-004-CA-03 | P2 | Partição de equivalência |
| CT-019 | Link com mais de 24 horas é recusado | US-004-CA-04 | P2 | Valor limite |
| CT-020 | Solicitação não revela se o e-mail está cadastrado | US-004-CA-05 | P1 | Partição de equivalência (existente x inexistente) |

---

### TC-018 — Solicitar redefinição de senha

| Campo | Valor |
|---|---|
| Cenário | CT-016 |
| Critério de aceite | US-004-CA-01 |
| Regras | RN-006 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright + API do Mailpit) |
| Tipo | Positivo |

**Pré-condições:** cliente `cliente.existente` ativo; Mailpit vazio.

**Dados:**
| # | Identificador |
|---|---|
| 1 | `cliente.existente@qualityflow.test` |
| 2 | `cliente.existente` |

**Passos (para cada linha):**
1. Acessar http://localhost:8080/my-account/lost-password/.
2. Informar o identificador e clicar em **"Redefinir senha"**.
3. Abrir o Mailpit (http://localhost:8025).

**Resultado esperado:**
- Passo 2: mensagem de confirmação de que o e-mail de redefinição foi enviado.
- Passo 3: há **1 e-mail** para `cliente.existente@qualityflow.test`, com um link para criar
  nova senha (endereço com `key=` e `id=`).

**Observações:** registrar o assunto do e-mail na evidência. A automação obtém o link pela
API do Mailpit (`/api/v1/messages`).

---

### TC-019 — Definir nova senha pelo link

| Campo | Valor |
|---|---|
| Cenário | CT-017 |
| Critério de aceite | US-004-CA-02 |
| Regras | RN-006, RN-010 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright) |
| Tipo | Positivo |

**Pré-condições:** cliente dedicado `reset.{novo}@qualityflow.test` criado com a senha
forte da massa (para não alterar a senha do cliente fixo); redefinição solicitada para ele
(como no TC-018).

**Dados:** nova senha `Qf#Nova-2026!forte`.

**Passos:**
1. Abrir o link recebido no Mailpit.
2. Informar a nova senha nos dois campos e confirmar.
3. Entrar com a **nova** senha.
4. Sair e tentar entrar com a senha **antiga**.

**Resultado esperado:**
- Passo 2: confirmação de que a senha foi alterada.
- Passo 3: login realizado.
- Passo 4: login recusado.

---

### TC-020 — Senha alterada no banco

| Campo | Valor |
|---|---|
| Cenário | CT-017 |
| Critério de aceite | US-004-CA-02 |
| Regras | RN-006 |
| Prioridade | P1 |
| Camada | SQL |
| Tipo | Positivo |

**Pré-condições:** mesmo cliente do TC-019.

**Passos:**
1. Antes do TC-019, guardar o hash da senha:
   ```sql
   SELECT user_pass FROM wp_users WHERE user_email = 'reset.{novo}@qualityflow.test';
   ```
2. Depois do TC-019, repetir a consulta.

**Resultado esperado:**
- O valor de `user_pass` mudou.
- O valor é um hash, nunca a senha em texto (não contém `Qf#Nova-2026!forte`).

---

### TC-021 — Nova senha fraca na redefinição

| Campo | Valor |
|---|---|
| Cenário | CT-018 |
| Critério de aceite | US-004-CA-03 |
| Regras | RN-010 |
| Prioridade | P2 |
| Camada | Manual e API/HTTP (REST Assured) |
| Tipo | Negativo |

**Pré-condições:** link de redefinição válido para um cliente dedicado
(`fraca.reset.{novo}@qualityflow.test`).

**Passos:**
1. Abrir o link e informar a nova senha `123456` nos dois campos.
2. Tentar confirmar.
3. Tentar entrar com `123456`.

**Resultado esperado:**
- Indicação de senha fraca; a alteração não é concluída.
- Passo 3: login recusado.

**Observações:**
- **Possível defeito:** na tela, o medidor bloqueia a senha fraca. O teste HTTP envia o
  formulário direto ao servidor; se a senha for aceita, abrir defeito contra a RN-010
  (a regra vale também para requisições diretas).
- Confirmado como **BUG-001**; corrigido e retestado em 2026-12-09.

---

### TC-022 — Link de redefinição expirado

| Campo | Valor |
|---|---|
| Cenário | CT-019 |
| Critério de aceite | US-004-CA-04 |
| Regras | RN-007 |
| Prioridade | P2 |
| Camada | Manual, API/HTTP e SQL |
| Tipo | Negativo |

**Pré-condições:** cliente dedicado `expira.{novo}@qualityflow.test`; redefinição
solicitada e link guardado, sem usar.

**Técnica:** valor limite em torno de 24 horas (86400 s). A chave fica em
`wp_users.user_activation_key` no formato `horário:hash`; o teste "envelhece" o horário.

**Dados:**
| # | Idade da solicitação | Segundos subtraídos | Resultado esperado |
|---|---|---|---|
| 1 | 23 h 55 min | 86100 | Link aceito |
| 2 | 24 h 05 min | 86700 | Link recusado |

**Passos (para cada linha, com uma solicitação nova a cada linha):**
1. Envelhecer a solicitação:
   ```sql
   UPDATE wp_users
   SET user_activation_key = CONCAT(
         UNIX_TIMESTAMP() - <segundos subtraídos>,
         SUBSTRING(user_activation_key, LOCATE(':', user_activation_key)))
   WHERE user_email = 'expira.{novo}@qualityflow.test';
   ```
2. Abrir o link de redefinição.

**Resultado esperado:**
- Linha 1: o formulário de nova senha é exibido.
- Linha 2: o link é recusado como inválido ou expirado e o formulário de nova senha não é
  exibido.

---

### TC-023 — Solicitação de redefinição não revela contas

| Campo | Valor |
|---|---|
| Cenário | CT-020 |
| Critério de aceite | US-004-CA-05 |
| Regras | RN-012 |
| Prioridade | P1 |
| Camada | Manual e Web (Playwright + API do Mailpit) |
| Tipo | Negativo (segurança) |

**Pré-condições:** existe `cliente.existente@qualityflow.test`; não existe
`nao.existe@qualityflow.test`; Mailpit vazio.

**Dados:**
| # | E-mail |
|---|---|
| 1 | `cliente.existente@qualityflow.test` |
| 2 | `nao.existe@qualityflow.test` |

**Passos:**
1. Solicitar a redefinição com a linha 1 e anotar a mensagem.
2. Solicitar a redefinição com a linha 2 e anotar a mensagem.
3. Conferir os e-mails no Mailpit.

**Resultado esperado:**
- As duas mensagens são **idênticas** (a mesma confirmação).
- O Mailpit tem **1 e-mail**, só para a linha 1. Nenhum e-mail para `nao.existe@`.

**Observações:**
- **Defeito esperado:** a exploração mostrou "Nome de usuário ou e-mail inválido." para o
  e-mail inexistente (evidência E-03). Abrir defeito contra a RN-012.

---

## Resumo geral

| História | CTs | TCs | Manual | API/HTTP | Web | SQL |
|---|---|---|---|---|---|---|
| US-001 Cadastro | 7 | 10 | 6 | 4 | 2 | 5 |
| US-002 Login | 6 | 6 | 6 | 2 | 2 | 0 |
| US-003 Logout | 2 | 2 | 2 | 0 | 2 | 0 |
| US-004 Recuperação | 5 | 6 | 5 | 2 | 3 | 2 |
| **Total** | **20** | **24** | **19** | **8** | **9** | **7** |

Um TC pode cobrir mais de uma camada. Todos os 20 CAs estão cobertos nas camadas da
matriz do plano de testes.

**Defeitos esperados ou possíveis**

| TC | Situação | Regra |
|---|---|---|
| TC-013 | Defeito esperado: mensagens de login diferentes (E-01, E-02) | RN-012 |
| TC-023 | Defeito esperado: recuperação revela e-mail inexistente (E-03) | RN-012 |
| TC-008 | Possível defeito: a API pode aceitar senha fraca (confirmado: BUG-001, corrigido) | RN-010 |
| TC-021 | Possível defeito: o servidor pode aceitar senha fraca na redefinição (confirmado: BUG-001, corrigido) | RN-010 |
