package br.com.qualityflow.api;

import br.com.qualityflow.support.BancoDeDados;
import br.com.qualityflow.support.MassaDeTestes;
import br.com.qualityflow.support.WooApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static br.com.qualityflow.support.MassaDeTestes.EMAIL_EXISTENTE;
import static br.com.qualityflow.support.MassaDeTestes.SENHA_FORTE;
import static br.com.qualityflow.support.MassaDeTestes.SENHA_FRACA;
import static br.com.qualityflow.support.WooApi.api;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * US-001 Cadastro de cliente — regras verificadas pela API REST {@code /wc/v3/customers}.
 * Casos de teste em docs/test-cases/EP-01-conta-do-cliente.md.
 */
@Tag("api")
@DisplayName("US-001 - Cadastro de cliente pela API")
class ClientesApiTest {

    /** Clientes criados durante o teste, removidos ao final para não sujar a massa. */
    private final List<Integer> criados = new ArrayList<>();

    @AfterEach
    void limparClientesCriados() {
        criados.forEach(WooApi::excluirCliente);
    }

    @Test
    @Tag("TC-006")
    @Tag("sql")
    @DisplayName("TC-006 - Criação de cliente com e-mail já existente é recusada (RN-009)")
    void recusaEmailJaCadastrado() {
        String novo = MassaDeTestes.novo();

        Response resposta = criarCliente(EMAIL_EXISTENTE, "outro." + novo, SENHA_FORTE);

        resposta.then().log().ifValidationFails()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)))
                .body("code", equalTo("registration-error-email-exists"))
                .body("message", not(emptyOrNullString()));

        // Duas fontes: a API e o banco precisam concordar que existe uma única conta.
        clientesComEmail(EMAIL_EXISTENTE).then().body("$", hasSize(1));
        assertEquals(1, BancoDeDados.contasComEmail(EMAIL_EXISTENTE).size(), "uma única conta no banco");
        assertEquals(List.of(), BancoDeDados.contasComLogin("outro." + novo), "nenhuma conta da tentativa no banco");
    }

    @Test
    @Tag("TC-008")
    @Tag("sql")
    @Tag("defeito-aberto")
    @DisplayName("TC-008 - Criação de cliente com senha fraca é recusada (RN-010) [BUG-001]")
    void recusaSenhaFraca() {
        String novo = MassaDeTestes.novo();
        String email = MassaDeTestes.emailDeTeste("api.fraca", novo);

        Response resposta = criarCliente(email, "api.fraca." + novo, SENHA_FRACA);

        resposta.then().log().ifValidationFails()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));

        clientesComEmail(email).then().body("$", hasSize(0));
        assertEquals(List.of(), BancoDeDados.contasComEmail(email), "nenhuma conta gravada no banco");
    }

    private Response criarCliente(String email, String usuario, String senha) {
        Response resposta = api()
                .body(Map.of("email", email, "username", usuario, "password", senha))
                .post("/customers");
        if (resposta.statusCode() == 201) {
            criados.add(resposta.path("id"));
        }
        return resposta;
    }

    /** Busca por e-mail em todos os papéis (role=all), não só "customer". */
    private static Response clientesComEmail(String email) {
        return api()
                .queryParam("email", email)
                .queryParam("role", "all")
                .get("/customers");
    }
}
