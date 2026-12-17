package com.atlanticcity.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class NavegadorChrome extends Navegador {

    @Override
    protected void descargarDriver() {
        WebDriverManager.chromedriver().setup();
    }

    @Override
    protected WebDriver crearDriver(boolean headless) {
        ChromeOptions opciones = new ChromeOptions();
        opciones.addArguments("--window-size=1400,900", "--disable-notifications");
        if (headless) {
            opciones.addArguments("--headless=new");
        }
        return new ChromeDriver(opciones);
    }
}
