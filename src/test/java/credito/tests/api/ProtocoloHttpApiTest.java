package credito.tests.api;

import credito.CreditoWebApplication;
import credito.support.BaseApiTest;

import com.google.gson.JsonParser;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.empty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProtocoloHttpApiTest extends BaseApiTest {

    private static final String ENDPOINT_ANALISE =
            "/analises-credito";

    private static final int LIMITE_CORPO = 65_536;

    private static final String PAYLOAD_VALIDO = """
            {
                "idade": 30,
                "rendaMensal": 3000.00,
                "valorSolicitado": 10000.00
            }
            """;

    @Test
    @DisplayName("CT27 - Deve retornar 404 para endpoint inexistente")
    void deveRetornar404ParaEndpointInexistente() {

        // Act
        Response resposta = novaRequisicao()
                .when()
                .get("/endpoint-inexistente");

        // Assert
        validarErro(
                resposta,
                404,
                "Endpoint não encontrado."
        );
    }

    @Test
    @DisplayName("CT28 - Deve rejeitar GET no endpoint de analise")
    void deveRejeitarGetNoEndpointAnalise() {

        // Act
        Response resposta = novaRequisicao()
                .when()
                .get(ENDPOINT_ANALISE);

        // Assert
        validarErro(
                resposta,
                405,
                "Método HTTP não permitido."
        );

        resposta.then()
                .header("Allow", equalTo("POST"));
    }

    @Test
    @DisplayName("CT29 - Deve rejeitar POST no endpoint health")
    void deveRejeitarPostNoEndpointHealth() {

        // Act
        Response resposta = novaRequisicao()
                .when()
                .post("/health");

        // Assert
        validarErro(
                resposta,
                405,
                "Método HTTP não permitido."
        );

        resposta.then()
                .header("Allow", equalTo("GET"));
    }

    @Test
    @DisplayName("CT30 - Deve rejeitar Content-Type incompativel")
    void deveRejeitarContentTypeIncompativel() {

        // Act
        Response resposta = novaRequisicao()
                .contentType(ContentType.TEXT)
                .body(PAYLOAD_VALIDO)
                .when()
                .post(ENDPOINT_ANALISE);

        // Assert
        validarErro(
                resposta,
                415,
                "Utilize Content-Type application/json."
        );
    }

    @Test
    @DisplayName("CT31 - Deve aceitar payload no limite permitido")
    void deveAceitarPayloadNoLimite() {

        // Arrange
        byte[] payload =
                criarPayloadComTamanho(LIMITE_CORPO);

        assertEquals(LIMITE_CORPO, payload.length);

        // Act
        Response resposta = novaRequisicao()
                .body(payload)
                .when()
                .post(ENDPOINT_ANALISE);

        // Assert
        resposta.then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo("APROVADO"))
                .body("motivos", empty());
    }

    @Test
    @DisplayName("CT32 - Deve rejeitar payload acima do limite")
    void deveRejeitarPayloadAcimaDoLimite() {

        // Arrange
        byte[] payload =
                criarPayloadComTamanho(LIMITE_CORPO + 1);

        assertEquals(LIMITE_CORPO + 1, payload.length);

        // Act
        Response resposta = novaRequisicao()
                .body(payload)
                .when()
                .post(ENDPOINT_ANALISE);

        // Assert
        validarErro(
                resposta,
                413,
                "O corpo da requisição excede o limite permitido."
        );
    }

    @ParameterizedTest(name = "Deve rejeitar POST em {0}")
    @ValueSource(strings = {
            "/docs",
            "/openapi.json",
            "/simulador"
    })
    @DisplayName("COV04/COV05/COV06 - Deve rejeitar POST em rotas GET")
    void deveRejeitarPostEmRotasGet(String endpoint) {

        // Act
        Response resposta = novaRequisicao()
                .when()
                .post(endpoint);

        // Assert
        validarErro(
                resposta,
                405,
                "Método HTTP não permitido."
        );

        resposta.then()
                .header("Allow", equalTo("GET"));
    }

    @Test
    @DisplayName("COV07 - Deve rejeitar HEAD sem retornar corpo")
    void deveRejeitarHeadSemRetornarCorpo() {

        // Act
        Response resposta = novaRequisicao()
                .when()
                .head("/health");

        // Assert
        resposta.then()
                .log().ifValidationFails()
                .statusCode(405)
                .header("Allow", equalTo("GET"))
                .header(
                        "Content-Type",
                        equalToIgnoringCase(
                                "application/json; charset=UTF-8"
                        )
                );

        assertEquals(
                0,
                resposta.asByteArray().length,
                "A resposta HEAD não deve possuir corpo."
        );
    }

    @Test
    @DisplayName("COV08 - Deve rejeitar requisicao sem Content-Type")
    void deveRejeitarRequisicaoSemContentType()
            throws IOException, InterruptedException {

        // Arrange
        try (var aplicacao = new CreditoWebApplication(0)) {

            aplicacao.iniciar();

            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

            HttpRequest requisicao = HttpRequest.newBuilder()
                    .uri(
                            URI.create(
                                    aplicacao.endereco()
                                            + ENDPOINT_ANALISE
                            )
                    )
                    .timeout(Duration.ofSeconds(10))
                    .POST(
                            HttpRequest.BodyPublishers.ofString(
                                    PAYLOAD_VALIDO,
                                    StandardCharsets.UTF_8
                            )
                    )
                    .build();

            assertFalse(
                    requisicao.headers()
                            .firstValue("Content-Type")
                            .isPresent(),
                    "A requisição não deve possuir Content-Type."
            );

            // Act
            HttpResponse<String> resposta = cliente.send(
                    requisicao,
                    HttpResponse.BodyHandlers.ofString(
                            StandardCharsets.UTF_8
                    )
            );

            // Assert
            assertEquals(
                    415,
                    resposta.statusCode()
            );

            assertTrue(
                    resposta.headers()
                            .firstValue("Content-Type")
                            .orElse("")
                            .equalsIgnoreCase(
                                    "application/json; charset=UTF-8"
                            ),
                    "O Content-Type da resposta deve ser JSON."
            );

            var corpo = JsonParser
                    .parseString(resposta.body())
                    .getAsJsonObject();

            assertEquals(
                    "Utilize Content-Type application/json.",
                    corpo.get("erro").getAsString()
            );
        }
    }

    private byte[] criarPayloadComTamanho(int tamanhoBytes) {

        int tamanhoOriginal = PAYLOAD_VALIDO
                .getBytes(StandardCharsets.UTF_8)
                .length;

        int quantidadeEspacos =
                tamanhoBytes - tamanhoOriginal;

        String payload = PAYLOAD_VALIDO
                + " ".repeat(quantidadeEspacos);

        return payload.getBytes(StandardCharsets.UTF_8);
    }

    private void validarErro(
            Response resposta,
            int statusEsperado,
            String erroEsperado) {

        resposta.then()
                .log().ifValidationFails()
                .statusCode(statusEsperado)
                .contentType(ContentType.JSON)
                .header(
                        "Content-Type",
                        equalToIgnoringCase(
                                "application/json; charset=UTF-8"
                        )
                )
                .body("erro", equalTo(erroEsperado));
    }
}