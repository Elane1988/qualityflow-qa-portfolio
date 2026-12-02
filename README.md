# QualityFlow QA Portfolio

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
- 🧠 **Claude Code como assistente de QA**, com Skills próprias para cada etapa.

## Ciclo de QA demonstrado

| # | Etapa | Status |
|---|---|---|
| 1 | Análise e entendimento de requisitos | ⏳ |
| 2 | Identificação de regras de negócio | ⏳ |
| 3 | Épicos e histórias de usuário | ⏳ |
| 4 | Refinamento de histórias | ⏳ |
| 5 | Critérios de aceite | ⏳ |
| 6 | Plano de testes | ⏳ |
| 7 | Cenários e casos de teste | ⏳ |
| 8 | Massa de testes | ⏳ |
| 9 | Execução de testes manuais | ⏳ |
| 10 | Registro de evidências | ⏳ |
| 11 | Documentação de defeitos | ⏳ |
| 12 | Reteste e regressão | ⏳ |
| 13 | Testes de API | ⏳ |
| 14 | Validação de dados com SQL | ⏳ |
| 15 | Automação de testes | ⏳ |
| 16 | Integração contínua (GitHub Actions) | ⏳ |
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
| Claude Code | Assistente de QA e desenvolvimento |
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
├── CLAUDE.md                 # Regras de trabalho para o Claude Code
├── .claude/skills/           # Skills de QA (uma por etapa do ciclo)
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

## Uso do Claude Code

O Claude Code atua como assistente de engenharia de qualidade por meio de **Skills**
especializadas (`/qa-discovery`, `/qa-user-story`, `/qa-test-plan`, …), cada uma
responsável por uma etapa do ciclo. As regras do projeto estão em [CLAUDE.md](CLAUDE.md).
