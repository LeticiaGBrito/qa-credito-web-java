package credito.clients;

import credito.models.SolicitacaoCredito;
import credito.strategies.EstrategiaSerializacao;
import credito.strategies.SerializacaoPadrao;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Objects;

import static io.restassured.RestAssured.given;

public final class CreditoApiClient {

    private static final String ENDPOINT_ANALISE =
            "/analises-credito";

    private final RequestSpecification especificacao;

    private final EstrategiaSerializacao estrategiaSerializacao;

    public CreditoApiClient(
            RequestSpecification especificacao) {

        this(especificacao, new SerializacaoPadrao());
    }

    public CreditoApiClient(
            RequestSpecification especificacao,
            EstrategiaSerializacao estrategiaSerializacao) {

        this.especificacao =
                Objects.requireNonNull(especificacao);

        this.estrategiaSerializacao =
                Objects.requireNonNull(estrategiaSerializacao);
    }

    public Response solicitarAnalise(
            SolicitacaoCredito solicitacao) {

        String payload =
                estrategiaSerializacao.serializar(solicitacao);

        return solicitarAnaliseComPayload(payload);
    }

    public Response solicitarAnaliseComPayload(String payload) {

        return given()
                .spec(especificacao)
                .body(payload)

                .when()
                .post(ENDPOINT_ANALISE);
    }
}