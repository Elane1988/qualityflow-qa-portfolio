# Relatórios de defeitos

| ID | Título | Severidade | Prioridade | Regra | Versão | Status | Jira |
|---|---|---|---|---|---|---|---|
| [BUG-001](BUG-001-servidor-aceita-senha-fraca.md) | Servidor aceita senha fraca no cadastro, na redefinição e na API | Alta | Alta | RN-010 | V1 | ✅ Fechado (corrigido e retestado em 2026-12-09) | [QF-25](https://lane123nibi.atlassian.net/browse/QF-25) |
| [BUG-002](BUG-002-cadastro-aceita-campos-vazios.md) | Cadastro aceita nome de usuário ou senha vazios e gera os valores sozinho | Média | Baixa | RN-013, RN-014 | V1 | Aberto · risco aceito | [QF-26](https://lane123nibi.atlassian.net/browse/QF-26) |
| [BUG-003](BUG-003-login-revela-email-cadastrado.md) | Mensagem de erro do login revela se o e-mail está cadastrado | Média | Média | RN-012 | V1 | Aberto · risco aceito | [QF-27](https://lane123nibi.atlassian.net/browse/QF-27) |
| [BUG-004](BUG-004-recuperacao-revela-email-inexistente.md) | Recuperação de senha responde diferente para e-mail não cadastrado | Média | Média | RN-012 | V1 | Aberto · risco aceito | [QF-28](https://lane123nibi.atlassian.net/browse/QF-28) |

Severidade e prioridade seguem a seção 10 do
[plano de testes](../test-plan/01-plano-de-testes-v1-conta-do-cliente.md): a severidade é
técnica e proposta pela QA; a prioridade é decisão do PO.

**Reteste e regressão (etapa 12):** o PO decidiu corrigir o BUG-001 (severidade alta) e
aceitar o risco dos demais na V1. Resultado em
[Reteste 01](../test-evidence/v1-reteste-01.md).
