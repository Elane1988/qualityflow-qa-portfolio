<?php
/**
 * Plugin Name: QualityFlow - Política de senha no servidor
 * Description: Correção do BUG-001 (RN-010). Recusa senha fraca no cadastro, na redefinição de senha e na API REST de clientes.
 *
 * Regra aprovada pela PO em 2026-12-09 (opção A): no mínimo 12 caracteres, com letra
 * maiúscula, letra minúscula, número e símbolo. É a mesma orientação que a loja já mostra
 * ao cliente abaixo do medidor de força.
 *
 * O medidor do navegador continua ativo; esta regra garante que a política valha também
 * quando a requisição chega ao servidor sem passar pela tela.
 */

const QUALITYFLOW_SENHA_TAMANHO_MINIMO = 12;
const QUALITYFLOW_SENHA_MENSAGEM = 'A senha deve ter pelo menos 12 caracteres, com letras maiúsculas e minúsculas, números e símbolos.';

/** True quando a senha atende à RN-010. */
function qualityflow_senha_forte( $senha ) {
	$senha = (string) $senha;
	return mb_strlen( $senha ) >= QUALITYFLOW_SENHA_TAMANHO_MINIMO
		&& preg_match( '/\p{Lu}/u', $senha )
		&& preg_match( '/\p{Ll}/u', $senha )
		&& preg_match( '/\p{N}/u', $senha )
		&& preg_match( '/[^\p{L}\p{N}]/u', $senha );
}

/**
 * Ponto de entrada 1: formulário "Cadastre-se" (Minha conta).
 * Senha vazia não é tratada aqui: é o BUG-002, risco aceito pela PO.
 */
add_filter( 'woocommerce_process_registration_errors', function ( $erros, $usuario, $senha, $email ) {
	if ( '' !== (string) $senha && ! qualityflow_senha_forte( $senha ) ) {
		$erros->add( 'qualityflow_senha_fraca', QUALITYFLOW_SENHA_MENSAGEM );
	}
	return $erros;
}, 10, 4 );

/**
 * Ponto de entrada 2: formulário de nova senha (link de redefinição).
 * password_1 é o campo do WooCommerce; pass1 é o do wp-login.php.
 */
add_action( 'validate_password_reset', function ( $erros ) {
	$senha = isset( $_POST['password_1'] ) ? wp_unslash( $_POST['password_1'] )
		: ( isset( $_POST['pass1'] ) ? wp_unslash( $_POST['pass1'] ) : '' );
	if ( '' !== $senha && ! qualityflow_senha_forte( $senha ) ) {
		$erros->add( 'qualityflow_senha_fraca', QUALITYFLOW_SENHA_MENSAGEM );
	}
} );

/**
 * Ponto de entrada 3: API REST de clientes (criar e atualizar), em todas as versões
 * (/wc/v1, /wc/v2, /wc/v3). Responde HTTP 400 antes de qualquer gravação.
 */
add_filter( 'rest_pre_dispatch', function ( $resultado, $servidor, $requisicao ) {
	$rota_de_clientes = preg_match( '#^/wc/v[123]/customers(/\d+)?$#', $requisicao->get_route() );
	$grava_dados      = in_array( $requisicao->get_method(), array( 'POST', 'PUT', 'PATCH' ), true );
	$senha            = $requisicao->get_param( 'password' );

	if ( null === $resultado && $rota_de_clientes && $grava_dados
		&& is_string( $senha ) && '' !== $senha && ! qualityflow_senha_forte( $senha ) ) {
		return new WP_Error( 'qualityflow_senha_fraca', QUALITYFLOW_SENHA_MENSAGEM, array( 'status' => 400 ) );
	}
	return $resultado;
}, 10, 3 );
