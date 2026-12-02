# Massa de testes — V1 Conta do cliente

| Campo | Valor |
|---|---|
| Versão do portfólio | V1 |
| Casos de teste | [EP-01-conta-do-cliente](EP-01-conta-do-cliente.md) |
| Script | [`environment/test-data.sh`](../../environment/test-data.sh) |
| Versão do documento | 1.0 |
| Data | 2026-12-02 |

## 1. Princípios

- **Estado conhecido antes de cada execução.** O script recria a massa fixa e apaga o que
  execuções anteriores criaram. Pode rodar quantas vezes for preciso (idempotente).
- **Massa fixa x massa dinâmica.** A massa fixa é criada pelo script; a dinâmica é criada
  pelo próprio teste, com um texto único (`{novo}`), para que os testes não dependam uns
  dos outros.
- **Testes que alteram dados usam clientes próprios.** Nenhum teste troca a senha do
  cliente fixo.
- **Somente dados fictícios**, no domínio reservado `qualityflow.test`, e só no ambiente
  local. Senhas e chaves ficam no `.env` (fora do Git); o `.env.example` traz valores de
  teste.

## 2. Como preparar

Na pasta `environment/`, com a loja no ar:

```powershell
docker compose run --rm --entrypoint sh wpcli /scripts/test-data.sh
```

O script:
1. Apaga os clientes com e-mail `@qualityflow.test` criados por execuções anteriores.
2. Garante que `nao.existe@qualityflow.test` não existe.
3. Cria ou recria o cliente fixo com a senha conhecida.
4. Cria a chave da API REST dos testes automatizados.
5. Esvazia a caixa do Mailpit.

## 3. Massa fixa (criada pelo script)

| ID | Massa | Valor | Usada em |
|---|---|---|---|
| M-01 | Cliente fixo | Usuário `cliente.existente`, e-mail `cliente.existente@qualityflow.test`, papel *Cliente*, nome "Cliente Existente", senha `TEST_CUSTOMER_PASSWORD` do `.env` | TC-005, TC-006, TC-010, TC-011, TC-013, TC-014, TC-016, TC-017, TC-018, TC-023 |
| M-02 | E-mail inexistente | `nao.existe@qualityflow.test` (garantido como não cadastrado) | TC-013, TC-023 |
| M-03 | Chave da API REST | Descrição "QualityFlow - testes automatizados", leitura e escrita, do administrador. Valores `WC_API_CONSUMER_KEY` e `WC_API_CONSUMER_SECRET` do `.env` | TC-006, TC-008 e a limpeza dos testes de API |
| M-04 | Caixa de e-mail vazia | Mailpit sem mensagens | TC-018 a TC-023 |

## 4. Massa dinâmica (criada pelo teste)

| ID | Massa | Formato | Usada em |
|---|---|---|---|
| M-05 | Cliente novo pela loja | `cliente.{novo}` / `cliente.{novo}@qualityflow.test` | TC-002, TC-003 |
| M-06 | Cadastros incompletos | `vazio{n}.{novo}` | TC-004 |
| M-07 | Cadastros com senha fraca | `fraca{n}.{novo}` | TC-007 |
| M-08 | Clientes pela API | `outro.{novo}`, `api.fraca.{novo}` | TC-006, TC-008 |
| M-09 | Clientes para redefinição | `reset.{novo}`, `fraca.reset.{novo}`, `expira.{novo}` (criados com a senha forte M-10) | TC-019 a TC-022 |

`{novo}` é a data e a hora da execução (ex.: `20261202153000`). Esses clientes são apagados
na próxima execução do script.

## 5. Senhas (partição de equivalência)

Notas conferidas no medidor de força da própria loja em 2026-12-02 (mínimo exigido: **3**).

| ID | Senha | Nota (0 a 4) | Classe | Usada em |
|---|---|---|---|---|
| M-10 | `Qf#Teste-2026!forte` | 4 | Forte (válida) | Cadastro, cliente fixo, login |
| M-11 | `Qf#Nova-2026!forte` | 4 | Forte (válida) | Nova senha na redefinição (TC-019) |
| M-12 | `123456` | 0 | Fraca (inválida) | TC-007, TC-008, TC-021 |
| M-13 | `senha` | 1 | Fraca (inválida) | TC-007 |
| M-14 | `qualityflow` | 0 | Fraca (inválida) | TC-007 |
| M-15 | `SenhaErrada#123` | — | Senha errada para o cliente fixo | TC-013 |

## 6. Acesso à API REST

O ambiente local usa HTTP. Nesse caso, o WooCommerce **recusa a chave enviada como
usuário e senha** (Basic Auth, resposta 401) e exige **OAuth 1.0a**: cada requisição é
assinada com a chave e o segredo. Os testes com REST Assured usam
`auth().oauth(chave, segredo, "", "")`. No Postman, o tipo de autorização é
**OAuth 1.0** com assinatura HMAC-SHA1.

Comportamento verificado em 2026-12-02: Basic Auth → 401; OAuth 1.0a → 200.

## 7. Observações

- A importação dos produtos de exemplo cria o usuário `shopmanager`
  (`info@woocommerce.com`), com papel *Assinante*. Ele não é cliente e o script não o
  altera.
