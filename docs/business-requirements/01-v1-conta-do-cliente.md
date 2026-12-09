# 01 — V1: Conta do cliente

| Campo | Valor |
|---|---|
| Versão do portfólio | V1 |
| Sistema | WooCommerce 11.3.1 · WordPress 7.1.5 · tema Storefront 4.6.2 (ambiente local) |
| Versão do documento | 1.0 |
| Data | 2026-12-02 |
| Status geral | Aprovado |
| Fontes | Configurações da loja (lidas no ambiente), exploração da loja como visitante, comportamento padrão da plataforma |

## 1. Objetivo de negócio

Permitir que o cliente da QualityFlow tenha uma conta para acompanhar os próprios
pedidos e comprar mais rápido, com acesso seguro: entrar, sair e recuperar a senha
sem depender do suporte. A conta também protege os dados pessoais do cliente (LGPD).

## 2. Atores

| Ator | Descrição | Pode fazer na V1 |
|---|---|---|
| Visitante | Pessoa não autenticada | Criar conta, entrar, recuperar senha |
| Cliente | Usuário com papel *Customer* no WooCommerce | Entrar, sair, acessar "Minha conta" |
| Administrador | Usuário interno (*Administrator* / *Shop manager*) | Gerenciar clientes no painel (fora do escopo da V1, exceto como massa de testes) |

## 3. Fluxos

**Login (loja)**: `Minha conta` → "Nome de usuário ou e-mail" + "Senha" → **Acessar**.
Opções na tela: "Mostrar senha", "Lembre-me" e o link "Perdeu sua senha?".

**Recuperação de senha (loja)**: `Minha conta → Perdeu sua senha?` → informar usuário
ou e-mail → **Redefinir senha** → link enviado por e-mail → criar nova senha.

**Logout (loja)**: `Minha conta → Sair`.

**Cadastro (loja)**: será habilitado na página "Minha conta" (decisão da PEND-001).
Hoje, no padrão do WooCommerce, ela mostra apenas o login. O formulário terá nome de usuário,
e-mail e senha escolhidos pelo cliente (RN-013, RN-014) e o aviso de privacidade (RN-015).

**API REST**: clientes são gerenciados em `/wp-json/wc/v3/customers` (exige chave de API
de administrador). Será explorada na etapa de testes de API.

## 4. Regras de negócio

| ID | Regra | Origem | Referência | Status |
|---|---|---|---|---|
| RN-001 | O login aceita **nome de usuário ou e-mail** e senha. | Comportamento observado | `/my-account/`, rótulo do campo | Aprovada |
| RN-002 | Os campos "Nome de usuário ou e-mail" e "Senha" são obrigatórios no login. | Comportamento observado | `/my-account/`, campos marcados com * | Aprovada |
| RN-003 | O campo de senha é mascarado e pode ser exibido pelo botão "Mostrar senha". | Comportamento observado | `/my-account/` | Aprovada |
| RN-004 | O login oferece a opção "Lembre-me" para manter a sessão por mais tempo. | Comportamento observado | `/my-account/` | Aprovada |
| RN-005 | A sessão dura 2 dias sem "Lembre-me" e 14 dias com "Lembre-me". | Padrão da plataforma (WordPress) · Decisão do PO | Expiração do cookie de autenticação; PEND-010 | Aprovada |
| RN-006 | A recuperação de senha envia por e-mail um link para criar uma nova senha. | Comportamento observado | `/my-account/lost-password/` | Aprovada |
| RN-007 | O link de redefinição de senha vale por 24 horas. | Padrão da plataforma (lido no ambiente) | `password_reset_expiration` = 86400 s | Aprovada |
| RN-008 | Ao sair (logout), a sessão é encerrada e "Minha conta" volta a exigir login. | Documentação WooCommerce | Endpoint `customer-logout` | Aprovada (confirmar na execução) |
| RN-009 | Não pode existir mais de uma conta com o mesmo e-mail. | Padrão da plataforma (WordPress) | Cadastro de usuários | Aprovada |
| RN-010 | A senha (no cadastro e na redefinição) deve atingir o nível mínimo de força 3 ("forte"). A regra vale na tela **e** em requisições diretas à API; senha fraca deve ser recusada pelo servidor. No servidor, "forte" = no mínimo 12 caracteres, com maiúscula, minúscula, número e símbolo (decisão de 2026-12-09). | Configuração da loja · Decisão do PO | `woocommerce_min_password_strength` = 3; PEND-007 | Aprovada |
| RN-011 | O visitante pode criar a própria conta pela página "Minha conta". | Decisão do PO | PEND-001; opção "Permitir que clientes criem uma conta na página Minha conta" | Aprovada |
| RN-012 | As mensagens de erro do login e da recuperação de senha **não podem revelar** se o e-mail ou usuário está cadastrado (mensagem genérica). | Decisão do PO | PEND-005; evidências E-01 a E-03 | Aprovada |
| RN-013 | No cadastro, o cliente escolhe o próprio nome de usuário. | Decisão do PO | PEND-002; opção "Gerar nome de usuário automaticamente" desativada | Aprovada |
| RN-014 | No cadastro, o cliente digita a própria senha (sem link por e-mail). | Decisão do PO | PEND-003; opção "Enviar link para definir senha" desativada | Aprovada |
| RN-015 | A página "Política de privacidade" é publicada e o cadastro exibe o aviso de privacidade com link para ela (LGPD). | Decisão do PO | PEND-004; Configurações → Contas e privacidade | Aprovada |
| RN-016 | Os títulos das páginas da loja ficam em português: Minha conta, Carrinho, Finalizar compra e Loja. | Decisão do PO | PEND-009 | Aprovada |

