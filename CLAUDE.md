# CLAUDE.md — QualityFlow QA Portfolio

Este arquivo orienta o Claude Code ao trabalhar neste repositório.

## Contexto

Portfólio profissional de QA Engineering que simula o ciclo completo de qualidade
dentro de uma empresa de tecnologia, aplicado a um produto fictício:

**QualityFlow — Plataforma de Gestão de Pedidos de uma Loja Virtual.**

Funcionalidades do produto: cadastro de clientes, login e autenticação, consulta e
pesquisa de produtos, carrinho de compras, finalização de pedidos, consulta,
acompanhamento e cancelamento de pedidos, administração de produtos.

## Forma de trabalho (obrigatória)

1. **Entregas pequenas e guiadas.** Nunca gerar tudo de uma vez. Cada entrega deve ser
   pequena, explicada e validada pela autora antes de avançar.
2. **Explicar o porquê.** Ao produzir um artefato de QA, explicar brevemente a técnica
   ou o raciocínio usado (ex.: partição de equivalência, valor limite, BDD).
3. **Parar em decisões importantes.** Escolhas de escopo, regras de negócio, priorização
   e arquitetura de automação devem ser apresentadas como proposta e aguardar validação.

## Regras de negócio

- **Não inventar regras como se estivessem aprovadas.** Toda regra criada é fictícia e
  deve ter um status explícito: `Proposta`, `Em refinamento` ou `Aprovada`.
- Quando faltar informação, registrar como **pendência de refinamento** e propor
  perguntas objetivas para o PO / negócio.
- Toda decisão deve ser documentada (o que foi decidido, por quem, quando e por quê).

## Padrões de documentação

- Idioma: **português do Brasil**. Termos técnicos consagrados podem ficar em inglês
  (ex.: *smoke test*, *pipeline*, *assert*).
- Formato: Markdown, com tabelas quando ajudarem a leitura.
- Identificadores rastreáveis:

| Artefato | Prefixo | Exemplo |
|---|---|---|
| Regra de negócio | `RN` | `RN-001` |
| Pendência de refinamento | `PEND` | `PEND-001` |
| Épico | `EP` | `EP-01` |
| História de usuário | `US` | `US-001` |
| Critério de aceite | `CA` | `US-001-CA-01` |
| Cenário de teste | `CT` | `CT-001` |
| Caso de teste | `TC` | `TC-001` |
| Defeito | `BUG` | `BUG-001` |

- Manter **rastreabilidade**: RN → US → CA → CT/TC → Evidência → BUG.

## Onde cada artefato vive

| Pasta | Conteúdo |
|---|---|
| `docs/business-requirements/` | Requisitos, regras de negócio, pendências |
| `docs/user-stories/` | Épicos, histórias, critérios de aceite |
| `docs/test-plan/` | Plano de testes |
| `docs/test-cases/` | Cenários e casos de teste, massa de dados |
| `docs/test-evidence/` | Evidências de execução |
| `docs/bug-reports/` | Relatórios de defeitos |
| `docs/test-reports/` | Relatórios e indicadores de qualidade |
| `.claude/skills/` | Skills do Claude Code para cada etapa de QA |

## Stack definida

Java + Maven + JUnit 5 · Playwright for Java (Web) · REST Assured (API) ·
Postman/Insomnia (exploratório) · SQL (validação de dados) · GitHub Actions (CI) ·
Jira (gestão) · Git/GitHub (versionamento).

- **Jira:** projeto `QF` (QualityFlow), site `lane123nibi.atlassian.net`, acessado pelo
  conector da Atlassian. Tipos de item: Epic, História, Tarefa, Erro (bug), Subtask.
  O ID do repositório vai no título do item (ex.: `US-001 - ...`).
- **Não usar Selenium.** A automação Web é feita exclusivamente com Playwright for Java.
- Não adicionar novas ferramentas sem justificar e pedir validação.

## Git

- Commits pequenos, um por entrega, com mensagens em português no padrão
  Conventional Commits (ex.: `docs: adiciona regras de negócio do carrinho`).
- Não fazer commit nem push sem pedido explícito da autora.
