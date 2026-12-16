package credito.tests.integration;

import credito.builders.SolicitacaoCreditoBuilder;
import credito.clients.CreditoApiClient;
import credito.models.SolicitacaoCredito;
import credito.support.BaseWebTest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import credito.config.ConfiguracaoApi;

class AnaliseCreditoIntegracaoTest extends BaseWebTest {

    private static final String MOTIVO_IDADE =
            "Solicitante deve ter pelo menos 18 anos.";

    private static final String MOTIVO_RENDA =
            "Renda mensal inferior a R$ 2.000,00.";

    private static final String MOTIVO_LIMITE =
            "Valor solicitado superior a cinco vezes a renda mensal.";

    static Stream<Arguments> cenariosIntegracao() {

        return Stream.of(

                Arguments.of(
                        "INT01 - Solicitacao valida",
                        30,
                        "3000.00",
                        "10000.00",
                        "APROVADO",
                        List.of()
                ),

                Arguments.of(
                        "INT02 - Limites exatos de aprovacao",
                        18,
                        "2000.00",
                        "10000.00",
                        "APROVADO",
                        List.of()
                ),

                Arguments.of(
                        "INT03 - Reprovacao por idade",
                        17,
                        "3000.00",
                        "10000.00",
                        "REPROVADO",
                        List.of(MOTIVO_IDADE)
                ),

                Arguments.of(
                        "INT04 - Reprovacao por renda",
                        30,
                        "1999.99",
                        "5000.00",
                        "REPROVADO",
                        List.of(MOTIVO_RENDA)
                ),

                Arguments.of(
                        "INT05 - Reprovacao por limite",
                        30,
                        "3000.00",
                        "15000.01",
                        "REPROVADO",
                        List.of(MOTIVO_LIMITE)
                ),

                Arguments.of(
                        "INT06 - Multiplos motivos de reprovacao",
                        17,
                        "1000.00",
                        "6000.00",
                        "REPROVADO",
                        List.of(
                                MOTIVO_IDADE,
                                MOTIVO_RENDA,
                                MOTIVO_LIMITE
                        )
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cenariosIntegracao")
    @DisplayName("Deve validar consistencia entre Web e API")
    void deveValidarConsistenciaWebApi(
            String cenario,
            Integer idade,
            String rendaMensal,
            String valorSolicitado,
            String statusEsperado,
            List<String> motivosEsperados) {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comIdade(idade)
                        .comRendaMensal(rendaMensal)
                        .comValorSolicitado(valorSolicitado)
                        .build();

        RequestSpecification especificacao =
                ConfiguracaoApi.criarEspecificacao(
                        obterEnderecoBase()
                );

        CreditoApiClient cliente =
                new CreditoApiClient(especificacao);

        // Act - API
        Response respostaApi =
                cliente.solicitarAnalise(solicitacao);

        respostaApi.then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo(statusEsperado))
                .body("motivos", equalTo(motivosEsperados));

        String statusApi =
                respostaApi.jsonPath().getString("status");

        List<String> motivosApi =
                respostaApi.jsonPath()
                        .getList("motivos", String.class);

        // Act - WEB
        creditoPage.preencherSolicitacao(
                solicitacao.getIdade().toString(),
                solicitacao.getRendaMensal().toPlainString(),
                solicitacao.getValorSolicitado().toPlainString()
        );

        creditoPage.analisar();

        String statusWeb = creditoPage.obterStatus();

        List<String> motivosWeb = creditoPage.obterMotivos();

        String tituloEsperado = "APROVADO".equals(statusEsperado)
                ? "Solicitação aprovada"
                : "Solicitação reprovada";

        // Assert
        assertAll(
                "Validacao integrada Web e API",

                () -> assertEquals(
                        statusEsperado,
                        statusWeb,
                        "Status Web diferente do esperado"
                ),

                () -> assertEquals(
                        motivosEsperados,
                        motivosWeb,
                        "Motivos Web diferentes do esperado"
                ),

                () -> assertEquals(
                        tituloEsperado,
                        creditoPage.obterTituloResultado(),
                        "Titulo Web diferente do esperado"
                ),

                () -> assertEquals(
                        statusApi,
                        statusWeb,
                        "Divergencia de status entre Web e API"
                ),

                () -> assertEquals(
                        motivosApi,
                        motivosWeb,
                        "Divergencia de motivos entre Web e API"
                )
        );
    }
}