## 5. Pendências de refinamento

| ID | Tipo | Lacuna | Pergunta ao PO | Opções | Impacto nos testes |
|---|---|---|---|---|---|
| PEND-001 | Configuração | O cadastro pela página "Minha conta" vem desativado. Sem ele, o cliente não consegue criar conta sozinho na V1. | O cliente pode criar conta na página "Minha conta"? | a) Sim · b) Não (contas só pelo checkout, na V3) — **Resolvida: a** | Cadastro entra na V1 (RN-011) |
| PEND-002 | Configuração | Hoje o nome de usuário é gerado automaticamente a partir do e-mail. | O cliente escolhe o próprio nome de usuário ou ele é gerado pelo e-mail? | a) Gerado (atual) · b) Cliente escolhe — **Resolvida: b** | RN-013 |
| PEND-003 | Configuração | Hoje a senha é gerada automaticamente e o cliente recebe um link por e-mail para defini-la. | O cliente digita a senha no cadastro ou recebe um link por e-mail? | a) Link por e-mail (atual) · b) Cliente digita — **Resolvida: b** | RN-014 |
| PEND-004 | Lacuna | Não há texto de consentimento de privacidade definido para o cadastro, e a página "Política de privacidade" está em **rascunho**. | A loja exibirá a política de privacidade no cadastro (LGPD)? A página será publicada? | a) Publicar e exibir · b) Fora da V1 — **Resolvida: a** | RN-015 |
| PEND-005 | Risco de segurança | O login e a recuperação de senha **revelam se o e-mail está cadastrado** (enumeração de usuários). Ver evidências na seção 6. | Aceitar o comportamento padrão da plataforma ou exigir mensagem genérica? | a) Aceitar e registrar o risco · b) Exigir correção (registrar como defeito) — **Resolvida: b** | Nova RN-012; o comportamento atual será registrado como defeito na execução |
| PEND-006 | Risco de segurança | A plataforma não tem, por padrão, limite de tentativas de login (a confirmar na exploração). | Deve haver bloqueio após tentativas inválidas? | a) Aceitar sem bloqueio · b) Exigir bloqueio (exige plugin: nova ferramenta) — **Resolvida: a** | Risco aceito (seção 7); teste exploratório documenta o comportamento |
| PEND-007 | Lacuna / possível divergência | A força mínima da senha é verificada pelo medidor no navegador. Não se sabe se o servidor recusa uma senha fraca enviada direto (ex.: pela API). | Manter a política padrão (nível "forte")? A regra precisa valer também pela API? | a) Padrão, só na tela · b) Padrão, também na API — **Resolvida: b** | RN-010; testes de API de senha |
| PEND-008 | Infraestrutura | O ambiente local não envia e-mails, então os links de recuperação (e de cadastro, se PEND-003 = a) não chegam a ninguém. | Podemos adicionar o **Mailpit** (caixa de e-mail falsa, local) ao ambiente? | a) Sim · b) Testar sem e-mail (cobertura parcial) — **Resolvida: a** | Mailpit será adicionado ao ambiente Docker |
| PEND-009 | Conteúdo | As páginas da loja estão em inglês ("My account", "Cart", "Checkout", "Shop"), embora o restante esteja em português. | Traduzir os títulos das páginas para português? | a) Traduzir · b) Manter — **Resolvida: a** | RN-016 |
| PEND-010 | Configuração | A duração da sessão segue o padrão da plataforma (RN-005). | Aceitar 2 dias / 14 dias com "Lembre-me"? | a) Aceitar · b) Alterar (exige código ou plugin) — **Resolvida: a** | RN-005 |

## 6. Evidências da exploração (2026-12-02)

