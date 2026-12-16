package credito.tests.api;

import credito.builders.SolicitacaoCreditoBuilder;
import credito.clients.CreditoApiClient;
import credito.models.SolicitacaoCredito;
import credito.strategies.SerializacaoComNulos;
import credito.support.BaseApiTest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.equalTo;

class SerializacaoApiTest extends BaseApiTest {

    private static final String ERRO_CAMPOS_OBRIGATORIOS =
            "Idade, renda mensal e valor solicitado são obrigatórios.";

    @Test
    @DisplayName("STR03 - Deve rejeitar renda explicitamente nula")
    void deveRejeitarRendaNula() {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comRendaMensal(null)
                        .build();

        CreditoApiClient cliente = new CreditoApiClient(
                novaRequisicao(),
                new SerializacaoComNulos()
        );

        // Act
        Response resposta =
                cliente.solicitarAnalise(solicitacao);

        // Assert
        validarErro(resposta);
    }

    @Test
    @DisplayName("STR04 - Deve rejeitar valor solicitado explicitamente nulo")
    void deveRejeitarValorSolicitadoNulo() {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comValorSolicitado(null)
                        .build();

        CreditoApiClient cliente = new CreditoApiClient(
                novaRequisicao(),
                new SerializacaoComNulos()
        );

        // Act
        Response resposta =
                cliente.solicitarAnalise(solicitacao);

        // Assert
        validarErro(resposta);
    }

    private void validarErro(Response resposta) {

        resposta.then()
                .log().ifValidationFails()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body(
                        "erro",
                        equalTo(ERRO_CAMPOS_OBRIGATORIOS)
                );
    }
}