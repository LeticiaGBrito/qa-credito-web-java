package credito.tests.unit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

class FalhaControladaCiTest {

    @Test
    @DisplayName("CI14 - Deve simular uma falha controlada na pipeline")
    void deveSimularFalhaControlada() {

        fail("CI14 - Falha proposital para validar o bloqueio da pipeline.");
    }
}