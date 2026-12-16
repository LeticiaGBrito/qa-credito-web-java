package credito.tests.contract;

import credito.builders.SolicitacaoCreditoBuilder;
import credito.clients.CreditoApiClient;
import credito.models.SolicitacaoCredito;
import credito.support.BaseApiTest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator
        .matchesJsonSchemaInClasspath;

import static org.hamcrest.Matchers.equalTo;

class ContratoApiTest extends BaseApiTest {

    private static final String SCHEMA_HEALTH =
            "schemas/health-schema.json";

    private static final String SCHEMA_ANALISE =
            "schemas/analise-credito-schema.json";

    private static final String SCHEMA_ERRO =
            "schemas/erro-schema.json";

    @Test
    @DisplayName("CTR01 - Deve validar contrato do endpoint health")
    void deveValidarContratoHealth() {

        // Act
        Response resposta = novaRequisicao()
                .when()
                .get("/health");

        // Assert
        resposta.then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(SCHEMA_HEALTH));
    }

    @Test
    @DisplayName("CTR02 - Deve validar contrato de solicitacao aprovada")
    void deveValidarContratoSolicitacaoAprovada() {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .build();

        CreditoApiClient cliente =
                new CreditoApiClient(novaRequisicao());

        // Act
        Response resposta =
                cliente.solicitarAnalise(solicitacao);

        // Assert
        resposta.then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(SCHEMA_ANALISE))
                .body("status", equalTo("APROVADO"));
    }

    @Test
    @DisplayName("CTR03 - Deve validar contrato de solicitacao reprovada")
    void deveValidarContratoSolicitacaoReprovada() {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comIdade(17)
                        .build();

        CreditoApiClient cliente =
                new CreditoApiClient(novaRequisicao());

        // Act
        Response resposta =
                cliente.solicitarAnalise(solicitacao);

        // Assert
        resposta.then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(SCHEMA_ANALISE))
                .body("status", equalTo("REPROVADO"));
    }

    @Test
    @DisplayName("CTR04 - Deve validar contrato de resposta de erro")
    void deveValidarContratoRespostaErro() {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comIdade(-1)
                        .build();

        CreditoApiClient cliente =
                new CreditoApiClient(novaRequisicao());

        // Act
        Response resposta =
                cliente.solicitarAnalise(solicitacao);

        // Assert
        resposta.then()
                .log().ifValidationFails()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath(SCHEMA_ERRO));
    }
}