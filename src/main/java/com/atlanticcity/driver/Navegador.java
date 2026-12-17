package com.atlanticcity.driver;

import org.openqa.selenium.WebDriver;

/**
 * Contrato común de los navegadores. Para soportar uno nuevo se crea otra subclase
 * y se registra en {@link #desde(String)}; los pasos y las páginas no cambian.
 */
public abstract class Navegador {

    /** Descarga el driver con WebDriverManager y abre el navegador. */
    public final WebDriver abrir(boolean headless) {
        descargarDriver();
        return crearDriver(headless);
    }

    protected abstract void descargarDriver();

    protected abstract WebDriver crearDriver(boolean headless);

    public static Navegador desde(String nombre) {
        return switch (nombre.toLowerCase()) {
            case "chrome" -> new NavegadorChrome();
            case "edge" -> new NavegadorEdge();
            default -> throw new IllegalArgumentException(
                    "Navegador no soportado: " + nombre + ". Use chrome o edge");
        };
    }
}
