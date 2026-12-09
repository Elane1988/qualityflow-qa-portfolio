package br.com.qualityflow.support;

import br.com.qualityflow.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** Ponto de entrada para a API REST do WooCommerce ({@code /wp-json/wc/v3}). */
public final class WooApi {

    private static final RequestSpecification SPEC = new RequestSpecBuilder()
            .setBaseUri(Config.urlDaLoja())
            .setBasePath("/wp-json/wc/v3")
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .addFilter(new OAuth1Filter(Config.chaveApi(), Config.segredoApi()))
            .build();

    private WooApi() {
    }

    /**
     * Requisição autenticada. A requisição não é registrada no log de propósito: a query
     * leva a chave de API. Os testes registram só a resposta quando falham.
     */
    public static RequestSpecification api() {
        return given().spec(SPEC);
    }

    /** Cria um cliente para uso exclusivo de um teste (espera HTTP 201) e devolve o ID. */
    public static int criarCliente(String email, String usuario, String senha) {
        return api()
                .body(Map.of("email", email, "username", usuario, "password", senha))
                .post("/customers")
                .then().statusCode(201)
                .extract().path("id");
    }

    /** IDs das contas (qualquer papel) com o e-mail informado. */
    public static List<Integer> idsDeClientesComEmail(String email) {
        return api().queryParam("email", email).queryParam("role", "all")
                .get("/customers").jsonPath().getList("id", Integer.class);
    }

    /** IDs das contas cujo nome de usuário, e-mail ou nome contém o termo. */
    public static List<Integer> idsDeClientesComTermo(String termo) {
        return api().queryParam("search", termo).queryParam("role", "all")
                .get("/customers").jsonPath().getList("id", Integer.class);
    }

    /** Remove um cliente de teste em definitivo (limpeza após o teste). */
    public static void excluirCliente(int id) {
        api().queryParam("force", true)
                .delete("/customers/{id}", id);
    }
}
