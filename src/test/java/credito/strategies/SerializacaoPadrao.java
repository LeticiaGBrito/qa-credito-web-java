package credito.strategies;

import credito.models.SolicitacaoCredito;

import com.google.gson.Gson;

public final class SerializacaoPadrao
        implements EstrategiaSerializacao {

    private final Gson gson = new Gson();

    @Override
    public String serializar(SolicitacaoCredito solicitacao) {

        return gson.toJson(solicitacao);
    }
}