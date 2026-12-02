<?php
/**
 * Plugin Name: QualityFlow - E-mails para o Mailpit
 * Description: Ambiente de testes. Envia todos os e-mails da loja para o Mailpit (SMTP local, sem autenticação).
 */

add_action( 'phpmailer_init', function ( $phpmailer ) {
	$phpmailer->isSMTP();
	$phpmailer->Host     = 'mailpit';
	$phpmailer->Port     = 1025;
	$phpmailer->SMTPAuth = false;
	$phpmailer->SMTPAutoTLS = false;
} );
