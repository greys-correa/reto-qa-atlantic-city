package com.atlanticcity.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Lee config.properties. Cualquier clave se puede sobrescribir al ejecutar con -Dclave=valor.
 */
public final class Configuracion {

    private static final Properties PROPIEDADES = cargar();

    private Configuracion() {
    }

    private static Properties cargar() {
        Properties propiedades = new Properties();
        try (InputStream archivo = Configuracion.class.getResourceAsStream("/config.properties")) {
            if (archivo == null) {
                throw new IllegalStateException("No se encontró config.properties en el classpath");
            }
            propiedades.load(archivo);
            return propiedades;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer config.properties", e);
        }
    }

    private static String obtener(String clave) {
        String valor = System.getProperty(clave, PROPIEDADES.getProperty(clave));
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta configurar la propiedad: " + clave);
        }
        return valor.trim();
    }

    public static String url() {
        return obtener("url");
    }

    public static String navegador() {
        return obtener("navegador");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(obtener("headless"));
    }

    public static Duration espera() {
        return Duration.ofSeconds(Long.parseLong(obtener("espera.segundos")));
    }

    public static String usuario() {
        return obtener("usuario");
    }

    public static String contrasena() {
        return obtener("contrasena");
    }
}
