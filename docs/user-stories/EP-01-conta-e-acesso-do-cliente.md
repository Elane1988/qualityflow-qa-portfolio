# EP-01 — Conta e acesso do cliente

| Campo | Valor |
|---|---|
| Módulo de origem | [01-cadastro-e-autenticacao](../business-requirements/01-cadastro-e-autenticacao.md) (versão 0.3, refinada) |
| Objetivo | Permitir que o visitante crie a própria conta e acesse a plataforma com segurança, vendo apenas os próprios dados e pedidos |
| Jira | [QF-13](https://lane123nibi.atlassian.net/browse/QF-13) |

## Mapa de cobertura

| RN | Regra (resumo) | Coberta por |
|---|---|---|
| RN-001 | Campos obrigatórios; data de nascimento opcional | US-001 |
| RN-002 | Formato de e-mail | US-001 |
| RN-003 | E-mail único | US-001 |
| RN-004 | E-mail sem diferença de maiúsculas/espaços | US-001, US-002 |
| RN-005 | Confirmação de senha | US-001 |
| RN-006 | Senha de 8 a 64, com letra e número | US-001, US-006 |
| RN-007 | Aceite dos termos (LGPD) | US-001 |
| RN-008 | Senha nunca exibida nem em texto puro | US-001, US-002 |
| RN-009 | Login com e-mail e senha | US-002 |
| RN-010 | Mensagem genérica de falha | US-002 |
| RN-011 | Bloqueio após 5 tentativas por 15 minutos | US-003 |
| RN-012 | Sucesso zera o contador | US-003 |
| RN-013 | Finalização e meus pedidos exigem sessão | US-005 |
| RN-014 | Cliente só acessa os próprios dados | US-005 |
| RN-015 | Logout invalida a sessão | US-004 |
| RN-016 | Expiração após 30 minutos de inatividade | US-004 |
| RN-017 | CPF válido e único, com ou sem máscara | US-001 |
| RN-018 | Conta criada já ativa | US-001 |
| RN-019 | Cliente logado após o cadastro | US-001 |
| RN-020 | Link de recuperação: 1 hora, uso único | US-006 |
| RN-021 | Mensagem genérica na recuperação | US-006 |
| RN-022 | Administrador usa a mesma tela de login | US-002 |
| RN-023 | Visitante usa o carrinho; união no login | US-005 (acesso ao carrinho); a união será detalhada no épico de Carrinho |
| RN-024 | Volta à página de origem após o login | US-002, US-005 |

---

## US-001 — Cadastro de cliente

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Alta |
| Jira | [QF-14](https://lane123nibi.atlassian.net/browse/QF-14) |
| Regras | RN-001 a RN-008, RN-017, RN-018, RN-019 |
| Pendências | PEND-014 (não bloqueia os demais CAs) |

**Como** visitante, **quero** criar minha conta no QualityFlow, **para** poder comprar e acompanhar meus pedidos.

### Critérios de aceite

**US-001-CA-01 — Cadastro com dados válidos** (RN-001, RN-007, RN-018, RN-019)
```gherkin
Dado que estou na tela de cadastro
E preencho nome completo, CPF, telefone celular, e-mail, senha e confirmação com dados válidos
E aceito os termos de uso e a política de privacidade
Quando confirmo o cadastro
Então a conta é criada já ativa
E vejo uma mensagem de sucesso
E já estou logado na plataforma
```

**US-001-CA-02 — Campo obrigatório vazio** (RN-001)
```gherkin
Esquema do Cenário: Cadastro sem um campo obrigatório
  Dado que estou na tela de cadastro
  E preencho todos os campos obrigatórios, exceto "<campo>"
  Quando confirmo o cadastro
  Então a conta não é criada
  E o campo "<campo>" é indicado como obrigatório

  Exemplos:
    | campo               |
    | Nome completo       |
    | CPF                 |
    | Telefone celular    |
    | E-mail              |
    | Senha               |
    | Confirmação de senha |
```

**US-001-CA-03 — Data de nascimento é opcional** (RN-001)
```gherkin
Dado que estou na tela de cadastro
E preencho todos os campos obrigatórios com dados válidos
E deixo a data de nascimento vazia
Quando confirmo o cadastro
Então a conta é criada
```

**US-001-CA-04 — E-mail com formato inválido** (RN-002)
```gherkin
Dado que estou na tela de cadastro
Quando informo o e-mail "ana.silva@" e confirmo o cadastro
Então a conta não é criada
E vejo que o formato do e-mail é inválido
```

**US-001-CA-05 — E-mail já cadastrado** (RN-003, RN-004)
```gherkin
Dado que já existe uma conta com o e-mail "ana@qualityflow.com"
Quando tento me cadastrar com o e-mail " Ana@QualityFlow.com "
Então a conta não é criada
E vejo que o e-mail já está em uso
```

**US-001-CA-06 — CPF inválido** (RN-017)
```gherkin
Dado que estou na tela de cadastro
Quando informo o CPF "123.456.789-00", com dígitos verificadores incorretos
Então a conta não é criada
E vejo que o CPF é inválido
```

**US-001-CA-07 — CPF já cadastrado, com ou sem máscara** (RN-017)
```gherkin
Dado que já existe uma conta com o CPF "123.456.789-09"
Quando tento me cadastrar com o CPF "12345678909"
Então a conta não é criada
E vejo que o CPF já está em uso
```

**US-001-CA-08 — Senha e confirmação diferentes** (RN-005)
```gherkin
Dado que estou na tela de cadastro
Quando informo senhas diferentes nos campos senha e confirmação
Então a conta não é criada
E vejo que as senhas não conferem
```

**US-001-CA-09 — Política de senha** (RN-006)
```gherkin
Esquema do Cenário: Validação da senha no cadastro
  Dado que estou na tela de cadastro
  Quando informo a senha "<senha>" e a mesma confirmação
  Então a senha é "<resultado>"

  Exemplos:
    | senha                  | caso                    | resultado |
    | abc1234                | 7 caracteres            | recusada  |
    | abcd1234               | 8 caracteres (limite)   | aceita    |
    | <64 caracteres, letra e número> | 64 caracteres (limite) | aceita |
    | <65 caracteres, letra e número> | 65 caracteres          | recusada |
    | abcdefgh               | sem número              | recusada  |
    | 12345678               | sem letra               | recusada  |
```

**US-001-CA-10 — Termos não aceitos** (RN-007)
```gherkin
Dado que estou na tela de cadastro
E a caixa de aceite dos termos aparece desmarcada
Quando preencho os dados válidos sem marcar o aceite e confirmo
Então a conta não é criada
E vejo que o aceite dos termos é obrigatório
```

**US-001-CA-11 — Senha protegida** (RN-008)
```gherkin
Dado que estou na tela de cadastro
Quando digito a senha e a confirmação
Então os caracteres aparecem mascarados
E, após o cadastro, a senha não fica gravada em texto puro no banco de dados
```

### Notas para teste
- CA-09 aplica **valor limite** (7/8 e 64/65 caracteres) e **partição de equivalência** (sem número, sem letra). As senhas de 64 e 65 caracteres serão geradas na massa de testes.
- CA-05 e CA-07 são candidatos a teste de **API**: verificam se a regra está no servidor, e não só na tela.
- CA-11 terá a segunda parte validada por **SQL** (etapa 14).
- O CPF `123.456.789-09` é válido pelo cálculo dos dígitos verificadores; `123.456.789-00` não é.

---

## US-002 — Login com e-mail e senha

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Alta |
| Jira | [QF-15](https://lane123nibi.atlassian.net/browse/QF-15) |
| Regras | RN-004, RN-008, RN-009, RN-010, RN-022, RN-024 |
| Pendências | — |

**Como** cliente cadastrado, **quero** entrar com meu e-mail e senha, **para** acessar minha conta e meus pedidos.

### Critérios de aceite

**US-002-CA-01 — Login com credenciais válidas** (RN-009, RN-024)
```gherkin
Dado que tenho uma conta ativa com e-mail "ana@qualityflow.com"
E acessei a tela de login diretamente
Quando informo esse e-mail e a senha correta
Então entro na plataforma com sessão autenticada
E sou levado para a página inicial
```

**US-002-CA-02 — E-mail com maiúsculas e espaços** (RN-004)
```gherkin
Dado que tenho uma conta com e-mail "ana@qualityflow.com"
Quando informo " ANA@qualityflow.com " e a senha correta
Então entro na plataforma
```

**US-002-CA-03 — Senha incorreta** (RN-010)
```gherkin
Dado que tenho uma conta com e-mail "ana@qualityflow.com"
Quando informo esse e-mail e uma senha incorreta
Então não entro na plataforma
E vejo a mensagem "E-mail ou senha inválidos"
```

**US-002-CA-04 — E-mail não cadastrado** (RN-010)
```gherkin
Dado que não existe conta com o e-mail "naoexiste@qualityflow.com"
Quando tento entrar com esse e-mail e qualquer senha
Então vejo exatamente a mesma mensagem "E-mail ou senha inválidos"
```

**US-002-CA-05 — Senha mascarada** (RN-008)
```gherkin
Dado que estou na tela de login
Quando digito a senha
Então os caracteres aparecem mascarados
```

**US-002-CA-06 — Administrador usa a mesma tela** (RN-022)
```gherkin
Dado que existe uma conta de administrador criada pela equipe da loja
Quando o administrador informa e-mail e senha na tela de login dos clientes
Então ele entra na plataforma com perfil de administrador
```

### Notas para teste
- CA-03 e CA-04 juntos provam que a mensagem não revela se o e-mail existe (risco de **enumeração de usuários**). Comparar também a resposta da API.
- CA-06 depende de uma conta de administrador criada direto no banco (massa de testes).

---

## US-003 — Bloqueio por tentativas de login inválidas

| Campo | Valor |
|---|---|
| Status | Pronta para refinamento |
| Prioridade | Média |
| Jira | [QF-16](https://lane123nibi.atlassian.net/browse/QF-16) |
| Regras | RN-011, RN-012 |
| Pendências | PEND-015 |

**Como** cliente, **quero** que minha conta seja bloqueada temporariamente após várias tentativas erradas, **para** dificultar que alguém descubra minha senha.

### Critérios de aceite

**US-003-CA-01 — Bloqueio na 5ª tentativa** (RN-011)
```gherkin
Dado que errei a senha 4 vezes seguidas
Quando erro a senha pela 5ª vez
Então a conta fica bloqueada por 15 minutos
E nem a senha correta permite entrar durante o bloqueio
```
> A mensagem exibida durante o bloqueio depende da PEND-015.

**US-003-CA-02 — Abaixo do limite não bloqueia** (RN-011)
```gherkin
Dado que errei a senha 4 vezes seguidas
Quando informo a senha correta
Então entro na plataforma
```

**US-003-CA-03 — Sucesso zera o contador** (RN-012)
```gherkin
Dado que errei a senha 4 vezes seguidas
E em seguida entrei com a senha correta
Quando erro a senha mais 4 vezes
Então a conta não fica bloqueada
```

**US-003-CA-04 — Desbloqueio automático** (RN-011)
```gherkin
Dado que minha conta foi bloqueada por tentativas inválidas
Quando se passam 15 minutos
E informo a senha correta
Então entro na plataforma
```

### Notas para teste
- Técnica de **valor limite**: 4, 5 e 6 tentativas.
- CA-04 exige esperar 15 minutos ou controlar o relógio do sistema; avaliar na automação de API.

---

## US-004 — Logout e expiração de sessão

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Média |
| Jira | [QF-17](https://lane123nibi.atlassian.net/browse/QF-17) |
| Regras | RN-015, RN-016 |
| Pendências | — |

**Como** cliente, **quero** encerrar minha sessão e que ela expire se eu esquecer, **para** que ninguém use minha conta em um computador compartilhado.

### Critérios de aceite

**US-004-CA-01 — Logout encerra a sessão** (RN-015)
```gherkin
Dado que estou logado
Quando aciono "Sair"
Então minha sessão é encerrada
E ao tentar abrir "Meus pedidos" sou levado para o login
```

**US-004-CA-02 — Botão voltar após logout** (RN-015)
```gherkin
Dado que fiz logout
Quando uso o botão "voltar" do navegador
Então não vejo dados da minha conta
```

**US-004-CA-03 — Expiração após 30 minutos de inatividade** (RN-016)
```gherkin
Dado que estou logado
E fico 30 minutos sem atividade
Quando tento abrir "Meus pedidos"
Então sou levado para o login
```

**US-004-CA-04 — Sessão continua ativa antes do limite** (RN-016)
```gherkin
Dado que estou logado
E fico 29 minutos sem atividade
Quando abro "Meus pedidos"
Então continuo logado e vejo meus pedidos
```

**US-004-CA-05 — Sem opção "Lembrar de mim"** (RN-016)
```gherkin
Dado que estou na tela de login
Então não existe a opção "Lembrar de mim"
```

### Notas para teste
- CA-01 também deve ser validado via API: o token antigo precisa ser recusado após o logout.
- CA-03 e CA-04 são **valor limite** de tempo; na execução manual, combinar com o time um ambiente com tempo de sessão reduzido.

---

## US-005 — Acesso restrito e isolamento de dados

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Alta |
| Jira | [QF-18](https://lane123nibi.atlassian.net/browse/QF-18) |
| Regras | RN-013, RN-014, RN-023, RN-024 |
| Pendências | — |

**Como** cliente, **quero** que só eu tenha acesso aos meus dados e pedidos, **para** ter minha privacidade protegida.

### Critérios de aceite

**US-005-CA-01 — Página restrita sem login** (RN-013)
```gherkin
Esquema do Cenário: Acesso a página restrita sem login
  Dado que não estou logado
  Quando tento abrir "<página>" pelo endereço direto
  Então sou levado para a tela de login

  Exemplos:
    | página                |
    | Finalização de pedido |
    | Meus pedidos          |
```

**US-005-CA-02 — Carrinho liberado para visitante** (RN-013, RN-023)
```gherkin
Dado que não estou logado
Quando adiciono um produto ao carrinho e abro o carrinho
Então vejo o produto no carrinho sem precisar fazer login
```

**US-005-CA-03 — Volta à página de origem após o login** (RN-024)
```gherkin
Dado que não estou logado
E tentei abrir "Meus pedidos" e fui levado ao login
Quando entro com credenciais válidas
Então sou levado de volta para "Meus pedidos"
```

**US-005-CA-04 — Pedido de outro cliente** (RN-014)
```gherkin
Dado que estou logado como "ana@qualityflow.com"
E existe um pedido do cliente "bruno@qualityflow.com"
Quando tento abrir esse pedido pelo endereço ou pela API
Então o acesso é negado
E nenhum dado do pedido é exibido
```

### Notas para teste
- CA-04 é o risco mais grave do módulo (vazamento de dados, LGPD). Prioridade na automação de **API**.
- A união do carrinho do visitante com o da conta (RN-023) será testada no épico de Carrinho.

---

## US-006 — Recuperação de senha

| Campo | Valor |
|---|---|
| Status | Pronta para desenvolvimento |
| Prioridade | Alta |
| Jira | [QF-19](https://lane123nibi.atlassian.net/browse/QF-19) |
| Regras | RN-006, RN-020, RN-021 |
| Pendências | — |

**Como** cliente que esqueceu a senha, **quero** redefini-la por um link enviado ao meu e-mail, **para** voltar a acessar minha conta sem depender do suporte.

### Critérios de aceite

**US-006-CA-01 — Solicitação com e-mail cadastrado** (RN-020, RN-021)
```gherkin
Dado que tenho uma conta com o e-mail "ana@qualityflow.com"
Quando solicito a recuperação de senha com esse e-mail
Então vejo a mensagem "Se o e-mail estiver cadastrado, você receberá um link"
E recebo um e-mail com o link de redefinição
```

**US-006-CA-02 — Solicitação com e-mail não cadastrado** (RN-021)
```gherkin
Dado que não existe conta com o e-mail "naoexiste@qualityflow.com"
Quando solicito a recuperação de senha com esse e-mail
Então vejo exatamente a mesma mensagem "Se o e-mail estiver cadastrado, você receberá um link"
E nenhum e-mail é enviado
```

**US-006-CA-03 — Redefinição com link válido** (RN-020, RN-006)
```gherkin
Dado que recebi um link de redefinição há menos de 1 hora
Quando abro o link e defino a nova senha "novaSenha9"
Então consigo entrar com a nova senha
E não consigo mais entrar com a senha antiga
```

**US-006-CA-04 — Link expirado** (RN-020)
```gherkin
Dado que recebi um link de redefinição há mais de 1 hora
Quando abro o link
Então não consigo redefinir a senha
E vejo que o link expirou
```

**US-006-CA-05 — Link já utilizado** (RN-020)
```gherkin
Dado que já redefini minha senha usando um link
Quando abro o mesmo link novamente
Então não consigo redefinir a senha
```

**US-006-CA-06 — Nova senha fora da política** (RN-006)
```gherkin
Dado que abri um link de redefinição válido
Quando informo a nova senha "abc1234"
Então a senha não é alterada
E vejo quais requisitos da senha não foram atendidos
```

### Notas para teste
- CA-01 e CA-02 repetem a proteção contra **enumeração de usuários** da US-002.
- Para ler os e-mails no ambiente de testes, será preciso uma caixa de e-mail de teste (definir na massa de testes).

---

## Fora deste épico

| Item | Motivo |
|---|---|
| Edição de dados e exclusão de conta | Backlog (PEND-009) |
| Criação e permissões de administradores | Módulo de Administração |
| União do carrinho do visitante com o da conta | Épico de Carrinho |
