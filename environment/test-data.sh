#!/bin/sh
# Prepara a massa de testes fixa da V1 (Conta do cliente).
# Executar: docker compose run --rm --entrypoint sh wpcli /scripts/test-data.sh
#
# Deixa a loja num estado conhecido antes de cada execução de testes:
#  - recria o cliente fixo com a senha conhecida;
#  - apaga os clientes criados por execuções anteriores (domínio qualityflow.test);
#  - garante que o e-mail "inexistente" não existe;
#  - cria a chave da API REST usada pelos testes automatizados;
#  - esvazia a caixa do Mailpit.
# Documentação: docs/test-cases/massa-de-testes-v1.md
set -e
export WP_CLI_CACHE_DIR=/tmp/wp-cli-cache
cd /var/www/html

FIXED_LOGIN="cliente.existente"
FIXED_EMAIL="cliente.existente@qualityflow.test"
MISSING_EMAIL="nao.existe@qualityflow.test"
API_KEY_DESCRIPTION="QualityFlow - testes automatizados"

echo ">> Removendo clientes de execuções anteriores (@qualityflow.test)"
for id in $(wp user list --role=customer --field=ID); do
  email=$(wp user get "$id" --field=user_email)
  case "$email" in
    "$FIXED_EMAIL") ;;
    *@qualityflow.test) wp user delete "$id" --yes ;;
  esac
done

echo ">> Garantindo que $MISSING_EMAIL não existe"
if wp user get "$MISSING_EMAIL" >/dev/null 2>&1; then
  wp user delete "$MISSING_EMAIL" --yes
fi

echo ">> Cliente fixo: $FIXED_LOGIN"
if wp user get "$FIXED_LOGIN" >/dev/null 2>&1; then
  wp user update "$FIXED_LOGIN" \
    --user_email="$FIXED_EMAIL" --user_pass="$TEST_CUSTOMER_PASSWORD" \
    --role=customer --first_name=Cliente --last_name=Existente \
    --display_name="Cliente Existente" --skip-email
else
  wp user create "$FIXED_LOGIN" "$FIXED_EMAIL" \
    --role=customer --user_pass="$TEST_CUSTOMER_PASSWORD" \
    --first_name=Cliente --last_name=Existente --display_name="Cliente Existente"
fi

echo ">> Chave da API REST (leitura e escrita, usuário administrador)"
wp eval '
global $wpdb;
$table = $wpdb->prefix . "woocommerce_api_keys";
$key   = getenv("WC_API_CONSUMER_KEY");
$admin = get_user_by("login", getenv("WP_ADMIN_USER"));
$wpdb->delete($table, ["description" => "'"$API_KEY_DESCRIPTION"'"]);
$wpdb->insert($table, [
  "user_id"         => $admin->ID,
  "description"     => "'"$API_KEY_DESCRIPTION"'",
  "permissions"     => "read_write",
  "consumer_key"    => wc_api_hash($key),
  "consumer_secret" => getenv("WC_API_CONSUMER_SECRET"),
  "truncated_key"   => substr($key, -7),
]);
echo "   chave ...", substr($key, -7), " pronta\n";
'

echo ">> Esvaziando a caixa do Mailpit"
php -r '
$ctx = stream_context_create(["http" => ["method" => "DELETE", "ignore_errors" => true]]);
@file_get_contents("http://mailpit:8025/api/v1/messages", false, $ctx);
echo "   ", ($http_response_header[0] ?? "Mailpit indisponível"), "\n";
'

echo ">> Massa de testes pronta"
