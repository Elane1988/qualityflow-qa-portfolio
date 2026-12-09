#!/bin/sh
# Instala e configura a loja QualityFlow (WordPress + WooCommerce).
# Executado pelo serviço wpcli: docker compose run --rm wpcli
# Pode ser executado mais de uma vez sem duplicar dados.
#
# Duas partes:
#  1. Infraestrutura (idioma, moeda, país, tema, produtos de exemplo).
#  2. Decisões do PO: opções que são regras de negócio, aprovadas no refinamento e
#     documentadas em docs/business-requirements/. Cada linha cita a RN de origem.
# Opções ainda não decididas ficam com o padrão do WooCommerce.
set -e
export WP_CLI_CACHE_DIR=/tmp/wp-cli-cache

# Versões fixadas (PEND-012): o resultado dos testes não pode mudar sozinho
WOOCOMMERCE_VERSION=11.3.1
STOREFRONT_VERSION=4.6.2
cd /var/www/html

# Instala um tema ou plugin e confere se ficou instalado. Numa loja recém-criada, o
# "wp ... install" às vezes termina com sucesso sem instalar nada (intermitente, visto no
# CI); por isso o resultado é conferido e o comando é repetido até 3 vezes.
# Uso: instalar theme|plugin <slug> [opções do wp ... install]
instalar() {
  tipo="$1"; slug="$2"; shift 2
  for tentativa in 1 2 3; do
    wp "$tipo" install "$slug" "$@" || true
    if wp "$tipo" is-installed "$slug"; then
      return 0
    fi
    echo "   $slug não ficou instalado (tentativa $tentativa); repetindo em 5 s"
    sleep 5
  done
  echo "ERRO: não foi possível instalar $slug"
  exit 1
}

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

echo ">> Tema Storefront (tema oficial do WooCommerce)"
instalar theme storefront --version="$STOREFRONT_VERSION" --activate
wp theme activate storefront
wp language theme install storefront pt_BR || true

echo ">> WooCommerce"
instalar plugin woocommerce --version="$WOOCOMMERCE_VERSION" --activate
wp plugin activate woocommerce
wp language plugin install woocommerce pt_BR || true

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
  instalar plugin wordpress-importer --activate
  wp plugin activate wordpress-importer
  # A importação gera as miniaturas das imagens e passa do limite padrão do PHP (128 MB)
  # numa instalação do zero; por isso roda com limite maior só neste comando.
  php -d memory_limit=512M "$(command -v wp)" import     wp-content/plugins/woocommerce/sample-data/sample_products.xml --authors=create
else
  echo "   já existem $PRODUCTS produtos; importação ignorada"
fi

echo ">> Decisões do PO — V1 Conta do cliente (docs/business-requirements/01-v1-conta-do-cliente.md)"
# RN-011: o visitante pode criar conta na página "Minha conta"
wp option update woocommerce_enable_myaccount_registration "yes"
# RN-013: o cliente escolhe o nome de usuário
wp option update woocommerce_registration_generate_username "no"
# RN-014: o cliente digita a própria senha
wp option update woocommerce_registration_generate_password "no"
# RN-015: política de privacidade publicada e aviso no cadastro
PRIVACY_ID=$(wp option get wp_page_for_privacy_policy)
wp post update "$PRIVACY_ID" --post_title="Política de privacidade" --post_status=publish
wp option update woocommerce_registration_privacy_policy_text   "Seus dados pessoais serão usados para melhorar sua experiência neste site, gerenciar o acesso à sua conta e para outros fins descritos em nossa [privacy_policy]."
# RN-016: títulos das páginas da loja em português (os endereços não mudam)
# Numa instalação do zero o WooCommerce grava na página da loja o modelo "archive-product",
# de tema de blocos, que o Storefront não tem; sem informar um modelo válido, o WordPress
# recusa a edição ("Modelo de página inválido"). "default" é sempre aceito.
renomear_pagina() {
  wp post update "$1" --post_title="$2" --page_template=default
}
renomear_pagina "$(wp option get woocommerce_shop_page_id)" "Loja"
renomear_pagina "$(wp option get woocommerce_cart_page_id)" "Carrinho"
renomear_pagina "$(wp option get woocommerce_checkout_page_id)" "Finalizar compra"
renomear_pagina "$(wp option get woocommerce_myaccount_page_id)" "Minha conta"

echo ">> Versões instaladas"
echo "   WordPress:   $(wp core version)"
echo "   WooCommerce: $(wp plugin get woocommerce --field=version)"
echo "   Storefront:  $(wp theme get storefront --field=version)"
echo ">> Loja pronta em $WP_URL"
echo ">> E-mails de teste (Mailpit) em http://localhost:8025"
