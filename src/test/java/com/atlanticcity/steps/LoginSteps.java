package com.atlanticcity.steps;

import com.atlanticcity.config.Configuracion;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginSteps {

    @Dado("que el usuario abre el navegador con la URL del casino")
    public void abrirCasino() {
        Contexto.home.abrir();
    }

    @Cuando("da clic en Iniciar sesión de la cabecera")
    public void clicIniciarSesionCabecera() {
        Contexto.login = Contexto.home.irAIniciarSesion();
    }

    @Cuando("ingresa su nombre de usuario y contraseña")
    public void ingresarCredenciales() {
        Contexto.login.ingresarUsuario(Configuracion.usuario());
        Contexto.login.ingresarContrasena(Configuracion.contrasena());
    }

    @Cuando("ingresa el usuario {string} y la contraseña {string}")
    public void ingresarDatos(String usuario, String contrasena) {
        Contexto.login.ingresarUsuario(usuario);
        Contexto.login.ingresarContrasena(contrasena);
    }

    @Cuando("da clic en el botón Iniciar sesión del formulario")
    public void clicIniciarSesionFormulario() {
        Contexto.login.iniciarSesion();
        Contexto.home.esperarRespuesta(Contexto.login);
    }

    @Entonces("la sesión se inicia y la cabecera muestra el botón Depositar")
    public void validarSesionIniciada() {
        assertTrue(Contexto.home.sesionIniciada(),
                () -> "No se inició sesión. Mensaje del sitio: \"" + Contexto.login.mensaje() + "\"");
    }

    @Entonces("el botón Iniciar sesión del formulario permanece deshabilitado")
    public void validarBotonDeshabilitado() {
        assertFalse(Contexto.login.botonIniciarSesionHabilitado(),
                "El botón debería estar deshabilitado si falta un campo obligatorio");
    }
}
