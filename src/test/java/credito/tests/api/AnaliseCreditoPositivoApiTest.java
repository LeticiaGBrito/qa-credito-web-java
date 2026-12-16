package credito.tests.api;

import credito.builders.SolicitacaoCreditoBuilder;
import credito.clients.CreditoApiClient;
import credito.models.SolicitacaoCredito;
import credito.support.BaseApiTest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;

class AnaliseCreditoPositivoApiTest extends BaseApiTest {

    @ParameterizedTest(name = "{0}")
    @DisplayName("Deve aprovar solicitacoes validas de credito")
    @CsvSource(
            delimiter = ';',
            value = {
                    "CT01 - Solicitacao valida; 30; 3000.00; 10000.00",
                    "CT02 - Idade minima; 18; 3000.00; 10000.00",
                    "CT03 - Renda minima; 30; 2000.00; 5000.00",
                    "CT04 - Valor maximo permitido; 30; 3000.00; 15000.00",
                    "CT05 - Limites de aprovacao; 18; 2000.00; 10000.00"
            }
    )
    void deveAprovarSolicitacao(
            String cenario,
            Integer idade,
            String rendaMensal,
            String valorSolicitado) {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comIdade(idade)
                        .comRendaMensal(rendaMensal)
                        .comValorSolicitado(valorSolicitado)
                        .build();

        CreditoApiClient cliente =
                new CreditoApiClient(novaRequisicao());

        // Act
        Response resposta =
                cliente.solicitarAnalise(solicitacao);

        // Assert
        resposta.then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo("APROVADO"))
                .body("motivos", empty());
    }
}