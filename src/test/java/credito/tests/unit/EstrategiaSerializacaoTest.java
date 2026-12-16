package credito.tests.unit;

import credito.builders.SolicitacaoCreditoBuilder;
import credito.models.SolicitacaoCredito;

import credito.strategies.EstrategiaSerializacao;
import credito.strategies.SerializacaoPadrao;
import credito.strategies.SerializacaoComNulos;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EstrategiaSerializacaoTest {

    @Test
    @DisplayName("STR01 - Deve omitir campos nulos na serializacao padrao")
    void deveOmitirCamposNulos() {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comRendaMensal(null)
                        .build();

        EstrategiaSerializacao estrategia =
                new SerializacaoPadrao();

        // Act
        String payload = estrategia.serializar(solicitacao);

        JsonObject json = JsonParser.parseString(payload)
                .getAsJsonObject();

        // Assert
        assertAll(
                () -> assertFalse(json.has("rendaMensal")),
                () -> assertEquals(
                        30,
                        json.get("idade").getAsInt()
                ),
                () -> assertEquals(
                        new BigDecimal("10000.00"),
                        json.get("valorSolicitado")
                                .getAsBigDecimal()
                )
        );
    }

    @Test
    @DisplayName("STR02 - Deve incluir campos explicitamente nulos")
    void deveIncluirCamposNulos() {

        // Arrange
        SolicitacaoCredito solicitacao =
                new SolicitacaoCreditoBuilder()
                        .comRendaMensal(null)
                        .build();

        EstrategiaSerializacao estrategia =
                new SerializacaoComNulos();

        // Act
        String payload = estrategia.serializar(solicitacao);

        JsonObject json = JsonParser.parseString(payload)
                .getAsJsonObject();

        // Assert
        assertAll(
                () -> assertTrue(json.has("rendaMensal")),

                () -> assertEquals(
                        com.google.gson.JsonNull.INSTANCE,
                        json.get("rendaMensal")
                ),

                () -> assertEquals(
                        30,
                        json.get("idade").getAsInt()
                ),

                () -> assertEquals(
                        new BigDecimal("10000.00"),
                        json.get("valorSolicitado")
                                .getAsBigDecimal()
                )
        );
    }
}