package com.atlanticcity.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

public class NavegadorEdge extends Navegador {

    @Override
    protected void descargarDriver() {
        WebDriverManager.edgedriver().setup();
    }

    @Override
    protected WebDriver crearDriver(boolean headless) {
        EdgeOptions opciones = new EdgeOptions();
        opciones.addArguments("--window-size=1400,900", "--disable-notifications");
        if (headless) {
            opciones.addArguments("--headless=new");
        }
        return new EdgeDriver(opciones);
    }
}
