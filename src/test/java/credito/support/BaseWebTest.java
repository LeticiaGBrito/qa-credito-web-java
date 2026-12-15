
package credito.support;

import credito.factory.DriverFactory;
import credito.pages.CreditoPage;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.RegisterExtension;

import org.openqa.selenium.WebDriver;

import java.io.IOException;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseWebTest {

    private GerenciadorAplicacao gerenciador;

    protected WebDriver driver;
    protected CreditoPage creditoPage;

    @RegisterExtension
    final EvidenciaFalhaExtension evidenciaFalha =
            new EvidenciaFalhaExtension(() -> driver);

    @BeforeAll
    void iniciarAplicacao() throws IOException {

        gerenciador = new GerenciadorAplicacao();
    }

    protected String obterEnderecoBase() {

        return gerenciador.obterEnderecoBase();
    }

    @BeforeEach
    void prepararNavegador() {

        driver = DriverFactory.criarDriver();

        DriverFactory.configurarDriver(driver);

        creditoPage = new CreditoPage(driver);

        creditoPage.abrir(obterEnderecoBase());
    }

    @AfterEach
    void encerrarNavegador() {

        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
                creditoPage = null;
            }
        }
    }

    @AfterAll
    void encerrarAplicacao() {

        if (gerenciador != null) {
            try {
                gerenciador.close();
            } finally {
                gerenciador = null;
            }
        }
    }
}
