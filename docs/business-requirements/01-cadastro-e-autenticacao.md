# 01 — Cadastro de clientes e autenticação

| Campo | Valor |
|---|---|
| Módulo | Cadastro de clientes + Login e autenticação |
| Versão do documento | 0.3 |
| Data | 2026-12-02 |
| Status geral | Refinado (2 pendências novas: PEND-014, PEND-015) |

## 1. Objetivo de negócio

Permitir que um visitante crie uma conta de cliente no QualityFlow e acesse a plataforma
de forma segura, para que possa comprar, acompanhar e cancelar os próprios pedidos.
A conta também separa o que cada cliente pode ver: os pedidos de um cliente não podem
ficar visíveis para outro.

## 2. Atores

| Ator | Descrição | Pode fazer |
|---|---|---|
| Visitante | Pessoa não autenticada | Criar conta, fazer login, recuperar senha, consultar e pesquisar produtos, adicionar itens ao carrinho (RN-023) |
| Cliente | Pessoa com conta ativa e autenticada | Fazer login/logout, acessar os próprios dados e pedidos, finalizar pedidos |
| Administrador | Usuário interno da loja | Fazer login pela mesma tela dos clientes (RN-022); permissões detalhadas no módulo de Administração |

## 3. Fluxo principal (caminho feliz)

**Cadastro**
1. O visitante acessa a tela de cadastro.
2. Preenche os campos obrigatórios (RN-001).
3. Aceita os termos de uso e a política de privacidade.
4. Confirma o cadastro.
5. O sistema valida os dados, cria a conta já ativa (RN-018), exibe mensagem de sucesso
   e o cliente já fica logado (RN-019).

**Login**
1. O cliente acessa a tela de login.
2. Informa e-mail e senha.
3. O sistema valida as credenciais e cria uma sessão autenticada.
4. O cliente vai para a página inicial ou volta à página que exigiu o login (RN-024).

**Recuperação de senha**
1. Na tela de login, o visitante aciona "Esqueci minha senha" e informa o e-mail.
2. O sistema exibe sempre a mesma mensagem genérica (RN-021).
3. Se o e-mail tiver conta, o sistema envia um link de redefinição (RN-020).
4. Pelo link, o cliente define uma nova senha, que segue a política da RN-006.

**Logout**
1. O cliente autenticado aciona "Sair".
2. O sistema encerra a sessão; páginas restritas deixam de ser acessíveis.

## 4. Regras de negócio

