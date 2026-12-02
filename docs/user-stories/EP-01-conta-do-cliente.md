# EP-01 — Conta do cliente

| Campo | Valor |
|---|---|
| Versão do portfólio | V1 |
| Módulo de origem | [01-v1-conta-do-cliente](../business-requirements/01-v1-conta-do-cliente.md) |
| Objetivo | Permitir que o cliente crie sua conta, entre, saia e recupere a senha com segurança, sem depender do suporte |
| Jira | [QF-20](https://lane123nibi.atlassian.net/browse/QF-20) |

## Mapa de cobertura

| RN | Regra (resumo) | Coberta por |
|---|---|---|
| RN-001 | Login com nome de usuário ou e-mail | US-002 |
| RN-002 | Campos do login obrigatórios | US-002 |
| RN-003 | Senha mascarada com opção "Mostrar senha" | US-002 |
| RN-004 | Opção "Lembre-me" | US-002 |
| RN-005 | Sessão de 2 dias, ou 14 com "Lembre-me" | US-002 |
| RN-006 | Recuperação envia link por e-mail | US-004 |
| RN-007 | Link de redefinição vale 24 horas | US-004 |
| RN-008 | Logout encerra a sessão | US-003 |
| RN-009 | E-mail único por conta | US-001 |
| RN-010 | Senha forte (nível 3), na tela e na API | US-001, US-004 |
| RN-011 | Cadastro na página "Minha conta" | US-001 |
| RN-012 | Mensagens genéricas no login e na recuperação | US-002, US-004 |
| RN-013 | Cliente escolhe o nome de usuário | US-001 |
| RN-014 | Cliente digita a própria senha | US-001 |
| RN-015 | Aviso de privacidade no cadastro | US-001 |
| RN-016 | Títulos das páginas em português | US-002 |

---

## US-001 — Cadastro de cliente

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Alta |
| Jira | [QF-21](https://lane123nibi.atlassian.net/browse/QF-21) |
| Regras | RN-009, RN-010, RN-011, RN-013, RN-014, RN-015 |
| Pendências | — |

**Como** visitante da loja, **quero** criar minha conta com meu nome de usuário, e-mail e
senha, **para** acompanhar meus pedidos e comprar mais rápido.

### Critérios de aceite

**US-001-CA-01 — Formulário de cadastro disponível** (RN-011, RN-013, RN-014)
```gherkin
Dado que sou um visitante não autenticado
Quando acesso a página "Minha conta"
Então vejo o formulário "Cadastre-se"
E o formulário tem os campos obrigatórios "Nome de usuário", "Endereço de e-mail" e "Senha"
```

**US-001-CA-02 — Cadastro com dados válidos** (RN-011, RN-013, RN-014)
```gherkin
Dado que estou no formulário "Cadastre-se"
Quando informo um nome de usuário e um e-mail ainda não cadastrados
E informo uma senha forte
E confirmo o cadastro
Então a conta é criada com o nome de usuário e o e-mail informados
E consigo entrar na loja com essas credenciais
```

**US-001-CA-03 — Campo obrigatório não preenchido** (RN-011, RN-013, RN-014)
```gherkin
Esquema do Cenário: Cadastro sem <campo>
  Dado que estou no formulário "Cadastre-se"
  Quando preencho todos os campos, exceto "<campo>"
  E confirmo o cadastro
  Então o cadastro não é concluído
  E nenhuma conta é criada

  Exemplos:
    | campo               |
    | Nome de usuário     |
    | Endereço de e-mail  |
    | Senha               |
```

**US-001-CA-04 — E-mail já cadastrado** (RN-009)
```gherkin
Dado que já existe uma conta com o e-mail "cliente.existente@qualityflow.test"
Quando tento me cadastrar com esse mesmo e-mail
Então o cadastro não é concluído
E continua existindo apenas uma conta com esse e-mail
```

**US-001-CA-05 — Senha fraca no cadastro** (RN-010)
```gherkin
Esquema do Cenário: Cadastro com senha fraca "<senha>"
  Dado que estou no formulário "Cadastre-se"
  Quando informo nome de usuário e e-mail válidos
  E informo a senha "<senha>"
  Então o cadastro não é concluído
  E é exibida uma indicação de que a senha é fraca

  Exemplos:
    | senha       |
    | 123456      |
    | senha       |
    | qualityflow |
```

**US-001-CA-06 — Senha fraca recusada pela API** (RN-010)
```gherkin
Dado que tenho uma chave de API de administrador
Quando envio POST /wp-json/wc/v3/customers com um e-mail novo e a senha "123456"
Então a API responde com erro (status 4xx)
E nenhum cliente é criado com esse e-mail
```

**US-001-CA-07 — Aviso de privacidade** (RN-015)
```gherkin
Dado que estou no formulário "Cadastre-se"
Então vejo o aviso de que meus dados pessoais serão usados conforme a política de privacidade
E o aviso tem um link "política de privacidade"
Quando clico no link
Então a página "Política de privacidade" é exibida, publicada
```

### Notas para teste
- **Possível defeito em CA-06:** não se sabe se o servidor valida a força da senha
  (risco da seção 7 do documento de requisitos). Primeiro teste de API da V1.
- **CA-04 x RN-012:** a mensagem de e-mail duplicado no cadastro pode revelar que o
  e-mail existe. A RN-012 vale só para login e recuperação; registrar a observação na
  execução e levar ao PO se for o caso.
- **SQL:** CA-02 e CA-04 conferem `wp_users` (e-mail e nome de usuário) e o papel
  *customer* em `wp_usermeta`.
- **Exploratório:** caracteres especiais e nome de usuário repetido, comportamento após o
  cadastro (login automático, e-mail de boas-vindas no Mailpit).
- Partição de equivalência na senha: fraca (exemplos acima) x forte.

---

## US-002 — Login do cliente

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Alta |
| Jira | [QF-22](https://lane123nibi.atlassian.net/browse/QF-22) |
| Regras | RN-001, RN-002, RN-003, RN-004, RN-005, RN-012, RN-016 |
| Pendências | — |

**Como** cliente da loja, **quero** entrar na minha conta com meu e-mail ou nome de
usuário, **para** acessar meus dados e pedidos com segurança.

### Critérios de aceite

**US-002-CA-01 — Login com credenciais válidas** (RN-001)
```gherkin
Esquema do Cenário: Login com <identificador>
  Dado que tenho uma conta de cliente ativa
  E estou na página "Minha conta"
  Quando informo meu <identificador> e minha senha correta
  E clico em "Acessar"
  Então vejo o painel da minha conta

  Exemplos:
    | identificador   |
    | e-mail          |
    | nome de usuário |
```

**US-002-CA-02 — Campos obrigatórios** (RN-002)
```gherkin
Esquema do Cenário: Login sem <campo>
  Dado que estou na página "Minha conta"
  Quando deixo o campo "<campo>" vazio
  E clico em "Acessar"
  Então o login não é realizado
  E sou avisado de que o campo é obrigatório

  Exemplos:
    | campo                     |
    | Nome de usuário ou e-mail |
    | Senha                     |
```

**US-002-CA-03 — Mostrar senha** (RN-003)
```gherkin
Dado que digitei minha senha no login
Então a senha aparece mascarada
Quando clico em "Mostrar senha"
Então a senha aparece em texto legível
```

**US-002-CA-04 — Mensagem de erro não revela contas** (RN-012)
```gherkin
Dado que existe uma conta com o e-mail "cliente.existente@qualityflow.test"
Quando tento entrar com "cliente.existente@qualityflow.test" e uma senha errada
E depois tento entrar com "nao.existe@qualityflow.test" e qualquer senha
Então a mensagem de erro é a mesma nas duas tentativas
E a mensagem não informa se o e-mail está cadastrado
```

**US-002-CA-05 — Duração da sessão** (RN-004, RN-005)
```gherkin
Esquema do Cenário: Login <com ou sem> "Lembre-me"
  Dado que estou na página "Minha conta"
  Quando entro com credenciais válidas <com ou sem> marcar "Lembre-me"
  Então minha sessão vale por <duração>

  Exemplos:
    | com ou sem | duração |
    | sem        | 2 dias  |
    | com        | 14 dias |
```

**US-002-CA-06 — Páginas em português** (RN-016)
```gherkin
Dado que estou na página inicial da loja
Então o menu exibe "Loja", "Carrinho", "Finalizar compra" e "Minha conta"
Quando clico em "Minha conta"
Então a página exibida tem o título "Minha conta"
```

### Notas para teste
- **Defeito esperado em CA-04:** a exploração já mostrou mensagens diferentes
  (evidências E-01 e E-02). Será o primeiro BUG da V1, contra a RN-012.
- **CA-05:** verificar a expiração no cookie `wordpress_logged_in_*` (Playwright lê os
  cookies do navegador). Técnica: valor limite na duração.
- **Exploratório:** várias tentativas erradas seguidas (sem bloqueio = risco aceito,
  PEND-006), e-mail com letras maiúsculas, espaços antes e depois.

---

## US-003 — Logout do cliente

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Média |
| Jira | [QF-23](https://lane123nibi.atlassian.net/browse/QF-23) |
| Regras | RN-008 |
| Pendências | — |

**Como** cliente da loja, **quero** sair da minha conta, **para** que ninguém acesse meus
dados depois de mim, por exemplo num computador compartilhado.

### Critérios de aceite

**US-003-CA-01 — Sair da conta** (RN-008)
```gherkin
Dado que estou autenticado na minha conta
Quando clico em "Sair" no menu da conta
Então sou desconectado
E a página "Minha conta" volta a exibir o formulário de login
```

**US-003-CA-02 — Área do cliente bloqueada após sair** (RN-008)
```gherkin
Dado que saí da minha conta
Quando acesso diretamente o endereço de "Pedidos" da área do cliente
Então vejo o formulário de login, e não os dados da conta
```

### Notas para teste
- RN-008 foi aprovada com a nota "confirmar na execução": vem da documentação, ainda não
  foi verificada na loja.
- **Exploratório:** botão "Voltar" do navegador após sair; abrir o endereço de logout sem
  clicar em "Sair" (o WooCommerce pede confirmação).

---

## US-004 — Recuperação de senha

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Alta |
| Jira | [QF-24](https://lane123nibi.atlassian.net/browse/QF-24) |
| Regras | RN-006, RN-007, RN-010, RN-012 |
| Pendências | — |

**Como** cliente da loja, **quero** redefinir minha senha quando a esquecer, **para**
voltar a acessar minha conta sem depender do suporte.

### Critérios de aceite

**US-004-CA-01 — Solicitar redefinição** (RN-006)
```gherkin
Esquema do Cenário: Solicitar redefinição pelo <identificador>
  Dado que tenho uma conta de cliente ativa
  E estou na página "Perdeu sua senha?"
  Quando informo meu <identificador>
  E clico em "Redefinir senha"
  Então vejo a confirmação de que o e-mail de redefinição foi enviado
  E recebo um e-mail com um link para criar uma nova senha

  Exemplos:
    | identificador   |
    | e-mail          |
    | nome de usuário |
```

**US-004-CA-02 — Definir nova senha pelo link** (RN-006, RN-010)
```gherkin
Dado que recebi o e-mail de redefinição de senha
Quando abro o link e defino uma nova senha forte
Então a senha é alterada
E consigo entrar com a nova senha
E não consigo mais entrar com a senha antiga
```

**US-004-CA-03 — Nova senha fraca** (RN-010)
```gherkin
Dado que abri o link de redefinição de senha
Quando informo a nova senha "123456"
Então a senha não é alterada
E é exibida uma indicação de que a senha é fraca
```

**US-004-CA-04 — Link expirado** (RN-007)
```gherkin
Dado que solicitei a redefinição de senha há mais de 24 horas
Quando abro o link recebido por e-mail
Então o link é recusado por estar expirado
E a senha não pode ser alterada por ele
```

**US-004-CA-05 — Resposta não revela contas** (RN-012)
```gherkin
Dado que não existe conta com o e-mail "nao.existe@qualityflow.test"
Quando solicito a redefinição de senha para esse e-mail
Então vejo a mesma confirmação exibida para um e-mail cadastrado
E nenhum e-mail de redefinição é enviado
```

### Notas para teste
- **Defeito esperado em CA-05:** a exploração já mostrou "Nome de usuário ou e-mail
  inválido." (evidência E-03), contra a RN-012.
- **E-mail:** os e-mails são lidos no Mailpit pela interface ou pela API
  (`/api/v1/messages`). A automação extrai o link do corpo do e-mail.
- **CA-04 sem esperar 24 horas:** envelhecer a chave de redefinição pelo banco (SQL em
  `wp_users.user_activation_key`, que guarda o horário da solicitação). Técnica: valor
  limite (pouco antes e pouco depois de 24 horas).
- **Exploratório:** reutilizar o mesmo link depois de trocar a senha; solicitar duas vezes
  e usar o primeiro link.
