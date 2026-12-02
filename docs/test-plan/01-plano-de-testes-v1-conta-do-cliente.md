# 01 — Plano de testes V1: Conta do cliente

## 1. Identificação

| Campo | Valor |
|---|---|
| Versão do portfólio | V1 |
| Módulo | Conta do cliente: cadastro, login, logout e recuperação de senha |
| Sistema em teste | WooCommerce 11.3.1 · WordPress 7.1.5 · Storefront 4.6.2 (ambiente local Docker) |
| Requisitos | [01-v1-conta-do-cliente](../business-requirements/01-v1-conta-do-cliente.md) (v1.0, aprovado) |
| Épico | [EP-01-conta-do-cliente](../user-stories/EP-01-conta-do-cliente.md) · Jira [QF-20](https://lane123nibi.atlassian.net/browse/QF-20) |
| Versão do plano | 1.1 |
| Data | 2026-12-02 |
| Status | Aprovado |

## 2. Objetivo

Verificar se o cliente da QualityFlow consegue criar a conta, entrar, sair e recuperar a
senha conforme as regras RN-001 a RN-016, com foco nos riscos de segurança da conta:
exposição de quais e-mails estão cadastrados, senha fraca aceita e sessão que continua
ativa depois de sair.

## 3. Escopo

**Dentro do escopo**

| História | Jira | Status | CAs |
|---|---|---|---|
| US-001 Cadastro de cliente | QF-21 | Pronta para desenvolvimento | 7 |
| US-002 Login do cliente | QF-22 | Pronta para desenvolvimento | 6 |
| US-003 Logout do cliente | QF-23 | Pronta para desenvolvimento | 2 |
| US-004 Recuperação de senha | QF-24 | Pronta para desenvolvimento | 5 |

Interfaces: loja (Web), API REST `/wp-json/wc/v3/customers`, banco MySQL e caixa de e-mail
local (Mailpit).

**Fora do escopo**
- Os itens da seção 8 do documento de requisitos: edição de dados da conta, endereços,
  exclusão de conta, conta criada no checkout, login social e 2FA.
- Testes de carga e de desempenho.
- Teste de força bruta automatizado: não há bloqueio por decisão do PO (PEND-006, risco
  aceito). Fica só uma verificação exploratória que registra o comportamento.
- Compatibilidade entre navegadores: a V1 roda só no Chromium.

## 4. Estratégia

| Nível / tipo | Como será feito | Por quê |
|---|---|---|
| Teste funcional manual | Primeira execução de todos os 20 CAs, com evidências | Valida o comportamento real antes de automatizar e gera as evidências da V1 |
| Teste exploratório | Sessões curtas, com objetivo definido, usando as "Notas para teste" das histórias | Acha o que os CAs não preveem (caracteres especiais, reuso de link, botão Voltar) |
| Teste de API e HTTP | REST Assured em `/wc/v3/customers` e nos formulários da loja via requisições HTTP (PEND-011); Postman/Insomnia para explorar | Valida as regras no servidor, sem a proteção da tela e sem navegador |
| Validação de dados (SQL) | Consultas no MySQL (`wp_users`, `wp_usermeta`) | Confirma o que a tela não mostra: conta gravada, papel do usuário, senha alterada |
| Teste Web automatizado | Playwright for Java nos fluxos P1 de ponta a ponta | Regressão dos fluxos críticos a cada mudança, no CI |
| Teste de segurança funcional | CAs de mensagem genérica, senha fraca e logout | São os maiores riscos do módulo |

**Técnicas de projeto de teste**
- **Partição de equivalência:** senha fraca x forte; e-mail novo x já cadastrado x inexistente.
- **Valor limite:** duração da sessão (2 e 14 dias) e validade do link (24 horas, testando
  pouco antes e pouco depois).
- **Transição de estado:** visitante → autenticado → desconectado; link de redefinição
  válido → usado ou expirado.
- **Tabela de decisão:** campos obrigatórios preenchidos ou não no cadastro e no login.

**Pirâmide de testes na V1.** Em autenticação, quase tudo acontece em formulários da loja:
a API REST do WooCommerce só cobre o cadastro de clientes. Para equilibrar a pirâmide
(decisão da PEND-011), os CAs P2 de formulário são automatizados com **requisições HTTP**
direto nos formulários (REST Assured, sem navegador), e a automação Web fica restrita aos
fluxos **P1** de ponta a ponta. Nas V2 e V3, a Store API de carrinho e pedidos põe a maior
parte da automação na API.

## 5. Análise de risco

| Risco (documento de requisitos, seção 7) | Prob. | Impacto | Prioridade | Foco de teste |
|---|---|---|---|---|
| Enumeração de usuários no login e na recuperação | Alta | Médio | **P1** | US-002-CA-04, US-004-CA-05 (defeitos esperados) |
| Sessão ativa após o logout | Baixa | Alto | **P1** | US-003-CA-01, CA-02 |
| Senha fraca aceita pela API | Média | Médio | **P1** | US-001-CA-06 |
| Fluxo principal (cadastrar, entrar, recuperar) quebrado | Baixa | Alto | **P1** | US-001-CA-02, US-002-CA-01, US-004-CA-01, CA-02 |
| Link de recuperação válido após o prazo | Baixa | Alto | P2 | US-004-CA-04 |
| Validações de formulário | Média | Baixo | P2 | Campos obrigatórios, e-mail duplicado |
| Dados pessoais sem aviso de privacidade | Baixa (já corrigido) | Médio | P2 | US-001-CA-07 |
| Sem limite de tentativas de login | Média | Alto | Risco aceito | Exploratório apenas (PEND-006) |
| Textos e itens visuais | Baixa | Baixo | P3 | Mostrar senha, títulos das páginas |

## 6. Matriz de cobertura

Camadas: **M** = manual · **A** = API ou HTTP automatizado (REST Assured) · **W** = Web automatizada · **S** = validação SQL

| CA | Descrição | Prioridade | M | A | W | S |
|---|---|---|---|---|---|---|
| US-001-CA-01 | Formulário de cadastro disponível | P2 | ✅ | | | |
| US-001-CA-02 | Cadastro com dados válidos | **P1** | ✅ | | ✅ | ✅ |
| US-001-CA-03 | Campo obrigatório não preenchido | P2 | ✅ | ✅ | | |
| US-001-CA-04 | E-mail já cadastrado | P2 | ✅ | ✅ | | ✅ |
| US-001-CA-05 | Senha fraca no cadastro | **P1** | ✅ | | ✅ | |
| US-001-CA-06 | Senha fraca recusada pela API | **P1** | | ✅ | | ✅ |
| US-001-CA-07 | Aviso de privacidade | P2 | ✅ | | | |
| US-002-CA-01 | Login com credenciais válidas | **P1** | ✅ | | ✅ | |
| US-002-CA-02 | Campos obrigatórios | P2 | ✅ | ✅ | | |
| US-002-CA-03 | Mostrar senha | P3 | ✅ | | | |
| US-002-CA-04 | Mensagem de erro não revela contas | **P1** | ✅ | | ✅ | |
| US-002-CA-05 | Duração da sessão | P2 | ✅ | ✅ | | |
| US-002-CA-06 | Páginas em português | P3 | ✅ | | | |
| US-003-CA-01 | Sair da conta | **P1** | ✅ | | ✅ | |
| US-003-CA-02 | Área do cliente bloqueada após sair | **P1** | ✅ | | ✅ | |
| US-004-CA-01 | Solicitar redefinição | **P1** | ✅ | | ✅ | |
| US-004-CA-02 | Definir nova senha pelo link | **P1** | ✅ | | ✅ | ✅ |
| US-004-CA-03 | Nova senha fraca | P2 | ✅ | ✅ | | |
| US-004-CA-04 | Link expirado | P2 | ✅ | ✅ | | ✅ |
| US-004-CA-05 | Resposta não revela contas | **P1** | ✅ | | ✅ | |
| **Total** | | P1: 10 · P2: 8 · P3: 2 | **19** | **7** | **9** | **5** |

US-001-CA-06 não tem execução manual pela tela: o próprio CA é de API. A primeira execução
dele é exploratória, no Postman.

Cobertura de automação planejada: 16 dos 20 CAs (80%). Ficam só na regressão manual
US-001-CA-01, US-001-CA-07, US-002-CA-03 e US-002-CA-06 (itens visuais e de texto).

## 7. Ambiente e ferramentas

| Item | Detalhe |
|---|---|
| Loja | http://localhost:8080 (Docker, `environment/`) |
| API REST | `/wp-json/wc/v3`, autenticada por chave de API de administrador (fica no `.env`) |
| Banco | MySQL 8.4 em `localhost:3307` |
| E-mails | Mailpit em http://localhost:8025 (interface e API `/api/v1/messages`) |
| Navegador | Chromium (Playwright) |
| Automação | Java 21 (LTS) · Maven · JUnit 5 · REST Assured · Playwright for Java |
| Exploração de API | Postman ou Insomnia |
| Gestão | Jira, projeto QF (histórias e defeitos do tipo Erro) |
| CI | GitHub Actions: sobe o ambiente Docker e roda API + Web |

## 8. Massa de testes (visão geral)

O detalhe fica na etapa de massa de testes.

| Massa | Uso | Como é criada |
|---|---|---|
| Cliente existente (e-mail e nome de usuário conhecidos) | Login, logout, recuperação, e-mail duplicado | Antes da execução, pela API ou pelo WP-CLI |
| E-mail e nome de usuário novos a cada execução | Cadastro | Gerados com data e hora, para a automação não colidir |
| E-mail inexistente (`nao.existe@qualityflow.test`) | Mensagens genéricas | Fixo, nunca cadastrado |
| Senhas fracas (`123456`, `senha`, `qualityflow`) e fortes | Partição de equivalência da senha | Lista fixa |
| Pedido de redefinição "envelhecido" | Link expirado | Alteração do horário da chave via SQL |

Toda a massa usa o domínio `qualityflow.test`, reservado para testes, e só existe no ambiente
local.

## 9. Critérios de entrada, saída e suspensão

**Entrada**
- Ambiente no ar e `setup.sh` executado sem erro, com as decisões do PO aplicadas.
- Mailpit recebendo os e-mails da loja.
- Histórias em *Pronta para desenvolvimento* (atendido).
- Casos de teste e massa aprovados.

**Saída (a V1 é considerada testada quando)**
- 100% dos CAs P1 e P2 executados, e os P3 executados ou justificados.
- Todo defeito encontrado está registrado no Jira, com evidência.
- Nenhum defeito de severidade **Crítica** aberto. Defeitos **Altos** abertos só com decisão
  do PO registrada.
- Automação dos CAs P1 (Web) e dos CAs de API rodando no GitHub Actions.
- Relatório da V1 publicado.

**Suspensão**
- O ambiente não sobe, ou o login do cliente não funciona: bloqueia mais da metade dos CAs.
- O Mailpit não recebe e-mails: suspende a US-004.
- Retomada: o problema é corrigido e o smoke (US-002-CA-01) passa.

## 10. Classificação de defeitos

| Severidade | Definição | Exemplo no módulo |
|---|---|---|
| Crítica | Impede um fluxo principal ou expõe a conta a terceiros | Sessão continua ativa após sair |
| Alta | Fere uma regra de segurança ou de negócio, mas há contorno | Senha fraca aceita pela API |
| Média | Fere uma regra sem risco direto à conta | Mensagem revela que o e-mail existe |
| Baixa | Texto, visual ou usabilidade | Título de página em inglês |

**Prioridade** (urgência da correção, no campo Prioridade do Jira): Alta, Média ou Baixa,
definida pelo PO. A severidade é técnica; a prioridade é de negócio.

## 11. Indicadores de qualidade

| Indicador | Cálculo |
|---|---|
| Execução | CAs executados ÷ CAs planejados |
| Aprovação | CAs aprovados ÷ CAs executados |
| Defeitos por severidade | Contagem por Crítica / Alta / Média / Baixa |
| Defeitos por história | Onde o risco se concretizou |
| Sucesso do reteste | Defeitos que passaram no reteste ÷ defeitos retestados |
| Cobertura de automação | CAs automatizados (A ou W) ÷ total de CAs |
| Tempo da pipeline | Duração da execução no GitHub Actions |

## 12. Entregáveis e sequência

| # | Etapa | Entregável |
|---|---|---|
| 1 | Cenários e casos de teste | `docs/test-cases/` (CT e TC rastreados aos CAs) |
| 2 | Massa de testes | Massa documentada e script de criação |
| 3 | Execução manual | Resultado por TC e evidências em `docs/test-evidence/` |
| 4 | Defeitos | `docs/bug-reports/` e itens do tipo Erro no Jira |
| 5 | Testes de API | Coleção Postman e testes REST Assured |
| 6 | Validação SQL | Consultas versionadas |
| 7 | Automação Web | Testes Playwright dos CAs P1 |
| 8 | Integração contínua | Workflow do GitHub Actions |
| 9 | Reteste e regressão | Resultado após correções ou decisões do PO |
| 10 | Relatório | `docs/test-reports/` com os indicadores da seção 11 |

## 13. Riscos do projeto de testes

| Risco | Efeito | Mitigação |
|---|---|---|
| `setup.sh` instala sempre a versão mais recente do WooCommerce e a imagem do WordPress não tem versão fixa | Os testes mudam de resultado sem mudança no projeto | Versões fixadas (PEND-012) |
| Projeto dentro do OneDrive | A sincronização pode travar arquivos do build (`target/`) | Ignorar `target/` na sincronização, ou mover o projeto para fora do OneDrive |
| Testes dependentes de tempo (sessão, link de 24 h) | Testes lentos ou instáveis | Manipular horários via SQL e ler a expiração no cookie, sem esperar o tempo real |
| Ambiente Docker no GitHub Actions | Pipeline lenta | Subir só os serviços necessários e reaproveitar as imagens |
| Defeitos da plataforma (não da QualityFlow) | Correção fora do alcance do time | Registrar como defeito com a decisão do PO: corrigir via configuração ou plugin, ou aceitar o risco |

## 14. Pendências do plano

| ID | Tipo | Lacuna | Pergunta ao PO / time | Opções | Impacto nos testes |
|---|---|---|---|---|---|
| PEND-011 | Arquitetura de automação | Os formulários da loja (cadastro, login, recuperação) só são testados pelo navegador, o que deixa a pirâmide pesada em Web | Automatizar parte dos CAs de formulário com requisições HTTP direto (REST Assured), sem navegador? | a) Sim: os CAs P2 de formulário vão para "A" · b) Não: P2 ficam só na regressão manual — **Resolvida: a** | Mais automação, mais rápida, sem ferramenta nova |
| PEND-012 | Ambiente | As versões do WooCommerce e da imagem do WordPress não estão fixas | Fixar WooCommerce 11.3.1 e a imagem do WordPress na versão atual? | a) Fixar · b) Sempre a mais recente — **Resolvida: a** | Resultados reproduzíveis no CI |

## 15. Histórico de decisões

| Data | Decisão | Decidido por | Justificativa |
|---|---|---|---|
| 2026-12-02 | Prioridade dos CAs pelo risco do documento de requisitos (seção 7) | QA | Teste baseado em risco |
| 2026-12-02 | Automação Web restrita aos CAs P1 | QA | Limitar a parte Web da pirâmide |
| 2026-12-02 | Somente Chromium na V1 | QA | Compatibilidade entre navegadores está fora do escopo |
| 2026-12-02 | Plano de testes da V1 aprovado (v1.0) | Autora (PO) | Escopo, prioridades e matriz de cobertura validados |
| 2026-12-02 | PEND-011: CAs P2 de formulário automatizados por requisições HTTP (REST Assured) | Autora (PO) | Pirâmide mais equilibrada, testes mais rápidos, sem ferramenta nova |
| 2026-12-02 | PEND-012: fixar as versões do WooCommerce (11.3.1) e da imagem do WordPress | Autora (PO) | Resultados reproduzíveis no CI |
