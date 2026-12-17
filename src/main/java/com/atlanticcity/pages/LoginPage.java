package com.atlanticcity.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.stream.Collectors;

/** Formulario de inicio de sesión (Anexo 3). */
public class LoginPage extends BasePage {

    private static final String FORMULARIO = "//form[.//input[@name='password']]";

    private static final By CAMPO_USUARIO = By.name("user");
    private static final By CAMPO_CONTRASENA = By.name("password");
    private static final By BOTON_INICIAR_SESION = By.xpath(
            FORMULARIO + "//button[contains(translate(normalize-space(.),'iniciar','INICIAR'),'INICIAR')]");
    private static final By MENSAJES = By.xpath(
            FORMULARIO + "//*[@role='alert' or contains(@class,'styles_alertInfo')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public boolean estaAbierto() {
        return estaVisible(CAMPO_USUARIO);
    }

    boolean seAbreEnBreve() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.visibilityOfElementLocated(CAMPO_USUARIO));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void ingresarUsuario(String usuario) {
        escribir(CAMPO_USUARIO, usuario);
    }

    public void ingresarContrasena(String contrasena) {
        escribir(CAMPO_CONTRASENA, contrasena);
    }

    public void iniciarSesion() {
        hacerClic(BOTON_INICIAR_SESION);
    }

    public boolean botonIniciarSesionHabilitado() {
        return esperarVisible(BOTON_INICIAR_SESION).isEnabled();
    }

    /** Texto de error o aviso que muestra el formulario; vacío si no hay ninguno. */
    public String mensaje() {
        return driver.findElements(MENSAJES).stream()
                .map(WebElement::getText)
                .map(String::strip)
                .filter(texto -> !texto.isEmpty())
                .distinct()
                .collect(Collectors.joining(" | "));
    }
}
