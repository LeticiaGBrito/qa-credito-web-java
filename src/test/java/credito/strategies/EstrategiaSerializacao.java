package credito.strategies;

import credito.models.SolicitacaoCredito;

public interface EstrategiaSerializacao {

    String serializar(SolicitacaoCredito solicitacao);
}