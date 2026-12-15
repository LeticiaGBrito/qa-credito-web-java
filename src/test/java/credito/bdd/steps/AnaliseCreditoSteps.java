package credito.bdd.steps;

import credito.builders.SolicitacaoCreditoBuilder;
import credito.clients.CreditoApiClient;
import credito.config.ConfiguracaoApi;
import credito.factory.DriverFactory;
import credito.models.SolicitacaoCredito;
import credito.pages.CreditoPage;
import credito.support.GerenciadorAplicacao;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriverException;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnaliseCreditoSteps {

    private GerenciadorAplicacao gerenciador;

    private CreditoApiClient cliente;

    private WebDriver driver;

    private CreditoPage creditoPage;

    private SolicitacaoCredito solicitacao;

    private String statusObtido;

    private List<String> motivosObtidos;

    @Before
    public void prepararAmbiente() throws IOException {

        gerenciador = new GerenciadorAplicacao();

        cliente = new CreditoApiClient(
                ConfiguracaoApi.criarEspecificacao(
                        gerenciador.obterEnderecoBase()
                )
        );
    }

    @Given("uma solicitacao com idade {int}, renda {string} e credito {string}")
    public void prepararSolicitacao(
            Integer idade,
            String renda,
            String credito) {

        solicitacao = new SolicitacaoCreditoBuilder()
                .comIdade(idade)
                .comRendaMensal(renda)
                .comValorSolicitado(credito)
                .build();
    }

    @When("envio a solicitacao pela API")
    public void enviarSolicitacaoApi() {

        Response resposta =
                cliente.solicitarAnalise(solicitacao);

        resposta.then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON);

        statusObtido =
                resposta.jsonPath().getString("status");

        motivosObtidos =
                resposta.jsonPath()
                        .getList("motivos", String.class);
    }

    @When("envio a solicitacao pela interface Web")
    public void enviarSolicitacaoWeb() {

        driver = DriverFactory.criarDriver();

        DriverFactory.configurarDriver(driver);

        creditoPage = new CreditoPage(driver);

        creditoPage.abrir(
                gerenciador.obterEnderecoBase()
        );

        creditoPage.preencherSolicitacao(
                solicitacao.getIdade().toString(),
                solicitacao.getRendaMensal().toPlainString(),
                solicitacao.getValorSolicitado().toPlainString()
        );

        creditoPage.analisar();

        statusObtido = creditoPage.obterStatus();

        motivosObtidos = creditoPage.obterMotivos();
    }

    @Then("o resultado deve ser {string}")
    public void validarResultado(String statusEsperado) {

        assertEquals(
                statusEsperado,
                statusObtido,
                "Status diferente do esperado"
        );
    }

    @Then("o motivo deve ser {string}")
    public void validarMotivo(String motivoEsperado) {

        List<String> motivosEsperados =
                motivoEsperado.isBlank()
                        ? List.of()
                        : List.of(motivoEsperado);

        assertEquals(
                motivosEsperados,
                motivosObtidos,
                "Motivos diferentes do esperado"
        );
    }

    @After
    public void encerrarAmbiente(Scenario scenario) {

        try {

            if (driver != null) {

                if (scenario.isFailed()
                        && driver instanceof TakesScreenshot) {

                    try {

                        byte[] evidencia =
                                ((TakesScreenshot) driver)
                                        .getScreenshotAs(
                                                OutputType.BYTES
                                        );

                        scenario.attach(
                                evidencia,
                                "image/png",
                                "Evidencia da falha"
                        );

                    } catch (WebDriverException e) {

                        scenario.log(
                                "Nao foi possivel capturar a tela: "
                                        + e.getMessage()
                        );
                    }
                }

                driver.quit();
            }

        } finally {

            if (gerenciador != null) {
                gerenciador.close();
            }
        }
    }
}