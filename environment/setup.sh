#!/bin/sh
# Instala e configura a loja QualityFlow (WordPress + WooCommerce).
# Executado pelo serviço wpcli: docker compose run --rm wpcli
# Pode ser executado mais de uma vez sem duplicar dados.
#
# Só configura o que é infraestrutura (idioma, moeda, país, tema, produtos de exemplo).
# Opções que são regras de negócio (contas, checkout como visitante etc.) ficam com o
# padrão do WooCommerce até serem decididas no refinamento.
set -e
export WP_CLI_CACHE_DIR=/tmp/wp-cli-cache
cd /var/www/html

echo ">> Aguardando os arquivos do WordPress e o banco de dados..."
# Conexão testada via PHP: o cliente MariaDB da imagem do WP-CLI não autentica no MySQL 8.4
db_ready() {
  php -r '$h = explode(":", getenv("WORDPRESS_DB_HOST"));
    $c = @mysqli_connect($h[0], getenv("WORDPRESS_DB_USER"), getenv("WORDPRESS_DB_PASSWORD"),
                         getenv("WORDPRESS_DB_NAME"), (int)($h[1] ?? 3306));
    exit($c ? 0 : 1);'
}
until [ -f wp-config.php ] && db_ready; do sleep 3; done

if ! wp core is-installed 2>/dev/null; then
  echo ">> Instalando o WordPress"
  wp core install \
    --url="$WP_URL" \
    --title="QualityFlow" \
    --admin_user="$WP_ADMIN_USER" \
    --admin_password="$WP_ADMIN_PASSWORD" \
    --admin_email="$WP_ADMIN_EMAIL" \
    --skip-email
fi

echo ">> Idioma português do Brasil e fuso horário"
wp language core install pt_BR --activate
wp option update timezone_string "America/Sao_Paulo"

echo ">> Links permanentes (necessários para a API REST em /wp-json)"
wp rewrite structure '/%postname%/' --hard

echo ">> WooCommerce"
wp plugin install woocommerce --activate
wp language plugin install woocommerce pt_BR || true

echo ">> Tema Storefront (tema oficial do WooCommerce)"
wp theme install storefront --activate
wp language theme install storefront pt_BR || true

echo ">> Dados da loja: Brasil, real (R\$)"
wp option update woocommerce_default_country "BR:SP"
wp option update woocommerce_store_address "Av. Paulista, 1000"
wp option update woocommerce_store_city "São Paulo"
wp option update woocommerce_store_postcode "01310-100"
wp option update woocommerce_currency "BRL"
wp option update woocommerce_price_thousand_sep "."
wp option update woocommerce_price_decimal_sep ","
wp option update woocommerce_price_num_decimals "2"
wp option update woocommerce_onboarding_profile '{"skipped":true}' --format=json

echo ">> Loja publicada (o WooCommerce cria lojas novas no modo 'Em breve')"
wp option update woocommerce_coming_soon "no"
wp option update woocommerce_store_pages_only "no"

echo ">> Produtos de exemplo oficiais do WooCommerce"
PRODUCTS=$(wp post list --post_type=product --format=count)
if [ "$PRODUCTS" -eq 0 ]; then
  wp plugin install wordpress-importer --activate
  wp import wp-content/plugins/woocommerce/sample-data/sample_products.xml --authors=create
else
  echo "   já existem $PRODUCTS produtos; importação ignorada"
fi

echo ">> Versões instaladas"
echo "   WordPress:   $(wp core version)"
echo "   WooCommerce: $(wp plugin get woocommerce --field=version)"
echo "   Storefront:  $(wp theme get storefront --field=version)"
echo ">> Loja pronta em $WP_URL"
