package com.atlanticcity.pages;

import com.atlanticcity.config.Configuracion;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Acciones comunes a todas las páginas. Siempre con esperas explícitas. */
public abstract class BasePage {

    // Publicidad que aparece de forma intermitente y cubre toda la página.
    private static final By CERRAR_POPUP = By.id("optiRealclosePopupImage");

    protected final WebDriver driver;
    protected final WebDriverWait espera;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.espera = new WebDriverWait(driver, Configuracion.espera());
        this.espera.ignoring(StaleElementReferenceException.class);
    }

    protected WebElement esperarVisible(By localizador) {
        return espera.until(ExpectedConditions.visibilityOfElementLocated(localizador));
    }

    /** Solo reintenta si otro elemento interceptó el clic, por lo que nunca se pulsa dos veces. */
    protected void hacerClic(By localizador) {
        espera.until(d -> {
            cerrarPopupPromocional();
            try {
                WebElement elemento = ExpectedConditions.elementToBeClickable(localizador).apply(d);
                if (elemento == null) {
                    return false;
                }
                elemento.click();
                return true;
            } catch (ElementClickInterceptedException e) {
                return false;
            }
        });
    }

    private void cerrarPopupPromocional() {
        if (estaVisible(CERRAR_POPUP)) {
            driver.findElement(CERRAR_POPUP).click();
        }
    }

    protected void escribir(By localizador, String texto) {
        WebElement campo = esperarVisible(localizador);
        campo.clear();
        campo.sendKeys(texto);
    }

    protected boolean estaVisible(By localizador) {
        return driver.findElements(localizador).stream().anyMatch(WebElement::isDisplayed);
    }
}