| ID | Regra | Origem | Status |
|---|---|---|---|
| RN-001 | O cadastro só é concluído com os campos obrigatórios preenchidos: nome completo, CPF, telefone celular, e-mail, senha e confirmação de senha. A data de nascimento é opcional e não há idade mínima. | Proposta QA, valores informados pelo negócio | Aprovada |
| RN-002 | O e-mail deve ter formato válido (texto@dominio.ext). | Proposta QA | Aprovada |
| RN-003 | Não pode existir mais de uma conta com o mesmo e-mail. | Proposta QA | Aprovada |
| RN-004 | A comparação de e-mail ignora maiúsculas/minúsculas e espaços no início e no fim (`Ana@X.com ` = `ana@x.com`). | Proposta QA | Aprovada |
| RN-005 | A senha deve ser digitada duas vezes (senha e confirmação), e os dois valores devem ser iguais. | Proposta QA | Aprovada |
| RN-006 | A senha deve ter de 8 a 64 caracteres, com pelo menos 1 letra e 1 número. | Proposta QA, valores informados pelo negócio | Aprovada |
| RN-007 | O cadastro exige aceite explícito dos termos de uso e da política de privacidade (LGPD); a caixa não vem marcada. | Proposta QA | Aprovada |
| RN-008 | A senha nunca é exibida nem armazenada em texto puro. | Proposta QA | Aprovada |
| RN-009 | O login é feito com e-mail e senha. | Proposta QA | Aprovada |
| RN-010 | Em falha de login, a mensagem é genérica ("E-mail ou senha inválidos"), sem revelar se o e-mail existe. | Proposta QA | Aprovada |
| RN-011 | Após 5 tentativas de login inválidas seguidas, a conta é bloqueada por 15 minutos, com desbloqueio automático. | Proposta QA, valores informados pelo negócio | Aprovada |
| RN-012 | Uma tentativa de login bem-sucedida zera o contador de tentativas inválidas. | Proposta QA | Aprovada |
| RN-013 | Páginas restritas (finalização de pedido, meus pedidos) exigem sessão autenticada; sem sessão, o usuário é levado ao login. | Proposta QA, ajustada pelo negócio | Aprovada |
| RN-014 | Um cliente só acessa os próprios dados e pedidos. | Proposta QA | Aprovada |
| RN-015 | Após o logout, a sessão anterior não pode mais ser usada (inclusive pelo botão "voltar" do navegador). | Proposta QA | Aprovada |
| RN-016 | A sessão expira após 30 minutos de inatividade. Não existe a opção "Lembrar de mim". | Proposta QA, valores informados pelo negócio | Aprovada |
| RN-017 | O CPF deve ser válido (dígitos verificadores) e único entre as contas. É aceito com ou sem máscara (`123.456.789-09` = `12345678909`). | Informada pelo negócio | Aprovada |
| RN-018 | A conta é criada já ativa; não há confirmação de e-mail. | Informada pelo negócio | Aprovada |
| RN-019 | Ao concluir o cadastro, o cliente já fica logado. | Informada pelo negócio | Aprovada |
| RN-020 | A recuperação de senha envia por e-mail um link de redefinição válido por 1 hora e de uso único. | Informada pelo negócio | Aprovada |
| RN-021 | Ao solicitar a recuperação, o sistema sempre exibe a mesma mensagem ("Se o e-mail estiver cadastrado, você receberá um link"), exista a conta ou não. | Informada pelo negócio | Aprovada |
| RN-022 | Administradores usam a mesma tela de login dos clientes; contas de administrador não são criadas pelo cadastro público. | Informada pelo negócio | Aprovada |
| RN-023 | O visitante pode adicionar itens ao carrinho; ao fazer login, o carrinho do visitante é unido ao da conta. O login é exigido apenas para finalizar o pedido. | Informada pelo negócio | Aprovada |
| RN-024 | Quando o login é exigido por uma página restrita, o cliente volta a essa página após entrar; um login feito diretamente leva à página inicial. | Informada pelo negócio | Aprovada |

## 5. Pendências de refinamento

| ID | Pergunta | Resposta do negócio | Status | Resultado |
|---|---|---|---|---|
| PEND-001 | Quais campos e quais obrigatórios? | Nome, CPF, telefone celular obrigatórios; data de nascimento opcional | Resolvida | RN-001 |
| PEND-002 | CPF obrigatório, único e validado? | Sim: único e validado; aceita com ou sem máscara | Resolvida | RN-017 |
| PEND-003 | Política de senha? | 8 a 64 caracteres, 1 letra e 1 número | Resolvida | RN-006 |
| PEND-004 | Idade mínima? | Não há idade mínima | Resolvida | RN-001 |
| PEND-005 | Bloqueio por tentativas? | 5 tentativas, 15 minutos, desbloqueio automático | Resolvida | RN-011 |
| PEND-006 | Confirmação de e-mail? | Não exige | Resolvida | RN-018 |
| PEND-007 | Tempo de sessão / "Lembrar de mim"? | 30 minutos; sem "Lembrar de mim" | Resolvida | RN-016 |
| PEND-008 | Recuperação de senha no escopo? | Sim: link por e-mail, 1 hora, uso único, mensagem genérica | Resolvida | RN-020, RN-021 |
| PEND-009 | Edição de dados e exclusão de conta? | Fica para uma próxima versão | Resolvida (backlog) | Fora de escopo |
| PEND-010 | Login automático após cadastro? | Sim | Resolvida | RN-019 |
| PEND-011 | Contas de administrador? | Mesma tela de login; criadas fora do cadastro público | Resolvida | RN-022 |
| PEND-012 | Carrinho para visitante? | Sim, e é unido ao da conta no login | Resolvida | RN-023, RN-013 |
| PEND-013 | Redirecionamento após login? | Volta à página de origem | Resolvida | RN-024 |
| PEND-014 | CPFs com todos os dígitos iguais (ex.: `111.111.111-11`) passam no cálculo dos dígitos verificadores, mas não existem. Devem ser recusados? | — | Aberta | RN-017 |
| PEND-015 | Que mensagem o cliente vê quando a conta está bloqueada? Uma mensagem específica ("Conta bloqueada, tente em 15 minutos") revela que o e-mail existe, contrariando a ideia da RN-010. | — | Aberta | RN-011, RN-010 |

