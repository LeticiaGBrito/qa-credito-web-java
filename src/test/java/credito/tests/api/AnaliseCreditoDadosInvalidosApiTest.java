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

import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;

class AnaliseCreditoDadosInvalidosApiTest extends BaseApiTest {

    private static final String ERRO_CAMPOS_OBRIGATORIOS =
            "Idade, renda mensal e valor solicitado são obrigatórios.";

    private static final String ERRO_IDADE =
            "Idade deve ser um número inteiro entre 0 e 120.";

    private static final String ERRO_RENDA_POSITIVA =
            "Renda mensal deve ser maior que zero.";

    private static final String ERRO_VALOR_POSITIVO =
            "Valor solicitado deve ser maior que zero.";

    private static final String ERRO_PRECISAO_RENDA =
            "Renda mensal deve ter no máximo duas casas decimais.";

    private static final String ERRO_PRECISAO_VALOR =
            "Valor solicitado deve ter no máximo duas casas decimais.";

    static Stream<Arguments> cenariosDadosInvalidos() {

        return Stream.of(

                Arguments.of(
                        "CT10 - Idade ausente",
                        null, "3000.00", "10000.00",
                        ERRO_CAMPOS_OBRIGATORIOS
                ),

                Arguments.of(
                        "CT11 - Renda mensal ausente",
                        30, null, "10000.00",
                        ERRO_CAMPOS_OBRIGATORIOS
                ),

                Arguments.of(
                        "CT12 - Valor solicitado ausente",
                        30, "3000.00", null,
                        ERRO_CAMPOS_OBRIGATORIOS
                ),

                Arguments.of(
                        "CT13 - Idade negativa",
                        -1, "3000.00", "10000.00",
                        ERRO_IDADE
                ),

                Arguments.of(
                        "CT14 - Idade acima do maximo",
                        121, "3000.00", "10000.00",
                        ERRO_IDADE
                ),

                Arguments.of(
                        "CT15 - Renda igual a zero",
                        30, "0.00", "10000.00",
                        ERRO_RENDA_POSITIVA
                ),

                Arguments.of(
                        "CT16 - Renda negativa",
                        30, "-100.00", "10000.00",
                        ERRO_RENDA_POSITIVA
                ),

                Arguments.of(
                        "CT17 - Valor solicitado igual a zero",
                        30, "3000.00", "0.00",
                        ERRO_VALOR_POSITIVO
                ),

                Arguments.of(
                        "CT18 - Valor solicitado negativo",
                        30, "3000.00", "-100.00",
                        ERRO_VALOR_POSITIVO
                ),

                Arguments.of(
                        "CT19 - Precisao invalida na renda",
                        30, "3000.001", "10000.00",
                        ERRO_PRECISAO_RENDA
                ),

                Arguments.of(
                        "CT20 - Precisao invalida no valor",
                        30, "3000.00", "10000.001",
                        ERRO_PRECISAO_VALOR
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cenariosDadosInvalidos")
    @DisplayName("Deve rejeitar solicitacoes com dados invalidos")
    void deveRejeitarDadosInvalidos(
            String cenario,
            Integer idade,
            String rendaMensal,
            String valorSolicitado,
            String erroEsperado) {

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
        validarErro(resposta, erroEsperado);
    }

    static Stream<Arguments> cenariosPayloadsInvalidos() {

        return Stream.of(

                Arguments.of(
                        "CT21 - Idade explicitamente nula",
                        """
                        {
                            "idade": null,
                            "rendaMensal": 3000.00,
                            "valorSolicitado": 10000.00
                        }
                        """,
                        ERRO_CAMPOS_OBRIGATORIOS
                ),

                Arguments.of(
                        "CT22 - Idade fracionada",
                        """
                        {
                            "idade": 30.5,
                            "rendaMensal": 3000.00,
                            "valorSolicitado": 10000.00
                        }
                        """,
                        ERRO_IDADE
                ),

                Arguments.of(
                        "CT23 - Renda enviada como texto",
                        """
                        {
                            "idade": 30,
                            "rendaMensal": "3000.00",
                            "valorSolicitado": 10000.00
                        }
                        """,
                        "O campo rendaMensal deve ser numérico."
                ),

                Arguments.of(
                        "CT24 - Valor enviado como booleano",
                        """
                        {
                            "idade": 30,
                            "rendaMensal": 3000.00,
                            "valorSolicitado": true
                        }
                        """,
                        "O campo valorSolicitado deve ser numérico."
                ),

                Arguments.of(
                        "CT25 - JSON malformado",
                        """
                        {
                            "idade": 30,
                            "rendaMensal": 3000.00,
                        """,
                        "JSON inválido."
                ),

                Arguments.of(
                        "CT26 - Estrutura JSON invalida",
                        """
                        [
                            30,
                            3000.00,
                            10000.00
                        ]
                        """,
                        "O corpo da requisição deve ser um objeto JSON."
                ),

                Arguments.of(
                        "COV09 - Corpo da requisicao vazio",
                        "",
                        "O corpo da requisição deve ser um objeto JSON."
                ),

                Arguments.of(
                        "COV10 - Renda enviada como objeto JSON",
                        """
                        {
                            "idade": 30,
                            "rendaMensal": {
                                "valor": 3000.00
                            },
                            "valorSolicitado": 10000.00
                        }
                        """,
                        "O campo rendaMensal deve ser numérico."
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cenariosPayloadsInvalidos")
    @DisplayName("Deve rejeitar payloads invalidos")
    void deveRejeitarPayloadsInvalidos(
            String cenario,
            String payload,
            String erroEsperado) {

        // Arrange
        CreditoApiClient cliente =
                new CreditoApiClient(novaRequisicao());

        // Act
        Response resposta =
                cliente.solicitarAnaliseComPayload(payload);

        // Assert
        validarErro(resposta, erroEsperado);
    }

    private void validarErro(
            Response resposta,
            String erroEsperado) {

        resposta.then()
                .log().ifValidationFails()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("erro", equalTo(erroEsperado));
    }
}