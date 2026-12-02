# QualityFlow QA Portfolio

Portfólio de **QA Engineering** que simula o trabalho de uma QA em uma empresa de
tecnologia, do entendimento da necessidade de negócio até a validação da entrega.

O produto testado é fictício: **QualityFlow**, uma plataforma de gestão de pedidos
de loja virtual.

> 🚧 Projeto em construção, desenvolvido em entregas incrementais.

## O que este portfólio demonstra

| # | Etapa do ciclo de QA | Status |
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

## Produto: QualityFlow

- Cadastro de clientes
- Login e autenticação
- Consulta e pesquisa de produtos
- Carrinho de compras
- Finalização de pedidos
- Consulta, acompanhamento e cancelamento de pedidos
- Administração de produtos

## Tecnologias

| Tecnologia | Utilização |
|---|---|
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
