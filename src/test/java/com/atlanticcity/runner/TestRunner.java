package com.atlanticcity.runner;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Punto de entrada de las pruebas. Los pasos, tags y reportes se configuran en
 * junit-platform.properties para poder cambiarlos con -D desde la consola.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
public class TestRunner {
}
