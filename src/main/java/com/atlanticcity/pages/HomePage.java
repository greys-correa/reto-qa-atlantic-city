package com.atlanticcity.pages;

import com.atlanticcity.config.Configuracion;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

/** Página principal del casino y su cabecera. */
public class HomePage extends BasePage {

    // El reto lo llama "Iniciar sesión"; actualmente el sitio muestra "INGRESAR".
    private static final By BOTON_INICIAR_SESION = By.id("login");

    // Anexo 1: el botón DEPOSITAR aparece en la cabecera con la sesión iniciada.
    private static final By BOTON_DEPOSITAR = By.xpath(
            "//*[@id='main-header']//*[self::button or self::a]"
                    + "[contains(translate(normalize-space(.),'depositar','DEPOSITAR'),'DEPOSITAR')]");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void abrir() {
        driver.get(Configuracion.url());
        esperarVisible(BOTON_INICIAR_SESION);
    }

    /**
     * El botón se pinta antes de que el sitio le asocie su acción, por lo que un clic
     * temprano no tiene efecto: se repite hasta que el formulario aparezca.
     */
    public LoginPage irAIniciarSesion() {
        LoginPage login = new LoginPage(driver);
        espera.until(d -> {
            if (!login.estaAbierto()) {
                hacerClic(BOTON_INICIAR_SESION);
            }
            return login.seAbreEnBreve();
        });
        return login;
    }

    public boolean sesionIniciada() {
        return estaVisible(BOTON_DEPOSITAR);
    }

    /** Espera a que el sitio responda al login: sesión iniciada o mensaje de error. */
    public void esperarRespuesta(LoginPage login) {
        try {
            espera.until(d -> sesionIniciada() || !login.mensaje().isEmpty());
        } catch (TimeoutException e) {
            // Sin respuesta visible: la validación del escenario reporta el fallo.
        }
    }
}
