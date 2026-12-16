package credito.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver criarDriver() {

        ChromeOptions opcoes = new ChromeOptions();

        if (modoHeadless()) {
            opcoes.addArguments(
                    "--headless=new",
                    "--window-size=1440,1000"
            );
        }

        return new ChromeDriver(opcoes);
    }

    public static void configurarDriver(WebDriver driver) {

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(30));

        if (!modoHeadless()) {
            driver.manage().window().maximize();
        }
    }

    private static boolean modoHeadless() {

        return Boolean.parseBoolean(
                System.getenv().getOrDefault("HEADLESS", "false")
        );
    }
}