package credito.tests.unit;

import credito.builders.SolicitacaoCreditoBuilder;
import credito.models.SolicitacaoCredito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SolicitacaoCreditoBuilderTest {

    @Test
    @DisplayName("CT01 - Deve construir solicitacao com valores padrao")
    void deveConstruirComValoresPadrao() {

        // Arrange
        SolicitacaoCreditoBuilder builder =
                new SolicitacaoCreditoBuilder();

        // Act
        SolicitacaoCredito solicitacao = builder.build();

        // Assert
        assertAll(
                () -> assertEquals(30, solicitacao.getIdade()),
                () -> assertEquals(
                        new BigDecimal("3000.00"),
                        solicitacao.getRendaMensal()
                ),
                () -> assertEquals(
                        new BigDecimal("10000.00"),
                        solicitacao.getValorSolicitado()
                )
        );
    }

    @Test
    @DisplayName("CT02 - Deve construir solicitacao com valores personalizados")
    void deveConstruirComValoresPersonalizados() {

        // Arrange e Act
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comIdade(45)
                        .comRendaMensal("5000.00")
                        .comValorSolicitado("20000.00")
                        .build();

        // Assert
        assertAll(
                () -> assertEquals(45, solicitacao.getIdade()),
                () -> assertEquals(
                        new BigDecimal("5000.00"),
                        solicitacao.getRendaMensal()
                ),
                () -> assertEquals(
                        new BigDecimal("20000.00"),
                        solicitacao.getValorSolicitado()
                )
        );
    }

    @Test
    @DisplayName("CT03 - Deve preservar valores padrao ao alterar somente a idade")
    void devePreservarValoresPadrao() {

        // Arrange e Act
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comIdade(17)
                        .build();

        // Assert
        assertAll(
                () -> assertEquals(17, solicitacao.getIdade()),
                () -> assertEquals(
                        new BigDecimal("3000.00"),
                        solicitacao.getRendaMensal()
                ),
                () -> assertEquals(
                        new BigDecimal("10000.00"),
                        solicitacao.getValorSolicitado()
                )
        );
    }

    @Test
    @DisplayName("CT04 - Deve permitir a construcao com valores nulos")
    void devePermitirValoresNulos() {

        // Arrange e Act
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comIdade(null)
                        .comRendaMensal(null)
                        .comValorSolicitado(null)
                        .build();

        // Assert
        assertAll(
                () -> assertNull(solicitacao.getIdade()),
                () -> assertNull(solicitacao.getRendaMensal()),
                () -> assertNull(solicitacao.getValorSolicitado())
        );
    }

    @Test
    @DisplayName("CT05 - Deve preservar o objeto construido anteriormente")
    void devePreservarImutabilidadeDoObjeto() {

        // Arrange
        SolicitacaoCreditoBuilder builder =
                new SolicitacaoCreditoBuilder();

        SolicitacaoCredito primeiraSolicitacao =
                builder.build();

        // Act
        SolicitacaoCredito segundaSolicitacao =
                builder.comIdade(50)
                        .comRendaMensal("8000.00")
                        .comValorSolicitado("30000.00")
                        .build();

        // Assert
        assertAll(
                () -> assertNotSame(
                        primeiraSolicitacao,
                        segundaSolicitacao
                ),

                () -> assertEquals(
                        30, primeiraSolicitacao.getIdade()
                ),
                () -> assertEquals(
                        new BigDecimal("3000.00"),
                        primeiraSolicitacao.getRendaMensal()
                ),
                () -> assertEquals(
                        new BigDecimal("10000.00"),
                        primeiraSolicitacao.getValorSolicitado()
                ),

                () -> assertEquals(
                        50, segundaSolicitacao.getIdade()
                ),
                () -> assertEquals(
                        new BigDecimal("8000.00"),
                        segundaSolicitacao.getRendaMensal()
                ),
                () -> assertEquals(
                        new BigDecimal("30000.00"),
                        segundaSolicitacao.getValorSolicitado()
                )
        );
    }
}