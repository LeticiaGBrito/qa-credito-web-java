package credito.tests.api;

import credito.builders.SolicitacaoCreditoBuilder;
import credito.clients.CreditoApiClient;
import credito.models.SolicitacaoCredito;
import credito.support.BaseApiTest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;

class AnaliseCreditoReprovadoApiTest extends BaseApiTest {

    private static final String MOTIVO_IDADE =
            "Solicitante deve ter pelo menos 18 anos.";

    private static final String MOTIVO_RENDA =
            "Renda mensal inferior a R$ 2.000,00.";

    private static final String MOTIVO_LIMITE =
            "Valor solicitado superior a cinco vezes a renda mensal.";

    static Stream<Arguments> cenariosReprovacao() {

        return Stream.of(

                Arguments.of(
                        "CT06 - Menor de idade",
                        17,
                        "3000.00",
                        "10000.00",
                        List.of(MOTIVO_IDADE)
                ),

                Arguments.of(
                        "CT07 - Renda abaixo do minimo",
                        30,
                        "1999.99",
                        "5000.00",
                        List.of(MOTIVO_RENDA)
                ),

                Arguments.of(
                        "CT08 - Credito acima do limite",
                        30,
                        "3000.00",
                        "15000.01",
                        List.of(MOTIVO_LIMITE)
                ),

                Arguments.of(
                        "CT09 - Multiplos motivos de reprovacao",
                        17,
                        "1000.00",
                        "6000.00",
                        List.of(
                                MOTIVO_IDADE,
                                MOTIVO_RENDA,
                                MOTIVO_LIMITE
                        )
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cenariosReprovacao")
    @DisplayName("Deve reprovar solicitacoes por regras de negocio")
    void deveReprovarSolicitacao(
            String cenario,
            Integer idade,
            String rendaMensal,
            String valorSolicitado,
            List<String> motivosEsperados) {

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
                .body("status", equalTo("REPROVADO"))
                .body(
                        "motivos",
                        containsInAnyOrder(
                                motivosEsperados.toArray(String[]::new)
                        )
                );
    }
}