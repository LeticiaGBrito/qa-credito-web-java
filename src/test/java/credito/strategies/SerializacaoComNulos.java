package credito.strategies;

import credito.models.SolicitacaoCredito;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public final class SerializacaoComNulos
        implements EstrategiaSerializacao {

    private final Gson gson = new GsonBuilder()
            .serializeNulls()
            .create();

    @Override
    public String serializar(SolicitacaoCredito solicitacao) {

        return gson.toJson(solicitacao);
    }
}