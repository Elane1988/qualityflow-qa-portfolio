# EP-01 — Conta e acesso do cliente

| Campo | Valor |
|---|---|
| Módulo de origem | [01-cadastro-e-autenticacao](../business-requirements/01-cadastro-e-autenticacao.md) |
| Objetivo | Permitir que o visitante crie a própria conta e acesse a plataforma com segurança, vendo apenas os próprios dados e pedidos |
| Jira | [QF-13](https://lane123nibi.atlassian.net/browse/QF-13) |

## Mapa de cobertura

| RN | Regra (resumo) | Coberta por |
|---|---|---|
| RN-001 | Campos obrigatórios | US-001 |
| RN-002 | Formato de e-mail | US-001 |
| RN-003 | E-mail único | US-001 |
| RN-004 | E-mail sem diferença de maiúsculas/espaços | US-001, US-002 |
| RN-005 | Confirmação de senha | US-001 |
| RN-006 | Política de senha | US-001 |
| RN-007 | Aceite dos termos (LGPD) | US-001 |
| RN-008 | Senha nunca exibida nem em texto puro | US-001, US-002 |
| RN-009 | Login com e-mail e senha | US-002 |
| RN-010 | Mensagem genérica de falha | US-002 |
| RN-011 | Bloqueio após N tentativas | US-003 |
| RN-012 | Sucesso zera o contador | US-003 |
| RN-013 | Páginas restritas exigem sessão | US-005 |
| RN-014 | Cliente só acessa os próprios dados | US-005 |
| RN-015 | Logout invalida a sessão | US-004 |
| RN-016 | Expiração por inatividade | US-004 |

---

## US-001 — Cadastro de cliente

| Campo | Valor |
|---|---|
| Status | Pronta para refinamento |
| Prioridade | Alta |
| Jira | [QF-14](https://lane123nibi.atlassian.net/browse/QF-14) |
| Regras | RN-001 a RN-008 |
| Pendências | PEND-001, PEND-002, PEND-003, PEND-004, PEND-006, PEND-010 |

**Como** visitante, **quero** criar minha conta no QualityFlow, **para** poder comprar e acompanhar meus pedidos.

### Critérios de aceite

**US-001-CA-01 — Cadastro com dados válidos** (RN-001, RN-007)
```gherkin
Dado que estou na tela de cadastro
E preencho todos os campos obrigatórios com dados válidos
E aceito os termos de uso e a política de privacidade
Quando confirmo o cadastro
Então a conta é criada
E vejo uma mensagem de sucesso
```
> Resultado após o cadastro (já logado ou não) depende da PEND-010.

**US-001-CA-02 — Campo obrigatório vazio** (RN-001) · *bloqueado por PEND-001*
```gherkin
Dado que estou na tela de cadastro
E deixo o campo <campo obrigatório da PEND-001> vazio
Quando confirmo o cadastro
Então a conta não é criada
E o campo vazio é indicado como obrigatório
```

**US-001-CA-03 — E-mail com formato inválido** (RN-002)
```gherkin
Dado que estou na tela de cadastro
Quando informo o e-mail "ana.silva@" e confirmo o cadastro
Então a conta não é criada
E vejo que o formato do e-mail é inválido
```

**US-001-CA-04 — E-mail já cadastrado** (RN-003, RN-004)
```gherkin
Dado que já existe uma conta com o e-mail "ana@qualityflow.com"
Quando tento me cadastrar com o e-mail " Ana@QualityFlow.com "
Então a conta não é criada
E vejo que o e-mail já está em uso
```

**US-001-CA-05 — Senha e confirmação diferentes** (RN-005)
```gherkin
Dado que estou na tela de cadastro
Quando informo senhas diferentes nos campos senha e confirmação
Então a conta não é criada
E vejo que as senhas não conferem
```

**US-001-CA-06 — Senha fora da política** (RN-006) · *bloqueado por PEND-003*
```gherkin
Dado que estou na tela de cadastro
Quando informo uma senha que não atende <política da PEND-003>
Então a conta não é criada
E vejo quais requisitos da senha não foram atendidos
```

**US-001-CA-07 — Termos não aceitos** (RN-007)
```gherkin
Dado que estou na tela de cadastro
E a caixa de aceite dos termos aparece desmarcada
Quando preencho os dados válidos sem marcar o aceite e confirmo
Então a conta não é criada
E vejo que o aceite dos termos é obrigatório
```

**US-001-CA-08 — Senha protegida** (RN-008)
```gherkin
Dado que estou na tela de cadastro
Quando digito a senha e a confirmação
Então os caracteres aparecem mascarados
E, após o cadastro, a senha não fica gravada em texto puro no banco de dados
```

### Notas para teste
- CA-04 é candidato a teste de **API** (verifica se a regra está no servidor, e não só na tela).
- CA-08 terá a segunda parte validada por **SQL** (etapa 14).
- PEND-006 (confirmação de e-mail) pode adicionar um estado "pendente" à conta e mudar CA-01.

---

## US-002 — Login com e-mail e senha

| Campo | Valor |
|---|---|
| Status | Pronta para refinamento |
| Prioridade | Alta |
| Jira | [QF-15](https://lane123nibi.atlassian.net/browse/QF-15) |
| Regras | RN-004, RN-008, RN-009, RN-010 |
| Pendências | PEND-006, PEND-013 |

**Como** cliente cadastrado, **quero** entrar com meu e-mail e senha, **para** acessar minha conta e meus pedidos.

### Critérios de aceite

**US-002-CA-01 — Login com credenciais válidas** (RN-009)
```gherkin
Dado que tenho uma conta ativa com e-mail "ana@qualityflow.com"
Quando informo esse e-mail e a senha correta
Então entro na plataforma com sessão autenticada
```
> Página de destino após o login depende da PEND-013.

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

### Notas para teste
- CA-03 e CA-04 juntos provam que a mensagem não revela se o e-mail existe (risco de **enumeração de usuários**). Comparar também a resposta da API.

---

## US-003 — Bloqueio por tentativas de login inválidas

| Campo | Valor |
|---|---|
| Status | Pronta para refinamento |
| Prioridade | Média |
| Jira | [QF-16](https://lane123nibi.atlassian.net/browse/QF-16) |
| Regras | RN-011, RN-012 |
| Pendências | PEND-005 |

**Como** cliente, **quero** que minha conta seja bloqueada temporariamente após várias tentativas erradas, **para** dificultar que alguém descubra minha senha.

### Critérios de aceite

**US-003-CA-01 — Bloqueio ao atingir o limite** (RN-011) · *bloqueado por PEND-005*
```gherkin
Dado que errei a senha <N - 1> vezes seguidas
Quando erro a senha pela <N>ª vez
Então a conta fica bloqueada por <tempo da PEND-005>
E nem a senha correta permite entrar durante o bloqueio
```

**US-003-CA-02 — Abaixo do limite não bloqueia** (RN-011) · *bloqueado por PEND-005*
```gherkin
Dado que errei a senha <N - 1> vezes seguidas
Quando informo a senha correta
Então entro na plataforma
```

**US-003-CA-03 — Sucesso zera o contador** (RN-012) · *bloqueado por PEND-005*
```gherkin
Dado que errei a senha <N - 1> vezes seguidas
E em seguida entrei com a senha correta
Quando erro a senha mais <N - 1> vezes
Então a conta não fica bloqueada
```

### Notas para teste
- Técnica de **valor limite**: N-1, N e N+1 tentativas.
- Testar o fim do bloqueio exige controlar o tempo; avaliar na automação (API).

---

## US-004 — Logout e expiração de sessão

| Campo | Valor |
|---|---|
| Status | Pronta para refinamento |
| Prioridade | Média |
| Jira | [QF-17](https://lane123nibi.atlassian.net/browse/QF-17) |
| Regras | RN-015, RN-016 |
| Pendências | PEND-007 |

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

**US-004-CA-03 — Expiração por inatividade** (RN-016) · *bloqueado por PEND-007*
```gherkin
Dado que estou logado
E fico inativo por <tempo da PEND-007>
Quando tento abrir uma página restrita
Então sou levado para o login
```

### Notas para teste
- CA-01 também deve ser validado via API: o token antigo precisa ser recusado após o logout.

---

## US-005 — Acesso restrito e isolamento de dados

| Campo | Valor |
|---|---|
| Status | Pronta para refinamento |
| Prioridade | Alta |
| Jira | [QF-18](https://lane123nibi.atlassian.net/browse/QF-18) |
| Regras | RN-013, RN-014 |
| Pendências | PEND-011, PEND-012, PEND-013 |

**Como** cliente, **quero** que só eu tenha acesso aos meus dados e pedidos, **para** ter minha privacidade protegida.

### Critérios de aceite

**US-005-CA-01 — Página restrita sem login** (RN-013)
```gherkin
Dado que não estou logado
Quando tento abrir "Meus pedidos" pelo endereço direto
Então sou levado para a tela de login
```

**US-005-CA-02 — Pedido de outro cliente** (RN-014)
```gherkin
Dado que estou logado como "ana@qualityflow.com"
E existe um pedido do cliente "bruno@qualityflow.com"
Quando tento abrir esse pedido pelo endereço ou pela API
Então o acesso é negado
E nenhum dado do pedido é exibido
```

### Notas para teste
- CA-02 é o risco mais grave do módulo (vazamento de dados, LGPD). Prioridade na automação de **API**.
- Quais páginas são restritas depende da PEND-012 (carrinho para visitante).

---

## Fora deste épico

| Item | Motivo |
|---|---|
| Recuperação de senha | Aguardando PEND-008 |
| Edição de dados e exclusão de conta | Aguardando PEND-009 |
| Contas de administrador | Aguardando PEND-011 |
