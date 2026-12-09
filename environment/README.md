# Ambiente local — Loja QualityFlow (WooCommerce)

Ambiente Docker com **WordPress + WooCommerce + MySQL + Mailpit**, usado como sistema em teste
do portfólio. Os testes rodam **somente** neste ambiente local.

## Pré-requisitos

- Docker Desktop em execução ("Engine running").

## Subir a loja (primeira vez)

Na pasta `environment/`:

```powershell
Copy-Item .env.example .env
docker compose up -d
docker compose run --rm wpcli
```

O último comando instala o WordPress, o WooCommerce, o tema Storefront, configura a loja
para o Brasil (R$), importa os produtos de exemplo oficiais e aplica as decisões do PO.
Pode ser repetido sem duplicar dados.

## Preparar a massa de testes

Antes de cada execução de testes (manual ou automatizada):

```powershell
docker compose run --rm --entrypoint sh wpcli /scripts/test-data.sh
```

Recria o cliente fixo, apaga clientes de execuções anteriores, cria a chave da API REST
e esvazia o Mailpit. Detalhes em
[`docs/test-cases/massa-de-testes-v1.md`](../docs/test-cases/massa-de-testes-v1.md).

## Versões fixadas

Para que os testes deem sempre o mesmo resultado, todas as versões são fixas:

| Componente | Versão | Onde é definida |
|---|---|---|
| WordPress (PHP 8.3) | 7.1.5 | `docker-compose.yml` |
| WooCommerce | 11.3.1 | `setup.sh` |
| Tema Storefront | 4.6.2 | `setup.sh` |
| MySQL | 8.4.13 | `docker-compose.yml` |
| WP-CLI | 3.0.1 | `docker-compose.yml` |
| Mailpit | 1.34.1 | `docker-compose.yml` |

Atualizar uma versão é uma mudança planejada: altera os arquivos acima e roda a regressão.

## Endereços

| O quê | Endereço |
|---|---|
| Loja | http://localhost:8080 |
| Painel administrativo | http://localhost:8080/wp-admin |
| API REST do WooCommerce | http://localhost:8080/wp-json/wc/v3 |
| MySQL (validações SQL) | `localhost:3307` |
| Mailpit (e-mails de teste: interface e API) | http://localhost:8025 |

Usuários e senhas de teste: arquivo `.env` (copiado de `.env.example`).

## Comandos do dia a dia

| Ação | Comando |
|---|---|
| Parar a loja (mantém os dados) | `docker compose stop` |
| Iniciar de novo | `docker compose start` |
| Ver logs | `docker compose logs -f wordpress` |
| Apagar tudo e começar do zero | `docker compose down -v` |

## O que é configurado (e o que não é)

O script `setup.sh` tem duas partes:

1. **Infraestrutura:** idioma, moeda, país, tema e produtos de exemplo.
2. **Decisões do PO:** opções que são regras de negócio, aprovadas no refinamento.
   Cada linha cita a regra de origem (ex.: `RN-011`), documentada em
   [`docs/business-requirements/`](../docs/business-requirements/).

Opções ainda não decididas ficam no padrão do WooCommerce.

## Plugins da QualityFlow (`mu-plugins/`)

Customizações da loja, carregadas automaticamente pelo WordPress (*must-use plugins*):

| Plugin | Para quê |
|---|---|
| `qualityflow-mailpit.php` | Envia todos os e-mails da loja para o Mailpit |
| `qualityflow-politica-de-senha.php` | Correção do BUG-001: o servidor recusa senha fraca (RN-010) no cadastro, na redefinição e na API |

## E-mails (Mailpit)

A loja não envia e-mails reais. O plugin `mu-plugins/qualityflow-mailpit.php` redireciona
todos os e-mails (cadastro, recuperação de senha) para o **Mailpit**, uma caixa de entrada
local. Eles podem ser lidos na interface web ou pela API (`/api/v1/messages`), usada
pelos testes automatizados.
