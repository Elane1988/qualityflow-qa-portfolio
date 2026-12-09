# QualityFlow QA Portfolio

[![Testes](https://github.com/Elane1988/qualityflow-qa-portfolio/actions/workflows/testes.yml/badge.svg)](https://github.com/Elane1988/qualityflow-qa-portfolio/actions/workflows/testes.yml)

Portfólio de **QA Engineering** que mostra o ciclo completo de qualidade de software,
do entendimento da necessidade de negócio até os testes automatizados rodando em
integração contínua, aplicado a um **sistema real de e-commerce: WooCommerce**.

> **QualityFlow** é uma loja virtual fictícia que opera sobre o WooCommerce.
> O sistema testado é real; as decisões de negócio da loja são documentadas como
> regras e passam pelo mesmo fluxo de uma empresa de tecnologia.

> 🚧 Em construção, em versões incrementais. Veja o [roteiro](#roteiro-de-versões).

## Destaques

- 🔎 **Análise de requisitos** de um sistema existente: regras levantadas da documentação
  oficial, das configurações da loja e do comportamento observado.
- 🧾 **Histórias e critérios de aceite** em Gherkin, rastreáveis até os testes e bugs.
- 🗂️ **Gestão no Jira**: épicos, histórias e defeitos.
- 🧪 **Testes manuais** com evidências, **testes de API** e **validação de dados com SQL**.
- 🤖 **Automação** de API (REST Assured) e Web (Playwright for Java), executada no
  **GitHub Actions**.
- 📊 **Relatórios e indicadores** de qualidade por versão.

## Ciclo de QA demonstrado

| # | Etapa | Status (V1) |
|---|---|---|
| 1 | Análise e entendimento de requisitos | ✅ [Requisitos](docs/business-requirements/01-v1-conta-do-cliente.md) |
| 2 | Identificação de regras de negócio | ✅ 16 regras aprovadas |
| 3 | Épicos e histórias de usuário | ✅ [EP-01](docs/user-stories/EP-01-conta-do-cliente.md) · Jira QF-20 a QF-24 |
| 4 | Refinamento de histórias | ✅ 12 pendências decididas pelo PO |
| 5 | Critérios de aceite | ✅ 20 critérios em Gherkin |
| 6 | Plano de testes | ✅ [Plano](docs/test-plan/01-plano-de-testes-v1-conta-do-cliente.md) |
| 7 | Cenários e casos de teste | ✅ [20 cenários e 23 casos](docs/test-cases/EP-01-conta-do-cliente.md) |
| 8 | Massa de testes | ✅ [Massa e script de preparação](docs/test-cases/massa-de-testes-v1.md) |
| 9 | Execução de testes manuais | ✅ 23 casos: 18 aprovados, 5 reprovados |
| 10 | Registro de evidências | ✅ [Execução 01](docs/test-evidence/v1-execucao-01.md) |
| 11 | Documentação de defeitos | ✅ [4 defeitos](docs/bug-reports/README.md) no Jira (QF-25 a QF-28) |
| 12 | Reteste e regressão | ✅ [BUG-001 corrigido e retestado; regressão com 32 testes verdes](docs/test-evidence/v1-reteste-01.md) |
| 13 | Testes de API | ✅ [8 casos automatizados (REST Assured)](automation/README.md) e [coleção Postman](postman/README.md) |
| 14 | Validação de dados com SQL | ✅ [6 casos verificados no MySQL](automation/README.md#por-que-validar-no-banco) e [consultas versionadas](sql/v1-conta-do-cliente.sql) |
| 15 | Automação de testes | ✅ [9 casos Web com Playwright](automation/README.md#rastreabilidade): suíte com 32 testes verdes e 4 de reteste dos bugs com risco aceito |
| 16 | Integração contínua (GitHub Actions) | ✅ [Pipeline](https://github.com/Elane1988/qualityflow-qa-portfolio/actions/workflows/testes.yml) sobe a loja do zero e roda a regressão a cada push ([detalhes](automation/README.md#integração-contínua-github-actions)) |
| 17 | Relatórios e indicadores de qualidade | ⏳ |

## Roteiro de versões

Cada versão passa pelas 17 etapas em um escopo pequeno, e a próxima amplia a cobertura.

| Versão | Escopo | Status |
|---|---|---|
| **V1** | Conta do cliente: cadastro, login, logout e recuperação de senha | 🔄 Em andamento |
| V2 | Catálogo: consulta e pesquisa de produtos, carrinho | ⏳ |
| V3 | Pedidos: finalização, consulta, acompanhamento e cancelamento | ⏳ |
| V4 | Administração de produtos | ⏳ |

## Sistema em teste

| Item | Detalhe |
|---|---|
| Plataforma | WooCommerce (plugin de e-commerce do WordPress) |
| Banco de dados | MySQL |
| Execução | Local, com Docker (os testes nunca rodam contra lojas públicas) |
| Interfaces testadas | Loja (Web), painel administrativo e API REST (`/wp-json/wc/v3`) |

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| WooCommerce + WordPress + MySQL | Sistema em teste |
| Docker | Ambiente local reproduzível |
| Jira | Gestão de histórias, tarefas e bugs |
| Git / GitHub | Versionamento e repositório |
| Java + Maven | Linguagem e build da automação |
| JUnit 5 | Execução dos testes |
| Playwright for Java | Automação Web |
| REST Assured | Automação de API |
| Postman / Insomnia | Testes exploratórios de API |
| SQL | Validação de dados |
| GitHub Actions | Pipeline CI/CD |

## Estrutura do repositório

```
qualityflow-qa-portfolio/
├── README.md
├── environment/              # Ambiente Docker da loja (ver environment/README.md)
└── docs/
    ├── business-requirements/
    ├── user-stories/
    ├── test-plan/
    ├── test-cases/
    ├── test-evidence/
    ├── bug-reports/
    └── test-reports/
```
