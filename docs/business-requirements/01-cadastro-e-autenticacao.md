# 01 — Cadastro de clientes e autenticação

| Campo | Valor |
|---|---|
| Módulo | Cadastro de clientes + Login e autenticação |
| Versão do documento | 0.2 |
| Data | 2026-12-02 |
| Status geral | Em refinamento |

## 1. Objetivo de negócio

Permitir que um visitante crie uma conta de cliente no QualityFlow e acesse a plataforma
de forma segura, para que possa comprar, acompanhar e cancelar os próprios pedidos.
A conta também separa o que cada cliente pode ver: os pedidos de um cliente não podem
ficar visíveis para outro.

## 2. Atores

| Ator | Descrição | Pode fazer |
|---|---|---|
| Visitante | Pessoa não autenticada | Criar conta, fazer login, consultar e pesquisar produtos (ver PEND-012) |
| Cliente | Pessoa com conta ativa e autenticada | Fazer login/logout, acessar os próprios dados e pedidos |
| Administrador | Usuário interno da loja | Fazer login; demais permissões neste módulo estão em aberto (ver PEND-011) |

## 3. Fluxo principal (caminho feliz)

**Cadastro**
1. O visitante acessa a tela de cadastro.
2. Preenche os dados obrigatórios (lista final em PEND-001).
3. Aceita os termos de uso e a política de privacidade.
4. Confirma o cadastro.
5. O sistema valida os dados, cria a conta e exibe mensagem de sucesso.

**Login**
1. O cliente acessa a tela de login.
2. Informa e-mail e senha.
3. O sistema valida as credenciais e cria uma sessão autenticada.
4. O cliente é direcionado para a página inicial (destino final em PEND-013).

**Logout**
1. O cliente autenticado aciona "Sair".
2. O sistema encerra a sessão; páginas restritas deixam de ser acessíveis.

## 4. Regras de negócio

| ID | Regra | Origem | Status |
|---|---|---|---|
| RN-001 | O cadastro só é concluído se todos os campos obrigatórios estiverem preenchidos. | Proposta QA | Aprovada |
| RN-002 | O e-mail deve ter formato válido (texto@dominio.ext). | Proposta QA | Aprovada |
| RN-003 | Não pode existir mais de uma conta com o mesmo e-mail. | Proposta QA | Aprovada |
| RN-004 | A comparação de e-mail ignora maiúsculas/minúsculas e espaços no início e no fim (`Ana@X.com ` = `ana@x.com`). | Proposta QA | Aprovada |
| RN-005 | A senha deve ser digitada duas vezes (senha e confirmação), e os dois valores devem ser iguais. | Proposta QA | Aprovada |
| RN-006 | A senha deve obedecer à política de complexidade definida em PEND-003. | Proposta QA | Aprovada |
| RN-007 | O cadastro exige aceite explícito dos termos de uso e da política de privacidade (LGPD); a caixa não vem marcada. | Proposta QA | Aprovada |
| RN-008 | A senha nunca é exibida nem armazenada em texto puro. | Proposta QA | Aprovada |
| RN-009 | O login é feito com e-mail e senha. | Proposta QA | Aprovada |
| RN-010 | Em falha de login, a mensagem é genérica ("E-mail ou senha inválidos"), sem revelar se o e-mail existe. | Proposta QA | Aprovada |
| RN-011 | Após um número N de tentativas de login inválidas seguidas, a conta é bloqueada temporariamente (valores em PEND-005). | Proposta QA | Aprovada |
| RN-012 | Uma tentativa de login bem-sucedida zera o contador de tentativas inválidas. | Proposta QA | Aprovada |
| RN-013 | Páginas restritas (carrinho/finalização, meus pedidos) exigem sessão autenticada; sem sessão, o usuário é levado ao login. | Proposta QA | Aprovada |
| RN-014 | Um cliente só acessa os próprios dados e pedidos. | Proposta QA | Aprovada |
| RN-015 | Após o logout, a sessão anterior não pode mais ser usada (inclusive pelo botão "voltar" do navegador). | Proposta QA | Aprovada |
| RN-016 | A sessão expira após um período de inatividade (valor em PEND-007). | Proposta QA | Aprovada |

## 5. Pendências de refinamento

