package com.atlanticcity.steps;

import com.atlanticcity.pages.HomePage;
import com.atlanticcity.pages.LoginPage;
import org.openqa.selenium.WebDriver;

/** Estado de un escenario, compartido entre Hooks y los pasos. */
final class Contexto {

    static WebDriver driver;
    static HomePage home;
    static LoginPage login;

    private Contexto() {
    }

    static void iniciar(WebDriver nuevoDriver) {
        driver = nuevoDriver;
        home = new HomePage(nuevoDriver);
        login = new LoginPage(nuevoDriver);
    }

    static void cerrar() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
