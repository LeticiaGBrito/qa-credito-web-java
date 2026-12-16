package credito.tests.api;

import credito.support.BaseApiTest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;

import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DocumentacaoApiTest extends BaseApiTest {

    @ParameterizedTest(name = "Deve disponibilizar Swagger em {0}")
    @ValueSource(strings = {"/docs", "/docs/"})
    @DisplayName("COV01/COV02 - Deve disponibilizar a documentação Swagger")
    void deveDisponibilizarDocumentacaoSwagger(
            String endpoint
    ) throws IOException {

        // Act
        Response resposta = novaRequisicao()

                .when()
                .get(endpoint);

        // Assert
        resposta.then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.HTML)
                .header(
                        "Content-Type",
                        equalToIgnoringCase(
                                "text/html; charset=UTF-8"
                        )
                );

        validarConteudoRecurso(
                resposta,
                "/docs/swagger.html"
        );
    }

    @Test
    @DisplayName("COV03 - Deve disponibilizar a especificação OpenAPI")
    void deveDisponibilizarEspecificacaoOpenApi()
            throws IOException {

        // Act
        Response resposta = novaRequisicao()

                .when()
                .get("/openapi.json");

        // Assert
        resposta.then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .header(
                        "Content-Type",
                        equalToIgnoringCase(
                                "application/json; charset=UTF-8"
                        )
                )
                .body("openapi", not(isEmptyOrNullString()))
                .body("info.title", not(isEmptyOrNullString()))
                .body("paths", hasKey("/analises-credito"))
                .body(
                        "paths['/analises-credito'].post",
                        notNullValue()
                );

        validarConteudoRecurso(
                resposta,
                "/docs/openapi.json"
        );
    }

    private void validarConteudoRecurso(
            Response resposta,
            String caminhoRecurso
    ) throws IOException {

        try (var recurso = getClass()
                .getResourceAsStream(caminhoRecurso)) {

            assertNotNull(
                    recurso,
                    "Recurso não encontrado: " + caminhoRecurso
            );

            assertArrayEquals(
                    recurso.readAllBytes(),
                    resposta.asByteArray(),
                    "O conteúdo retornado deve corresponder ao recurso."
            );
        }
    }
}