| # | Ação | Resultado observado | Observação |
|---|---|---|---|
| E-01 | Login com e-mail **não cadastrado** | "Endereço de e-mail desconhecido. Verifique novamente ou tente seu nome de usuário." | Revela que o e-mail não existe |
| E-02 | Login com e-mail **cadastrado** e senha errada | "Erro: a senha fornecida para o e-mail admin@qualityflow.test está incorreta. Perdeu a senha?" | Revela que o e-mail existe |
| E-03 | Recuperação com e-mail **não cadastrado** | "Nome de usuário ou e-mail inválido." | Revela que o e-mail não existe |
| E-04 | Acesso a `/my-account/` como visitante | Apenas o formulário de login; sem cadastro | Padrão do WooCommerce, antes da decisão da PEND-001 |

## 7. Riscos de qualidade

| Risco | Probabilidade | Impacto | Por que importa |
|---|---|---|---|
| Enumeração de usuários (E-01 a E-03) | Alta (já observado) | Médio | Facilita ataques direcionados e phishing contra clientes. Contraria a RN-012: defeito a registrar |
| Sem limite de tentativas de login | Média | Alto | Permite tentativa de senhas por força bruta. **Risco aceito pelo PO** (PEND-006) |
| Política de senha aplicada só no navegador | Média | Médio | Contas com senha fraca criadas pela API ou por requisição direta. Contraria a RN-010 se ocorrer |
| Link de recuperação reutilizável ou válido após o prazo | Baixa | Alto | Tomada de conta |
| Sessão ativa após o logout | Baixa | Alto | Acesso indevido em computador compartilhado |
| Dados pessoais sem política de privacidade publicada | Alta (já observado) | Médio | Exigência da LGPD. Tratado pela RN-015 |

## 8. Fora de escopo da V1

- Edição de dados da conta, endereços e exclusão de conta.
- Criação de conta durante o checkout e compra como visitante (V3 — Pedidos).
- Gestão de clientes pelo painel administrativo (apenas para preparar massa de testes).
- Login social e autenticação em dois fatores.

## 9. Histórico de decisões

| Data | Decisão | Decidido por | Justificativa |
|---|---|---|---|
| 2026-12-02 | Escopo da V1: cadastro, login, logout e recuperação de senha | Autora | Primeira versão pequena com ciclo completo |
| 2026-12-02 | Configurações de contas mantidas no padrão do WooCommerce até o refinamento | QA | São decisões de negócio do PO |
| 2026-12-02 | PEND-001: cadastro habilitado na página "Minha conta" (RN-011) | Autora (PO) | Cadastro faz parte do escopo da V1 |
| 2026-12-02 | PEND-005: mensagens genéricas no login e na recuperação (RN-012); comportamento atual será registrado como defeito | Autora (PO) | Enumeração de usuários é risco de segurança |
| 2026-12-02 | PEND-008: adicionar o Mailpit (caixa de e-mail local) ao ambiente | Autora (PO) | Permite testar recuperação de senha de ponta a ponta |
| 2026-12-02 | PEND-002: cliente escolhe o nome de usuário (RN-013) | Autora (PO) | Amplia a validação do cadastro |
| 2026-12-02 | PEND-003: cliente digita a senha no cadastro (RN-014) | Autora (PO) | Permite validar a força da senha no cadastro |
| 2026-12-02 | PEND-004: publicar a política de privacidade e exibir o aviso no cadastro (RN-015) | Autora (PO) | LGPD |
| 2026-12-02 | PEND-006: sem bloqueio por tentativas; risco aceito | Autora (PO) | Bloqueio exigiria plugin adicional |
| 2026-12-02 | PEND-007: força mínima da senha vale também na API (RN-010) | Autora (PO) | Regra de segurança não pode depender só do navegador |
| 2026-12-02 | PEND-009: títulos das páginas em português (RN-016) | Autora (PO) | Consistência da loja em pt-BR |
| 2026-12-02 | PEND-010: duração da sessão no padrão da plataforma (RN-005) | Autora (PO) | Sem ganho para o escopo da V1 |
| 2026-12-02 | RN-001 a RN-004 e RN-006 a RN-009 aprovadas; documento aprovado (v1.0) | Autora (PO) | Comportamentos observados aceitos como regra da QualityFlow |
| 2026-12-09 | BUG-001: corrigir com plugin da QualityFlow; regra no servidor = 12+ caracteres com maiúscula, minúscula, número e símbolo (RN-010) | Autora (PO) | Severidade alta; regra explícita, igual à dica da loja e testável por valor limite, sem ferramenta nova |
| 2026-12-09 | BUG-002, BUG-003 e BUG-004: risco aceito na V1, correção adiada | Autora (PO) | Severidade média; reteste automatizado pronto para quando houver correção |
