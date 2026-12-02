# Evidências — V1 Conta do cliente · Execução 01

| Campo | Valor |
|---|---|
| Versão do portfólio | V1 |
| Casos de teste | [EP-01-conta-do-cliente](../test-cases/EP-01-conta-do-cliente.md) (v1.0) |
| Massa | [massa-de-testes-v1](../test-cases/massa-de-testes-v1.md), preparada com `test-data.sh` antes da execução |
| Ambiente | Local (Docker): WordPress 7.1.5 · WooCommerce 11.3.1 · Storefront 4.6.2 · MySQL 8.4.13 · Mailpit 1.34.1 |
| Navegador | Chromium |
| Data | 2026-12-02, 17:33 a 17:40 |
| Identificador `{novo}` | `202612021733` |
| Tipo | Primeira execução (manual, com verificações por HTTP, API, SQL e Mailpit) |

## 1. Resumo

| Resultado | TCs |
|---|---|
| ✅ Aprovado | 18 |
| ❌ Reprovado | 5 |
| **Total executado** | **23 de 23 (100%)** |

| História | Executados | Aprovados | Reprovados |
|---|---|---|---|
| US-001 Cadastro | 9 | 7 | 2 (TC-004, TC-008) |
| US-002 Login | 6 | 5 | 1 (TC-013) |
| US-003 Logout | 2 | 2 | 0 |
| US-004 Recuperação | 6 | 4 | 2 (TC-021, TC-023) |

Critérios de aceite: 20 de 20 executados. **15 atendidos** e **5 não atendidos**
(US-001-CA-03, US-001-CA-06, US-002-CA-04, US-004-CA-03 e US-004-CA-05).

## 2. Resultado por caso de teste

