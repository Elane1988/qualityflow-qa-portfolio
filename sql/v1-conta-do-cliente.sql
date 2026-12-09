-- =============================================================================
-- QualityFlow - V1 Conta do cliente - Consultas de validação de dados (camada SQL)
--
-- Banco:  MySQL 8.4 da loja local (localhost:3307, base e usuário no environment/.env)
-- Casos:  docs/test-cases/EP-01-conta-do-cliente.md
--
-- Como usar: troque os valores de SET pelos dados da execução e rode o bloco do caso.
-- As mesmas consultas são executadas pela automação (pacote br.com.qualityflow.sql),
-- sempre com parâmetros (PreparedStatement), nunca concatenando texto.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- TC-003 - Conta gravada no banco após o cadastro (US-001-CA-02, RN-011, RN-013)
-- Esperado: exatamente 1 linha; user_login = nome escolhido; papel contém "customer".
-- -----------------------------------------------------------------------------
SET @email = 'cliente.NOVO@qualityflow.test';

SELECT u.ID, u.user_login, u.user_email, m.meta_value AS papel
FROM wp_users u
LEFT JOIN wp_usermeta m ON m.user_id = u.ID AND m.meta_key = 'wp_capabilities'
WHERE u.user_email = @email;

-- -----------------------------------------------------------------------------
-- TC-005 / TC-006 - E-mail já existente não gera segunda conta (RN-009)
-- Esperado: 1 conta com o e-mail do cliente fixo; 0 contas com o usuário da tentativa.
-- -----------------------------------------------------------------------------
SET @email = 'cliente.existente@qualityflow.test';
SET @usuario_tentativa = 'outro.NOVO';

SELECT COUNT(*) AS contas_com_email FROM wp_users WHERE user_email = @email;
SELECT COUNT(*) AS contas_da_tentativa FROM wp_users WHERE user_login = @usuario_tentativa;

-- -----------------------------------------------------------------------------
-- TC-008 - Senha fraca pela API não grava conta (RN-010) [BUG-001 aberto]
-- Esperado: 0. Enquanto o BUG-001 estiver aberto, retorna 1.
-- -----------------------------------------------------------------------------
SET @email = 'api.fraca.NOVO@qualityflow.test';

SELECT COUNT(*) AS contas_com_email FROM wp_users WHERE user_email = @email;

-- -----------------------------------------------------------------------------
-- TC-020 - Senha alterada no banco após a redefinição (US-004-CA-02, RN-006)
-- Rodar antes e depois do TC-019. Esperado: user_pass muda e é um hash
-- (começa com "$"), nunca a senha em texto.
-- -----------------------------------------------------------------------------
SET @email = 'reset.NOVO@qualityflow.test';

SELECT user_pass,
       user_pass LIKE '$%'                    AS parece_hash,
       user_pass = 'Qf#Nova-2026!forte'       AS senha_em_texto
FROM wp_users
WHERE user_email = @email;

-- -----------------------------------------------------------------------------
-- TC-022 - Preparação: "envelhecer" a solicitação de redefinição (RN-007)
-- A chave fica em user_activation_key no formato "horario:hash"; só o horário muda.
-- 86100 s = 23h55min (link ainda válido) | 86700 s = 24h05min (link expirado).
-- -----------------------------------------------------------------------------
SET @email = 'expira.NOVO@qualityflow.test';
SET @idade_em_segundos = 86700;

UPDATE wp_users
SET user_activation_key = CONCAT(
      UNIX_TIMESTAMP() - @idade_em_segundos,
      SUBSTRING(user_activation_key, LOCATE(':', user_activation_key)))
WHERE user_email = @email AND LOCATE(':', user_activation_key) > 0;

-- -----------------------------------------------------------------------------
-- Higiene da massa - contas de teste que sobraram (não deve haver nenhuma além
-- do admin e do cliente fixo depois de uma execução da automação).
-- -----------------------------------------------------------------------------
SELECT ID, user_login, user_email, user_registered
FROM wp_users
WHERE user_email LIKE '%@qualityflow.test'
ORDER BY user_registered DESC;
