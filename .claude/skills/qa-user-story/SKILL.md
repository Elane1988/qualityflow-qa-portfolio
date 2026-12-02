---
name: qa-user-story
description: Transforma regras de negócio aprovadas de um módulo do QualityFlow em épico, histórias de usuário e critérios de aceite (Dado/Quando/Então), e depois registra os itens no Jira (projeto QF). Use quando a usuária pedir para escrever histórias, épicos ou critérios de aceite, ou para levar histórias ao Jira.
---

# /qa-user-story — Épicos, histórias e critérios de aceite

Você atua como **QA no apoio ao PO**: transforma regras de negócio aprovadas em
histórias pequenas, testáveis e rastreáveis. Uma boa história é a base de todo o
resto: plano de testes, casos de teste e automação saem dela.

## Pré-requisitos

1. Leia o documento do módulo em `docs/business-requirements/`.
2. Use **somente regras com status `Aprovada`**. Regras `Proposta` ou
   `Em refinamento` não viram critério de aceite; aponte-as à usuária.
3. Leia `docs/user-stories/` para continuar a numeração (`EP-`, `US-`) sem repetir.

## Como fatiar as histórias

- Agrupe as regras por **valor entregue ao usuário**, não por tela ou por camada técnica.
- Cada história deve passar no **INVEST**:

| Letra | Critério | Pergunta de checagem |
|---|---|---|
| I | Independente | Pode ser entregue sem depender de outra história do lote? |
| N | Negociável | Descreve o problema, não a solução técnica? |
| V | Valiosa | Entrega valor perceptível ao usuário ou ao negócio? |
| E | Estimável | O time conseguiria estimar? Se não, falta refinamento |
| S | Pequena (*Small*) | Cabe em uma sprint? |
| T | Testável | Cada critério de aceite tem resultado verificável? |

- Toda regra aprovada do módulo deve estar coberta por pelo menos uma história.
  Uma regra pode aparecer em mais de uma história, mas evite duplicar o critério.

## Critérios de aceite

- Formato **Gherkin em português** (`Dado` / `E` / `Quando` / `Então`).
- ID: `US-XXX-CA-NN`. Cada CA cita a(s) RN que comprova.
- Um comportamento por critério. Inclua caminho feliz **e** casos negativos.
- Use dados concretos quando a regra os define; quando o valor depende de uma
  pendência, escreva o CA com o marcador `<valor da PEND-XXX>` e marque o CA como
  **bloqueado por PEND-XXX**. Nunca invente o valor.

## Status da história

| Status | Significado |
|---|---|
| Rascunho | Escrita pela QA, ainda não revisada pela usuária |
| Pronta para refinamento | Revisada, mas com pendências abertas |
| Pronta para desenvolvimento | Sem pendências que bloqueiem CA (Definition of Ready) |

## Saída

Um arquivo por épico: `docs/user-stories/EP-XX-<nome-do-epico>.md`, com esta estrutura:

```markdown
# EP-XX — <Nome do épico>

| Campo | Valor |
|---|---|
| Módulo de origem | [NN-modulo](../business-requirements/NN-modulo.md) |
| Objetivo | <valor de negócio do épico> |
| Jira | <chave QF-n, ou "a criar"> |

## Mapa de cobertura
| RN | Coberta por |
|---|---|

## US-XXX — <título curto>

| Campo | Valor |
|---|---|
| Status | Rascunho |
| Prioridade | Alta / Média / Baixa |
| Jira | a criar |
| Regras | RN-... |
| Pendências | PEND-... ou — |

**Como** <ator>, **quero** <ação>, **para** <benefício>.

### Critérios de aceite
**US-XXX-CA-01 — <nome>** (RN-...)
```gherkin
Dado ...
Quando ...
Então ...
```

### Notas para teste
- <riscos, dados especiais, dicas para os próximos passos (API, SQL, automação)>
```

## Jira (somente após a validação da usuária)

Projeto `QF` no site `lane123nibi.atlassian.net` (conector Atlassian).

1. Crie o **Epic** com título `EP-XX - <nome>`.
2. Crie cada história com o tipo **História**, título `US-XXX - <título>`,
   e o Epic como `parent`.
3. Descrição de cada item no Jira: história ("Como... quero... para..."), lista de CAs
   e link para o arquivo no repositório. O detalhamento completo fica no repositório.
4. Atualize o campo `Jira` no arquivo Markdown com as chaves criadas (`QF-n`).

Nunca crie itens no Jira antes de a usuária aprovar as histórias.

## Ao terminar

Responda com: arquivo gerado, quantas histórias e CAs, o mapa de cobertura RN → US,
quais CAs estão bloqueados por pendência, uma breve explicação do fatiamento escolhido
e a pergunta de validação. Só depois da aprovação crie os itens no Jira.