| ID | Lacuna identificada | Pergunta ao negócio | Impacto nos testes | RN relacionada |
|---|---|---|---|---|
| PEND-001 | Campos do cadastro indefinidos | Quais campos o cadastro tem e quais são obrigatórios? (sugestão: nome completo, e-mail, CPF, telefone, data de nascimento, senha) | Sem isso não há como testar obrigatoriedade nem formato | RN-001 |
| PEND-002 | CPF não definido | O CPF é obrigatório? Deve ser único e validado pelo dígito verificador? | Define testes de unicidade e de valores inválidos | RN-001 |
| PEND-003 | Política de senha | Qual o tamanho mínimo e máximo? Exige letra maiúscula, número ou símbolo? | Base para os testes de valor limite da senha | RN-006 |
| PEND-004 | Idade mínima | Existe idade mínima para criar conta (ex.: 18 anos)? | Testes de limite com a data de nascimento | — |
| PEND-005 | Bloqueio por tentativas | Quantas tentativas inválidas bloqueiam a conta? Por quanto tempo? O desbloqueio é automático? | Testes de limite (N-1, N, N+1) e de segurança | RN-011 |
| PEND-006 | Confirmação de e-mail | A conta exige confirmar o e-mail antes do primeiro login? | Muda o fluxo principal e cria estados da conta (pendente/ativa) | RN-009 |
| PEND-007 | Tempo de sessão | Após quanto tempo de inatividade a sessão expira? Existe a opção "Lembrar de mim"? | Testes de expiração de sessão | RN-016 |
| PEND-008 | Recuperação de senha | "Esqueci minha senha" faz parte deste módulo? Como funciona (link por e-mail, validade do link)? | Pode adicionar um fluxo inteiro ao escopo | — |
| PEND-009 | Edição de dados e exclusão de conta | O cliente pode alterar os dados e excluir a conta (direito previsto na LGPD)? O e-mail pode ser alterado? | Define o escopo e os testes de unicidade na edição | RN-003 |
| PEND-010 | Login após cadastro | Ao concluir o cadastro, o cliente já entra logado ou precisa fazer login? | Muda o resultado esperado do cadastro | — |
| PEND-011 | Contas de administrador | Como os administradores são criados? Usam a mesma tela de login? Há regras de senha diferentes? | Define testes de perfil e permissão | RN-013 |
| PEND-012 | Navegação sem login | O visitante pode adicionar itens ao carrinho? Se sim, o carrinho é mantido depois do login? | Impacta a integração com o módulo de Carrinho | RN-013 |
| PEND-013 | Redirecionamento após login | Se o login for exigido no meio de uma ação (ex.: finalizar compra), o cliente volta para onde estava? | Resultado esperado dos testes de RN-013 | RN-013 |

## 6. Riscos de qualidade

| Risco | Probabilidade | Impacto | Por que importa |
|---|---|---|---|
| Cliente acessar pedidos de outro cliente (falha de autorização) | Média | Alto | Vazamento de dados pessoais, violação da LGPD |
| Contas duplicadas pelo mesmo e-mail (variação de maiúsculas ou espaços) | Média | Médio | Pedidos espalhados entre contas, suporte confuso |
| Mensagem de erro de login revelando se o e-mail existe | Média | Médio | Permite descobrir quais e-mails têm conta (enumeração de usuários) |
| Ausência de bloqueio por tentativas | Baixa | Alto | Permite tentativa de senhas por força bruta |
| Sessão não invalidada no logout | Média | Alto | Acesso indevido em computador compartilhado |
| Validações apenas na tela, não no servidor | Média | Alto | A API aceitaria dados inválidos; será coberto nos testes de API |

## 7. Fora de escopo

- Login social (Google, Facebook etc.).
- Autenticação em dois fatores.
- Gestão de endereços de entrega (será tratada na Finalização de pedidos).
- Recuperação de senha, até a resposta da PEND-008.

## 8. Histórico de decisões

| Data | Decisão | Decidido por | Justificativa |
|---|---|---|---|
| 2026-12-02 | Analisar Cadastro e Login no mesmo documento | QA + PO | São funcionalidades acopladas: o login depende da conta criada no cadastro |
| 2026-12-02 | Aprovadas as regras RN-001 a RN-016 | PO | Regras validadas sem ajustes. RN-006, RN-011 e RN-016 estão aprovadas, mas os valores dependem de PEND-003, PEND-005 e PEND-007 |
