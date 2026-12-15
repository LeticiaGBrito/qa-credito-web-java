package credito.support;

import credito.config.ConfiguracaoApi;

import io.restassured.specification.RequestSpecification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.io.IOException;

import static io.restassured.RestAssured.given;

public abstract class BaseApiTest {

    private GerenciadorAplicacao gerenciador;
    private RequestSpecification especificacao;

    @BeforeEach
    protected void prepararApi() throws IOException {

        gerenciador = new GerenciadorAplicacao();

        especificacao = ConfiguracaoApi.criarEspecificacao(
                gerenciador.obterEnderecoBase()
        );
    }

    protected RequestSpecification novaRequisicao() {

        return given().spec(especificacao);
    }

    @AfterEach
    protected void encerrarApi() {

        if (gerenciador != null) {
            try {
                gerenciador.close();
            } finally {
                gerenciador = null;
                especificacao = null;
            }
        }
    }
}