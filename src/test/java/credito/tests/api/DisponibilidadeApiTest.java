package credito.tests.api;

import credito.support.BaseApiTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.equalTo;

class DisponibilidadeApiTest extends BaseApiTest {

    @Test
    @DisplayName("Deve retornar o status UP quando a aplicação estiver disponível")
    void deveValidarDisponibilidadeApi() {

        novaRequisicao()

                .when()
                .get("/health")

                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo("UP"));
    }
}