# Coleção Postman — API de clientes (V1)

Coleção para **explorar** a API REST do WooCommerce na loja local, com os cenários de API da
V1 já com verificações automáticas. A automação de regressão fica em
[automation/](../automation/README.md) (REST Assured); a coleção serve para exploração
manual e demonstração.

> Use somente no ambiente local (Docker). Nunca aponte para lojas de terceiros.

## Arquivos

| Arquivo | Conteúdo |
|---|---|
| `qualityflow-api-v1.postman_collection.json` | Requisições, autenticação OAuth 1.0 e testes |
| `qualityflow-local.example.postman_environment.json` | Modelo do ambiente, **sem** chaves |

## Como usar

1. Subir o ambiente e preparar a massa (ver [environment/README.md](../environment/README.md)).
2. No Postman, **Import** dos dois arquivos.
3. No ambiente "QualityFlow - local", preencher `consumerKey` e `consumerSecret` com os
   valores de `WC_API_CONSUMER_KEY` e `WC_API_CONSUMER_SECRET` do `environment/.env`.
   Preencha no **valor atual** (*current value*), que fica só na sua máquina.
4. Selecionar o ambiente e rodar a coleção (**Run collection**) ou uma pasta.

Se exportar o ambiente preenchido, salve como `*.local.postman_environment.json`: esse
padrão está no `.gitignore`.

## Autenticação

Em HTTP, a API do WooCommerce exige **OAuth 1.0a** (HMAC-SHA1); a autenticação Basic é
recusada com 401. A coleção já vem configurada (aba *Authorization* da coleção), com os
parâmetros na query e a chave vinda do ambiente.

## Conteúdo

| Pasta | Requisições | Rastreabilidade | Situação esperada |
|---|---|---|---|
| 00 - Exploração | Listar clientes, buscar por e-mail | Massa M-01 | ✅ Passa |
| TC-006 - E-mail já cadastrado | Criar com e-mail existente, conferir conta única | US-001-CA-04 · RN-009 | ✅ Passa |
| TC-008 - Senha fraca | Criar com senha `123456`, conferir que nada foi criado | US-001-CA-06 · RN-010 | ✅ Passa desde a correção do [BUG-001](../docs/bug-reports/BUG-001-servidor-aceita-senha-fraca.md) (HTTP 400) |
| 99 - Limpeza | Excluir a conta criada por um defeito | — | Pulada se nada foi criado |

A variável `{{novo}}` gera um sufixo único (data e hora) por execução, como na
[massa de testes](../docs/test-cases/massa-de-testes-v1.md).

## Pela linha de comando (opcional)

Com o [Newman](https://www.npmjs.com/package/newman), o executor de linha de comando do
Postman:

```powershell
npx newman run postman/qualityflow-api-v1.postman_collection.json `
  -e postman/qualityflow-local.example.postman_environment.json `
  --env-var consumerKey=<chave> --env-var consumerSecret=<segredo>
```
