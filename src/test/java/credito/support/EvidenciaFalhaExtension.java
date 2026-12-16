
package credito.support;

import io.qameta.allure.Allure;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Captura a tela em falhas do teste ou de sua preparação.
 * Salva a evidência localmente e anexa ao Allure Report.
 * Preserva a exceção original para que o teste continue falhando.
 */
public class EvidenciaFalhaExtension implements
        TestExecutionExceptionHandler,
        LifecycleMethodExecutionExceptionHandler {

    private final Supplier<WebDriver> fornecedorDriver;

    public EvidenciaFalhaExtension(
            Supplier<WebDriver> fornecedorDriver
    ) {
        this.fornecedorDriver = fornecedorDriver;
    }

    @Override
    public void handleTestExecutionException(
            ExtensionContext contexto,
            Throwable erro
    ) throws Throwable {
        capturarTela(contexto, "execucao", erro);
        throw erro;
    }

    @Override
    public void handleBeforeEachMethodExecutionException(
            ExtensionContext contexto,
            Throwable erro
    ) throws Throwable {
        capturarTela(contexto, "preparacao", erro);
        throw erro;
    }

    private void capturarTela(
            ExtensionContext contexto,
            String etapa,
            Throwable erroOriginal
    ) {
        try {
            WebDriver navegador = fornecedorDriver.get();

            // Valida se o navegador está disponível para captura.
            if (!(navegador instanceof TakesScreenshot captura)) {
                return;
            }

            // Captura a tela uma única vez.
            byte[] imagem = captura.getScreenshotAs(OutputType.BYTES);

            // Define o diretório das evidências.
            Path pasta = Path.of(
                    "build",
                    "evidencias",
                    "screenshots"
            );

            Files.createDirectories(pasta);

            String classe = contexto.getRequiredTestClass()
                    .getSimpleName();

            String metodo = contexto.getRequiredTestMethod()
                    .getName();

            String nome = classe
                    + "-"
                    + metodo
                    + "-"
                    + etapa
                    + "-"
                    + UUID.randomUUID()
                    + ".png";

            // Salva a evidência localmente.
            Path arquivo = pasta.resolve(nome);

            Files.write(arquivo, imagem);

            System.out.println(
                    "Captura de falha: " + arquivo.toAbsolutePath()
            );

            // Anexa a mesma evidência ao Allure Report.
            Allure.addAttachment(
                    "Screenshot da falha - " + etapa,
                    "image/png",
                    new ByteArrayInputStream(imagem),
                    ".png"
            );

        } catch (Exception erroCaptura) {

            // Não substitui a falha original por um erro da evidência.
            erroOriginal.addSuppressed(erroCaptura);

            System.err.println(
                    "Não foi possível salvar ou anexar a captura: "
                            + erroCaptura.getMessage()
            );
        }
    }
}