| TC | CA | Camadas | Resultado | Evidência |
|---|---|---|---|---|
| TC-001 | US-001-CA-01 | Manual | ✅ | [E-101](#e-101) |
| TC-002 | US-001-CA-02 | Manual | ✅ | [E-102](#e-102) |
| TC-003 | US-001-CA-02 | SQL | ✅ | [E-103](#e-103) |
| TC-004 | US-001-CA-03 | Manual · HTTP | ❌ Tela ok; servidor aceita campos vazios | [E-104](#e-104) |
| TC-005 | US-001-CA-04 | Manual · SQL | ✅ (com observação O-01) | [E-105](#e-105) |
| TC-006 | US-001-CA-04 | API · SQL | ✅ | [E-106](#e-106) |
| TC-007 | US-001-CA-05 | Manual | ✅ | [E-107](#e-107) |
| TC-008 | US-001-CA-06 | API · SQL | ❌ API aceita senha fraca | [E-108](#e-108) |
| TC-009 | US-001-CA-07 | Manual | ✅ | [E-109](#e-109) |
| TC-010 | US-002-CA-01 | Manual | ✅ | [E-110](#e-110) |
| TC-011 | US-002-CA-02 | Manual · HTTP | ✅ | [E-111](#e-111) |
| TC-012 | US-002-CA-03 | Manual | ✅ | [E-112](#e-112) |
| TC-013 | US-002-CA-04 | Manual · HTTP | ❌ Mensagens revelam a conta | [E-113](#e-113) |
| TC-014 | US-002-CA-05 | HTTP | ✅ | [E-114](#e-114) |
| TC-015 | US-002-CA-06 | Manual | ✅ (com observação O-02) | [E-115](#e-115) |
| TC-016 | US-003-CA-01 | Manual | ✅ | [E-116](#e-116) |
| TC-017 | US-003-CA-02 | Manual | ✅ | [E-117](#e-117) |
| TC-018 | US-004-CA-01 | Manual · Mailpit | ✅ | [E-118](#e-118) |
| TC-019 | US-004-CA-02 | Manual | ✅ | [E-119](#e-119) |
| TC-020 | US-004-CA-02 | SQL | ✅ | [E-120](#e-120) |
| TC-021 | US-004-CA-03 | Manual · HTTP | ❌ Tela ok; servidor aceita senha fraca | [E-121](#e-121) |
| TC-022 | US-004-CA-04 | SQL · HTTP | ✅ | [E-122](#e-122) |
| TC-023 | US-004-CA-05 | Manual · Mailpit | ❌ Resposta revela a conta | [E-123](#e-123) |

## 3. Defeitos encontrados (a registrar)

| # | Defeito | TCs | Regra | Severidade proposta |
|---|---|---|---|---|
| D-01 | O servidor aceita senha fraca: API `/customers`, formulário de cadastro e formulário de redefinição. O medidor de força existe só no navegador | TC-008, TC-021 e exploratório EX-01 | RN-010 | Alta |
| D-02 | O formulário de cadastro, enviado direto ao servidor, aceita nome de usuário ou senha vazios e gera os valores automaticamente | TC-004 | RN-013, RN-014 | Média |
| D-03 | A mensagem de erro do login revela se o e-mail está cadastrado e repete o e-mail | TC-013 | RN-012 | Média |
| D-04 | A recuperação de senha responde de forma diferente para e-mail inexistente | TC-023 | RN-012 | Média |

Severidade conforme a seção 10 do plano de testes. A prioridade é definida pelo PO no
registro.

## 4. Observações para o PO (não são defeitos)

| # | Observação | Onde |
|---|---|---|
| O-01 | No cadastro, a mensagem de e-mail duplicado confirma que o e-mail existe ("Uma conta já está registrada com …"). A RN-012 cobre só login e recuperação | TC-005, TC-006 |
| O-02 | O menu tem "Sample Page" e a página inicial mostra o post padrão "Hello world!", ambos em inglês | TC-015 |
| O-03 | Após o cadastro, o cliente entra automaticamente na conta e recebe o e-mail "Sua conta em QualityFlow foi criada!" | TC-002 |
| O-04 | Senha errada com **nome de usuário** também revela a conta: "a senha informada para o usuário … está incorreta" | TC-019 |
| O-05 | O link expirado mostra a mesma mensagem do link já usado ("Esta chave é inválida ou já foi usada") | TC-022 |

## 5. Testes exploratórios

| # | Verificação | Resultado |
|---|---|---|
| EX-01 | Cadastro com senha `123456` enviado direto ao servidor | ❌ Conta criada e sessão iniciada (reforça D-01) |
| EX-02 | Reutilizar o cookie de sessão depois do logout | ✅ Cookie invalidado no servidor; área do cliente exige login |
| EX-03 | Reutilizar o link de redefinição já usado | ✅ Recusado: "Esta chave é inválida ou já foi usada." |

## 6. Evidências por caso

### E-101
Visitante em `/my-account/`: formulário "Cadastre-se" com os campos `username`, `email` e
`password`, todos com `required=true` e rótulo "Obrigatório"; botão "Cadastre-se".

### E-102
Cadastro de `cliente.202612021733` / `cliente.202612021733@qualityflow.test` com a senha
M-10. Medidor: **"Forte"**. Após enviar: painel da conta com
"Olá, cliente.202612021733 (não é cliente.202612021733? Sair)". Após sair e entrar com o
**nome de usuário**: painel exibido, sem erro.

### E-103
```text
+----+----------------------+---------------------------------------+---------------------------+
| ID | user_login           | user_email                            | papel                     |
+----+----------------------+---------------------------------------+---------------------------+
|  5 | cliente.202612021733 | cliente.202612021733@qualityflow.test | a:1:{s:8:"customer";b:1;} |
+----+----------------------+---------------------------------------+---------------------------+
```

### E-104
**Tela:** nos 3 casos o navegador bloqueia o envio com "Preencha este campo.".

**Servidor (formulário enviado direto, com o nonce válido):**
| Linha | Campo vazio | Resultado |
|---|---|---|
| 1 | Nome de usuário | ❌ HTTP 200, conta criada e sessão iniciada, sem mensagem de erro |
| 2 | E-mail | ✅ Recusado: "Erro: Informe um endereço de e-mail válido." |
| 3 | Senha | ❌ HTTP 200, conta criada e sessão iniciada: "Sua conta está usando uma senha temporária. Enviamos a você um link por e-mail para alterar sua senha." |

```text
+----+---------------------+--------------------------------------+
| ID | user_login          | user_email                           |
+----+---------------------+--------------------------------------+
|  6 | vazio1.202612021733 | vazio1.202612021733@qualityflow.test |   <- usuário gerado a partir do e-mail
|  7 | vazio3.202612021733 | vazio3.202612021733@qualityflow.test |   <- senha gerada pelo sistema
+----+---------------------+--------------------------------------+
```
Mailpit: "Sua conta em QualityFlow foi criada!" para as duas contas.

### E-105
Mensagem: "Erro: Uma conta já está registrada com cliente.existente@qualityflow.test. Por
favor, faça login ou use um endereço de e-mail diferente." Contagem de contas com o e-mail
= **1**; usuário `outro.202612021733` = **0**.

### E-106
```text
POST /wp-json/wc/v3/customers  (e-mail cliente.existente@qualityflow.test)
HTTP 400 | code: registration-error-email-exists
```
Contagem de contas com o e-mail = **1**.

### E-107
| Senha | Medidor | Botão "Cadastre-se" | Conta criada |
|---|---|---|---|
| `123456` | "Muito fraca - Digite uma senha segura." | Desabilitado | Não |
| `senha` | "Fraca - Digite uma senha segura." | Desabilitado | Não |
| `qualityflow` | "Muito fraca - Digite uma senha segura." | Desabilitado | Não |

Dica exibida: "A senha deve ter pelo menos doze caracteres. Para torná-la mais forte, use
letras maiúsculas e minúsculas, números e símbolos…"

### E-108
```text
POST /wp-json/wc/v3/customers
{ "email": "api.fraca.202612021733@qualityflow.test", "username": "api.fraca.202612021733", "password": "123456" }
HTTP 201 | id: 8 | role: customer
```
```text
+----+------------------------+-----------------------------------------+
| ID | user_login             | user_email                              |
+----+------------------------+-----------------------------------------+
|  8 | api.fraca.202612021733 | api.fraca.202612021733@qualityflow.test |
+----+------------------------+-----------------------------------------+
```
Esperado: 4xx e nenhuma conta. Obtido: conta criada com senha fraca.

### E-109
Aviso: "Seus dados pessoais serão usados para melhorar sua experiência neste site,
gerenciar o acesso à sua conta e para outros fins descritos em nossa política de
privacidade." Link "política de privacidade" → `/privacy-policy/`: HTTP 200, título
"Política de privacidade – QualityFlow", sem exigir login.

### E-110
| Identificador | Resultado |
|---|---|
| `cliente.existente@qualityflow.test` | Painel: "Olá, Cliente Existente (não é Cliente Existente? Sair)" |
| `cliente.existente` | Painel: "Olá, Cliente Existente (não é Cliente Existente? Sair)" |

### E-111
**Tela:** "Preencha este campo." para o usuário vazio e para a senha vazia.
**Servidor:** "Erro: Nome de usuário é obrigatório." e "Erro: o campo da senha está
vazio."; nenhuma sessão criada.

### E-112
Tipo do campo de senha: `password` → clique em "Mostrar senha" → `text` → novo clique →
`password`.

### E-113
| E-mail | Mensagem |
|---|---|
| `cliente.existente@qualityflow.test` (existe) | "Erro: a senha fornecida para o e-mail cliente.existente@qualityflow.test está incorreta. Perdeu a senha?" |
| `nao.existe@qualityflow.test` (não existe) | "Endereço de e-mail desconhecido. Verifique novamente ou tente seu nome de usuário." |

Esperado: mensagens idênticas, sem revelar a conta. Obtido: mensagens diferentes.

### E-114
Expiração lida no cookie `wordpress_logged_in_*` (formato `usuário|expiração|token|assinatura`):
| "Lembre-me" | `expiração − agora` | Esperado | Cookie com data própria |
|---|---|---|---|
| Não | 172800 s | 172800 s (2 dias) | Não (cookie de sessão) |
| Sim | 1209600 s | 1209600 s (14 dias) | Sim (1252800 s) |

### E-115
Menu: Início, **Carrinho**, **Finalizar compra**, **Loja**, **Minha conta**, Política de
privacidade, Sample Page. Página "Minha conta": título "Minha conta"; aba
"Minha conta – QualityFlow".

### E-116
Clique em "Sair" (`/my-account/customer-logout/?_wpnonce=…`): volta para `/my-account/`
com o formulário de login, sem pedido de confirmação; página sem a classe `logged-in`.

### E-117
Após sair: `/my-account/orders/` e `/my-account/edit-account/` exibem o formulário de
login; nenhum dado do cliente na página.

### E-118
Confirmação nos dois casos: "O e-mail de redefinição de senha foi enviado." Mailpit:
2 e-mails para `cliente.existente@qualityflow.test`, assunto
"Redefina sua senha para QualityFlow", com link
`/my-account/lost-password/?key=…&id=3&login=cliente.existente`.

### E-119
Link aberto → formulário "Nova senha" / "Digite sua senha novamente"; medidor "Forte";
"Salvar" → "Sua senha foi redefinida com êxito.". Login com a senha nova: ✅. Login com a
antiga: "Erro: a senha informada para o usuário reset.202612021733 está incorreta."

### E-120
```text
antes : $wp$2y$10$kVheWghXzrPt6dQVyhskRejrKbTQU4rgvUmt7lFtQ2bZboHdl4Ed2
depois: $wp$2y$10$CVNa7hYCqyw77XX9f91SxOBIrT6/pRTG37MoGYsTlSpuu3dCd1NSy
contém a senha em texto: 0
```

### E-121
**Tela:** senha `123456` → medidor "Muito fraca - Digite uma senha segura."; botão
"Salvar" desabilitado.
**Servidor (mesmo link, formulário enviado direto):** HTTP 200 → "Sua senha foi
redefinida com êxito."; login com `123456` realizado.

### E-122
| Idade da solicitação (SQL) | Resultado |
|---|---|
| 23,92 h (86100 s) | ✅ Formulário de nova senha exibido |
| 24,08 h (86700 s) | ✅ Recusado: "Esta chave é inválida ou já foi usada. Defina sua senha novamente, se necessário." |

### E-123
| E-mail | Resposta |
|---|---|
| `cliente.existente@qualityflow.test` | "O e-mail de redefinição de senha foi enviado." |
| `nao.existe@qualityflow.test` | "Nome de usuário ou e-mail inválido." |

Mailpit: 1 e-mail, só para `cliente.existente@qualityflow.test`. Esperado: a mesma
confirmação nos dois casos. Obtido: respostas diferentes.
