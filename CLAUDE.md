# CLAUDE.md — QualityFlow QA Portfolio

Este arquivo orienta o Claude Code ao trabalhar neste repositório.

## Contexto

Portfólio profissional de QA Engineering que simula o ciclo completo de qualidade
dentro de uma empresa de tecnologia.

- **QualityFlow** é uma loja virtual fictícia (a "empresa").
- O **sistema em teste é real**: a loja roda em **WooCommerce** (WordPress), plataforma
  de e-commerce de código aberto, executada localmente com Docker.
- As configurações da loja (ex.: permitir compra sem conta, como a senha é criada)
  são **decisões de negócio** do PO e viram regras documentadas.

Funcionalidades cobertas ao longo das versões: cadastro de clientes, login e
autenticação, consulta e pesquisa de produtos, carrinho, finalização de pedidos,
consulta, acompanhamento e cancelamento de pedidos, administração de produtos.

## Forma de trabalho (obrigatória)

1. **Entregas pequenas e guiadas.** Nunca gerar tudo de uma vez. Cada entrega deve ser
   pequena, explicada e validada pela autora antes de avançar.
2. **Versões incrementais.** O portfólio evolui em versões (V1, V2…). Cada versão passa
   pelo ciclo completo de QA em um escopo pequeno. O roteiro está no README.
3. **Explicar o porquê.** Ao produzir um artefato de QA, explicar brevemente a técnica
   ou o raciocínio usado (ex.: partição de equivalência, valor limite, BDD).
4. **Parar em decisões importantes.** Escopo, regras de negócio, priorização e
   arquitetura de automação são apresentados como proposta e aguardam validação.

## Regras de negócio de um sistema existente

- Toda regra informa a **origem**:

| Origem | Significado |
|---|---|
| Documentação WooCommerce | Comportamento descrito na documentação oficial |
| Configuração da loja | Definida por uma opção do WooCommerce escolhida pelo PO |
| Comportamento observado | Visto no sistema durante a exploração, sem documentação clara |
| Decisão do PO | Regra de negócio da QualityFlow informada pela autora |

- Status: `Proposta` → `Aprovada` (somente a autora, no papel de PO, aprova).
- **Não inventar regras.** Quando faltar informação, registrar como **pendência de
  refinamento** (`PEND`) com perguntas objetivas.
- Divergência entre documentação e comportamento observado é **candidata a defeito**:
  registrar como pendência até ser confirmada.
- Toda decisão é documentada (o que, quem, quando e por quê).

## Ética e ambiente de testes

- Testar **somente no ambiente local** (Docker). Nunca executar testes contra lojas
  WooCommerce públicas ou de terceiros.
- Chaves da API REST do WooCommerce e senhas ficam em `.env` (fora do Git).
  O repositório guarda apenas um `.env.example`.

## Padrões de documentação

- Idioma: **português do Brasil**. Termos técnicos consagrados podem ficar em inglês.
- Formato: Markdown, com tabelas quando ajudarem a leitura.
- Identificadores rastreáveis (numeração global e sequencial):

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
| `environment/` | Ambiente Docker da loja (WordPress + WooCommerce + MySQL) |
| `.claude/skills/` | Skills do Claude Code para cada etapa de QA |

## Stack definida

WooCommerce + WordPress + MySQL (sistema em teste, via Docker) · Java + Maven + JUnit 5 ·
Playwright for Java (Web) · REST Assured (API) · Postman/Insomnia (exploratório) ·
SQL (validação de dados no MySQL) · GitHub Actions (CI) · Jira (gestão) · Git/GitHub.

- **Jira:** projeto `QF` (QualityFlow), site `lane123nibi.atlassian.net`, acessado pelo
  conector da Atlassian. Tipos de item: Epic, História, Tarefa, Erro (bug), Subtask.
  O ID do repositório vai no título do item (ex.: `US-001 - ...`).
- **Não usar Selenium.** A automação Web é feita exclusivamente com Playwright for Java.
- Não adicionar novas ferramentas sem justificar e pedir validação.

## Git

- Commits pequenos, um por entrega, com mensagens em português no padrão
  Conventional Commits (ex.: `docs: adiciona regras de negócio do carrinho`).
- Não fazer commit nem push sem pedido explícito da autora.