## 6. Riscos de qualidade

| Risco | Probabilidade | Impacto | Por que importa |
|---|---|---|---|
| Cliente acessar pedidos de outro cliente (falha de autorização) | Média | Alto | Vazamento de dados pessoais, violação da LGPD |
| Contas duplicadas pelo mesmo e-mail ou CPF (variação de maiúsculas, espaços ou máscara) | Média | Médio | Pedidos espalhados entre contas, suporte confuso |
| Mensagens de login ou de recuperação revelando se o e-mail existe | Média | Médio | Permite descobrir quais e-mails têm conta (enumeração de usuários) |
| Ausência de bloqueio por tentativas | Baixa | Alto | Permite tentativa de senhas por força bruta |
| Sessão não invalidada no logout | Média | Alto | Acesso indevido em computador compartilhado |
| Link de recuperação reutilizável ou sem expiração | Média | Alto | Permite tomar a conta de outra pessoa |
| Carrinho perdido ou duplicado ao unir o carrinho do visitante | Média | Médio | Perda de venda; será detalhado no módulo de Carrinho |
| Validações apenas na tela, não no servidor | Média | Alto | A API aceitaria dados inválidos; será coberto nos testes de API |

## 7. Fora de escopo

- Login social (Google, Facebook etc.).
- Autenticação em dois fatores.
- Opção "Lembrar de mim" (RN-016).
- Edição de dados e exclusão de conta (PEND-009, backlog).
- Criação e permissões de administradores (módulo de Administração).
- Regras de união do carrinho além da RN-023 (módulo de Carrinho).
- Gestão de endereços de entrega (módulo de Finalização de pedidos).

## 8. Histórico de decisões

| Data | Decisão | Decidido por | Justificativa |
|---|---|---|---|
| 2026-12-02 | Analisar Cadastro e Login no mesmo documento | QA + PO | São funcionalidades acopladas: o login depende da conta criada no cadastro |
| 2026-12-02 | Aprovadas as regras RN-001 a RN-016 | PO | Regras validadas sem ajustes. RN-006, RN-011 e RN-016 estão aprovadas, mas os valores dependem de PEND-003, PEND-005 e PEND-007 |
| 2026-12-02 | Refinamento: resolvidas as 13 pendências (PEND-001 a PEND-013) | PO | Sessão de refinamento com a QA; respostas na seção 5 |
| 2026-12-02 | RN-001, RN-006, RN-011 e RN-016 receberam os valores definidos no refinamento | PO | Regras já aprovadas dependiam desses valores |
| 2026-12-02 | RN-013 ajustada: carrinho deixou de ser página restrita | PO | Decisão da PEND-012: visitante pode usar o carrinho |
| 2026-12-02 | Criadas e aprovadas as regras RN-017 a RN-024 | PO | Respostas às pendências |
| 2026-12-02 | Recuperação de senha entra no escopo do módulo | PO | Decisão da PEND-008; gera a história US-006 |
| 2026-12-02 | Edição de dados e exclusão de conta vão para o backlog | PO | Decisão da PEND-009; manter o módulo enxuto |
