# Evidências — V1 Conta do cliente · Reteste e regressão 01

| Campo | Valor |
|---|---|
| Versão do portfólio | V1 |
| Etapa | 12 — Reteste e regressão |
| Casos de teste | [EP-01-conta-do-cliente](../test-cases/EP-01-conta-do-cliente.md) (v1.1) |
| Ambiente | Local (Docker): WordPress 7.1.5 · WooCommerce 11.3.1 · Storefront 4.6.2 · MySQL 8.4.13 · Mailpit 1.34.1 · plugin `qualityflow-politica-de-senha` |
| Navegador | Chromium (Playwright 1.65.2) |
| Data | 2026-12-09 |
| Tipo | Automatizada (JUnit 5 · REST Assured · Playwright · JDBC) e coleção Postman (Newman) |

## 1. Decisões do PO que motivaram esta execução

| Defeito | Severidade | Decisão (2026-12-09) |
|---|---|---|
| [BUG-001](../bug-reports/BUG-001-servidor-aceita-senha-fraca.md) | Alta | **Corrigir.** Regra no servidor: 12+ caracteres com maiúscula, minúscula, número e símbolo |
| [BUG-002](../bug-reports/BUG-002-cadastro-aceita-campos-vazios.md) | Média | Risco aceito na V1 |
| [BUG-003](../bug-reports/BUG-003-login-revela-email-cadastrado.md) | Média | Risco aceito na V1 |
| [BUG-004](../bug-reports/BUG-004-recuperacao-revela-email-inexistente.md) | Média | Risco aceito na V1 |

**Reteste** confirma se o defeito corrigido deixou de acontecer. **Regressão** confirma que
a correção não quebrou o que já funcionava. As duas foram feitas com a suíte automatizada.

## 2. Reteste

### BUG-001 — corrigido

| Ponto de entrada | Teste | Antes (execução 01) | Agora |
|---|---|---|---|
| A. Formulário "Cadastre-se" (sem o bloqueio da tela) | `CadastroFormTest.recusaSenhaFracaNoServidor` | Conta criada e sessão iniciada | ✅ Recusado: "A senha deve ter pelo menos 12 caracteres…"; nenhuma conta |
| B. API `POST /wc/v3/customers` | `ClientesApiTest.recusaSenhaFraca` (TC-008) | HTTP 201, conta criada | ✅ HTTP 400, código `qualityflow_senha_fraca`; 0 contas na API e no banco |
| B. API, pelo Postman | Coleção `qualityflow-api-v1` (Newman) | 2 de 11 verificações falhando | ✅ 10 de 10 verificações aprovadas; limpeza pulada (nada foi criado) |
| C. Nova senha pelo link | `RedefinicaoFormTest.recusaNovaSenhaFraca` (TC-021) | "Sua senha foi redefinida com êxito." | ✅ Redefinição recusada; login com `123456` falha |

**Novo caso, TC-024 (valor limite + tabela de decisão):**

| Senha | Caso | Esperado | Obtido |
|---|---|---|---|
| `Ab1#efghijkl` | 12 caracteres, todas as classes | 201 | ✅ 201 |
| `Ab1#efghijk` | 11 caracteres | 400 | ✅ 400 |
| `ab1#efghijkl` | Sem maiúscula | 400 | ✅ 400 |
| `AB1#EFGHIJKL` | Sem minúscula | 400 | ✅ 400 |
| `Abc#efghijkl` | Sem número | 400 | ✅ 400 |
| `Ab1defghijkl` | Sem símbolo | 400 | ✅ 400 |

Grupo `BUG-001` (`mvnw test -Dtestes.incluir=BUG-001`): **9 de 9 aprovados**.
**Resultado: BUG-001 fechado.**

### BUG-002, BUG-003 e BUG-004 — risco aceito

Perfil `mvnw test -Pdefeitos-abertos`: **4 testes, 4 reprovados**, como esperado para
defeitos que seguem abertos. Os testes continuam prontos para o reteste quando houver
correção.

| Defeito | Teste | Resultado |
|---|---|---|
| BUG-002 | `CadastroFormTest.recusaUsuarioOuSenhaVazios` (TC-004, 2 linhas) | ❌ Continua: conta criada com valores gerados |
| BUG-003 | `LoginLogoutWebTest.erroDeLoginNaoRevelaContas` (TC-013) | ❌ Continua: mensagens diferentes e e-mail repetido |
| BUG-004 | `RecuperacaoDeSenhaWebTest.solicitacaoNaoRevelaContas` (TC-023) | ❌ Continua: "Nome de usuário ou e-mail inválido." para e-mail sem conta |

## 3. Regressão

Execução padrão (`mvnw test`), depois da correção:

| Camada | Classe | Testes | Resultado |
|---|---|---|---|
| API | `ClientesApiTest` (TC-006, TC-008, TC-024) | 8 | ✅ |
| HTTP | `CadastroFormTest` (TC-004 linha 2, TC-007 servidor) | 2 | ✅ |
| HTTP | `LoginFormTest` (TC-011, TC-014) | 4 | ✅ |
| HTTP | `RedefinicaoFormTest` (TC-021, TC-022) | 3 | ✅ |
| SQL | `ContaNoBancoSqlTest` (TC-003, TC-005, TC-020) | 3 | ✅ |
| Web | `CadastroWebTest` (TC-002, TC-007) | 4 | ✅ |
| Web | `LoginLogoutWebTest` (TC-010, TC-016, TC-017) | 5 | ✅ |
| Web | `RecuperacaoDeSenhaWebTest` (TC-018, TC-019) | 3 | ✅ |
| **Total** | | **32** | **✅ 32 aprovados, 0 reprovados** |

Pontos de atenção da regressão:
- Os fluxos que usam a senha forte da massa (cadastro, login, redefinição) continuam
  funcionando com a nova regra.
- Massa: depois das execuções, o banco tem só as contas fixas (admin, gerente da loja de
  exemplo e `cliente.existente`).

## 4. Conclusão

| Critério de aceite | Antes | Agora |
|---|---|---|
| US-001-CA-06 (senha fraca recusada no cadastro/API) | ❌ | ✅ |
| US-004-CA-03 (senha fraca recusada na redefinição) | ❌ | ✅ |
| US-001-CA-03, US-002-CA-04, US-004-CA-05 | ❌ | ❌ Risco aceito pelo PO |

Critérios de aceite atendidos: **17 de 20** (eram 15). Os 3 restantes têm risco aceito e
documentado.
