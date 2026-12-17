package com.atlanticcity.steps;

import com.atlanticcity.config.Configuracion;
import com.atlanticcity.driver.Navegador;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    @Before
    public void abrirNavegador() {
        Contexto.iniciar(Navegador.desde(Configuracion.navegador()).abrir(Configuracion.headless()));
    }

    /** Paso e) del reto: el navegador se cierra siempre, incluso si el escenario falla. */
    @After
    public void cerrarNavegador(Scenario escenario) {
        try {
            if (Contexto.driver != null) {
                byte[] captura = ((TakesScreenshot) Contexto.driver).getScreenshotAs(OutputType.BYTES);
                escenario.attach(captura, "image/png", escenario.getName());
            }
        } finally {
            Contexto.cerrar();
        }
    }
}
