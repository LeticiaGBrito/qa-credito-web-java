package credito.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class ConfiguracaoApi {

    private ConfiguracaoApi() {
    }

    public static RequestSpecification criarEspecificacao(
            String enderecoBase) {

        return new RequestSpecBuilder()
                .setBaseUri(enderecoBase)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }
}