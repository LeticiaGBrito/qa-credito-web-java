package credito.support;

import credito.CreditoWebApplication;

import java.io.IOException;

public class GerenciadorAplicacao implements AutoCloseable {

    private final CreditoWebApplication aplicacao;

    public GerenciadorAplicacao() throws IOException {
        aplicacao = new CreditoWebApplication(0);
        aplicacao.iniciar();
    }

    public String obterEnderecoBase() {
        return aplicacao.endereco();
    }

    @Override
    public void close() {
        aplicacao.close();
    }
}