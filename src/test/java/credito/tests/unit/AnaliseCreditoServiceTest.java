package credito.tests.unit;

import credito.AnaliseCreditoService;
import credito.ResultadoAnalise;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class AnaliseCreditoServiceTest {

    private final AnaliseCreditoService service =
            new AnaliseCreditoService();

    private static final String MOTIVO_IDADE =
            "Solicitante deve ter pelo menos 18 anos.";

    private static final String MOTIVO_RENDA =
            "Renda mensal inferior a R$ 2.000,00.";

    private static final String MOTIVO_LIMITE =
            "Valor solicitado superior a cinco vezes a renda mensal.";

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

    static Stream<Arguments> cenariosRegrasNegocio() {

        return Stream.of(

                Arguments.of(
                        "UT01 - Solicitacao valida",
                        30, "3000.00", "10000.00",
                        "APROVADO",
                        List.of()
                ),

                Arguments.of(
                        "UT02 - Limites exatos de aprovacao",
                        18, "2000.00", "10000.00",
                        "APROVADO",
                        List.of()
                ),

                Arguments.of(
                        "UT03 - Idade maxima permitida",
                        120, "3000.00", "10000.00",
                        "APROVADO",
                        List.of()
                ),

                Arguments.of(
                        "UT04 - Idade igual a zero",
                        0, "3000.00", "10000.00",
                        "REPROVADO",
                        List.of(MOTIVO_IDADE)
                ),

                Arguments.of(
                        "UT05 - Menor de idade",
                        17, "3000.00", "10000.00",
                        "REPROVADO",
                        List.of(MOTIVO_IDADE)
                ),

                Arguments.of(
                        "UT06 - Renda abaixo do minimo",
                        30, "1999.99", "5000.00",
                        "REPROVADO",
                        List.of(MOTIVO_RENDA)
                ),

                Arguments.of(
                        "UT07 - Valor acima do limite",
                        30, "3000.00", "15000.01",
                        "REPROVADO",
                        List.of(MOTIVO_LIMITE)
                ),

                Arguments.of(
                        "UT08 - Multiplos motivos de reprovacao",
                        17, "1000.00", "6000.00",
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
    @MethodSource("cenariosRegrasNegocio")
    @DisplayName("Deve aplicar as regras de negocio")
    void deveAplicarRegrasNegocio(
            String cenario,
            Integer idade,
            String rendaMensal,
            String valorSolicitado,
            String statusEsperado,
            List<String> motivosEsperados) {

        // Arrange
        BigDecimal renda =
                new BigDecimal(rendaMensal);

        BigDecimal valor =
                new BigDecimal(valorSolicitado);

        // Act
        ResultadoAnalise resultado =
                service.analisar(idade, renda, valor);

        // Assert
        assertAll(
                () -> assertEquals(
                        statusEsperado,
                        resultado.status()
                ),

                () -> assertEquals(
                        motivosEsperados,
                        resultado.motivos()
                )
        );
    }

    static Stream<Arguments> cenariosDadosInvalidos() {

        return Stream.of(

                Arguments.of(
                        "UT09 - Idade nula",
                        null, "3000.00", "10000.00",
                        ERRO_CAMPOS_OBRIGATORIOS
                ),

                Arguments.of(
                        "UT10 - Renda mensal nula",
                        30, null, "10000.00",
                        ERRO_CAMPOS_OBRIGATORIOS
                ),

                Arguments.of(
                        "UT11 - Valor solicitado nulo",
                        30, "3000.00", null,
                        ERRO_CAMPOS_OBRIGATORIOS
                ),

                Arguments.of(
                        "UT12 - Idade negativa",
                        -1, "3000.00", "10000.00",
                        ERRO_IDADE
                ),

                Arguments.of(
                        "UT13 - Idade acima do maximo",
                        121, "3000.00", "10000.00",
                        ERRO_IDADE
                ),

                Arguments.of(
                        "UT14 - Renda igual a zero",
                        30, "0.00", "10000.00",
                        ERRO_RENDA_POSITIVA
                ),

                Arguments.of(
                        "UT15 - Renda negativa",
                        30, "-100.00", "10000.00",
                        ERRO_RENDA_POSITIVA
                ),

                Arguments.of(
                        "UT16 - Valor solicitado igual a zero",
                        30, "3000.00", "0.00",
                        ERRO_VALOR_POSITIVO
                ),

                Arguments.of(
                        "UT17 - Valor solicitado negativo",
                        30, "3000.00", "-100.00",
                        ERRO_VALOR_POSITIVO
                ),

                Arguments.of(
                        "UT18 - Precisao invalida na renda",
                        30, "3000.001", "10000.00",
                        ERRO_PRECISAO_RENDA
                ),

                Arguments.of(
                        "UT19 - Precisao invalida no valor solicitado",
                        30, "3000.00", "10000.001",
                        ERRO_PRECISAO_VALOR
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cenariosDadosInvalidos")
    @DisplayName("Deve lancar excecao para dados invalidos")
    void deveRejeitarDadosInvalidos(
            String cenario,
            Integer idade,
            String rendaMensal,
            String valorSolicitado,
            String erroEsperado) {

        // Arrange
        BigDecimal renda = converterValor(rendaMensal);

        BigDecimal valor = converterValor(valorSolicitado);

        // Act
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> service.analisar(idade, renda, valor)
        );

        // Assert
        assertEquals(
                erroEsperado,
                excecao.getMessage()
        );
    }

    private BigDecimal converterValor(String valor) {

        return valor == null
                ? null
                : new BigDecimal(valor);
    }
}