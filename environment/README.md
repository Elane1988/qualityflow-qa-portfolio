# Ambiente local — Loja QualityFlow (WooCommerce)

Ambiente Docker com **WordPress + WooCommerce + MySQL**, usado como sistema em teste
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
para o Brasil (R$) e importa os produtos de exemplo oficiais. Pode ser repetido sem
duplicar dados.

## Endereços

| O quê | Endereço |
|---|---|
| Loja | http://localhost:8080 |
| Painel administrativo | http://localhost:8080/wp-admin |
| API REST do WooCommerce | http://localhost:8080/wp-json/wc/v3 |
| MySQL (validações SQL) | `localhost:3307` |

Usuários e senhas de teste: arquivo `.env` (copiado de `.env.example`).

## Comandos do dia a dia

| Ação | Comando |
|---|---|
| Parar a loja (mantém os dados) | `docker compose stop` |
| Iniciar de novo | `docker compose start` |
| Ver logs | `docker compose logs -f wordpress` |
| Apagar tudo e começar do zero | `docker compose down -v` |

## O que é configurado (e o que não é)

O script `setup.sh` configura apenas **infraestrutura**: idioma, moeda, país, tema e
produtos de exemplo. As opções que são **regras de negócio** (criação de conta,
compra como visitante, geração de senha etc.) ficam no padrão do WooCommerce até serem
decididas pelo PO no refinamento de cada versão.
