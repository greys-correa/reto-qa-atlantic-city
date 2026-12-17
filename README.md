# Reto técnico QA Senior: Casino Atlantic City

Java 21, Selenium, Cucumber, JUnit y WebDriverManager (descarga el driver automáticamente).

| Ruta | Contenido |
|---|---|
| `src/main/java/.../pages` | Page Objects (`BasePage`, `HomePage`, `LoginPage`) |
| `src/main/java/.../driver` | Creación del navegador (Chrome, Edge) |
| `src/main/resources/config.properties` | URL, navegador y espera (las credenciales van vacías) |
| `src/test/java/.../runner/TestRunner.java` | Runner |
| `src/test/resources/features/login.feature` | Login automatizado (pregunta 10) |
| `src/test/resources/features/deposito_pago_qr.feature` | Diseño de casos (preguntas 1 y 2), no ejecutable |
| [Respuestas 3 a 7](#respuestas-3-a-7-depósito-pasarela-pago-con-qr) | Estrategias, herramientas, técnicas, performance y punto de quiebre |
| [Respuestas 8 y 9](#respuestas-8-y-9-consultas-en-sql-server) | Consultas SQL Server sobre `Depositos` y `Usuarios` |

## Ejecución

En IntelliJ: clic derecho en `TestRunner` > Run. Con Maven:

```
mvn test "-Dusuario=USUARIO" "-Dcontrasena=CLAVE"
mvn test "-Dusuario=USUARIO" "-Dcontrasena=CLAVE" "-Dheadless=true" "-Dnavegador=edge"
mvn test "-Dcucumber.filter.tags=@campos_obligatorios"
```

El escenario de credenciales válidas necesita `-Dusuario` y `-Dcontrasena`. Los de campos obligatorios se ejecutan sin ellas. En IntelliJ, se agregan en *VM options* de la configuración de ejecución.

Reporte con capturas: `target/cucumber-report.html`.

## Respuestas 3 a 7: Depósito pasarela "Pago con QR"

Los códigos CP son los casos que diseñé en `deposito_pago_qr.feature`. El reto no indica volumen de usuarios ni tiempos esperados, así que los valores de las preguntas 6 y 7 son mi propuesta y habría que validarlos con el negocio.

### 3. Estrategias de pruebas

Me enfocaría primero en el riesgo más alto: que el jugador pague y no se le acredite el saldo, o que se le acredite dos veces.

**Funcionales**

- **Humo:** elegir un monto, generar el QR y completar un depósito (CP01, CP02).
- **Sistema:** montos, rango de S/10 a S/500, formatos y mensajes (CP03 a CP12).
- **API:** que el servidor también valide el monto, no solo la web (CP22).
- **Integración:** casino, pasarela, billetera y saldo, incluyendo timeouts y notificaciones tardías (CP13 a CP20).
- **Base de datos:** que el depósito quede con el monto y estado correctos, y con un solo abono.
- **Regresión:** que no se afecten el login, el saldo ni las otras pasarelas.
- **UAT:** validación final con el negocio.

**No funcionales**

- **Performance:** tiempo de generación del QR y varios jugadores a la vez (CP27 a CP29).
- **Seguridad:** monto manipulado, notificación falsa, QR reutilizado y acceso a depósitos de otro jugador (CP21 a CP26).
- **Recuperación:** que no se pierda un pago si se cae la pasarela o la conexión (CP18 a CP20).
- **Compatibilidad:** navegadores, celulares y billeteras como Yape y Plin (CP05).
- **Usabilidad:** instrucciones y mensajes claros. También revisaría qué pasa si el jugador entra desde su celular, porque no podría escanear su propia pantalla.

### 4. Herramientas

Implementadas en este proyecto para la automatización del login:

| Herramienta | Uso |
|---|---|
| Java 21 y Maven | Lenguaje, dependencias y ejecución |
| Selenium | Automatización web con Page Objects |
| WebDriverManager | Descarga automática del driver de Chrome y Edge |
| Cucumber | Escenarios en Gherkin y reportes HTML y JSON con capturas |
| JUnit | Runner y aserciones |

Para el depósito con QR usaría esta misma base en las pruebas web y de regresión. Por ahora sus casos están diseñados en Gherkin, pero no automatizados.

### 5. Técnicas de caja negra

**Partición de equivalencia.** Para "Otro monto" probaría un valor por grupo:

- Menor al mínimo: 9, lo rechaza.
- Dentro del rango: 150, genera el QR.
- Mayor al máximo: 501, lo rechaza.
- No numérico: abc, el campo no lo acepta.

**Valores límite.** Probaría los bordes del rango:

- Mínimo: 9 (rechaza), 10 y 11 (acepta).
- Máximo: 499 y 500 (acepta), 501 (rechaza).

**Tabla de decisión.** Para saber si se acredita el saldo cuando la pasarela notifica un pago exitoso:

| ¿Firma válida? | ¿Ya estaba acreditado? | ¿Acredita el saldo? |
|---|---|---|
| Sí | No | Sí |
| Sí | Sí | No |
| No | No | No |

**Transición de estados.** Un depósito pasa de "Pendiente" a "Exitoso" cuando se confirma el pago. Si llega otra vez la misma confirmación, debe seguir en "Exitoso" y el saldo no debe cambiar (CP23).

### 6. Evaluación de performance

**Objetivo:** verificar que el QR se genere rápido con la carga esperada y saber hasta cuántos jugadores soporta.

**Qué mediría:** generar el QR, consultar el estado del depósito, recibir la notificación de pago y acreditar el saldo.

**Ambiente:** uno de pruebas similar a producción y con la pasarela simulada, para no enviar carga a un tercero. Usaría un jugador distinto por cada usuario virtual.

**Pruebas,** tomando 100 jugadores como carga esperada:

| Prueba | Jugadores | Duración |
|---|---|---|
| Línea base | 10 | 10 min |
| Carga | 100 | 30 min |
| Estrés | Desde 100, subiendo de 100 en 100 cada 5 min | Hasta que falle |
| Pico | De 50 a 300 en 30 segundos | 15 min |
| Resistencia | 80 | 4 horas |

**Criterios de aceptación con 100 jugadores:**

- El 95 % de los QR se genera en menos de 3 segundos.
- Menos de 1 % de errores.
- CPU y memoria por debajo del 75 %.
- Ningún depósito duplicado o perdido.

### 7. Métricas para el punto de quiebre

Lo obtendría con la prueba de estrés, mirando estas métricas en cada subida de carga:

| Métrica | Señal de quiebre |
|---|---|
| Depósitos por segundo | Deja de subir o baja aunque entren más jugadores |
| Tiempo de respuesta (p95) | Pasa de 3 segundos y sigue subiendo |
| Tasa de error | Supera el 5 % |
| CPU y memoria | Más de 90 % de forma sostenida |
| Conexiones a la base de datos | Se agotan o quedan peticiones en espera |
| Notificaciones de pago pendientes | Se acumulan y no se llegan a procesar |

El punto de quiebre sería la cantidad de jugadores en la que los depósitos por segundo bajan o los errores superan el 5 %. CPU, memoria, conexiones y notificaciones me ayudan a encontrar la causa.

Por ejemplo, si con 300 jugadores todo cumple, con 400 el QR tarda 4 segundos y con 500 los errores llegan al 9 %, el quiebre está entre 400 y 500, y la capacidad segura es de 300.

Si aparece un depósito duplicado o perdido, detendría la prueba y lo reportaría como defecto crítico, sin importar la carga.

## Respuestas 8 y 9: Consultas en SQL Server

Usan las tablas `Depositos` y `Usuarios` del Anexo 2. En ambas ordeno por fecha de creación y, si dos depósitos tienen la misma fecha, por `IdDeposito`, para que el último registro generado salga primero.

### 8. Depósitos exitosos entre 10 y 100 soles

```sql
SELECT IdDeposito, UsuarioId, Monto, Moneda, Estado, FechaCreacion
FROM Depositos
WHERE Monto BETWEEN 10 AND 100   -- BETWEEN incluye 10 y 100
  AND Estado = 'Exitoso'
  AND Moneda = 'PEN'
ORDER BY FechaCreacion DESC, IdDeposito DESC;
```

### 9. Depósitos pendientes de 100 soles del usuario Testcalimaco35

```sql
SELECT d.IdDeposito, u.NombreUsuario, u.Email, d.Monto, d.Moneda, d.Estado, d.FechaCreacion
FROM Depositos d
INNER JOIN Usuarios u ON d.UsuarioId = u.IdUsuario
WHERE u.NombreUsuario = 'Testcalimaco35'
  AND d.Monto = 100
  AND d.Estado = 'Pendiente'
  AND d.Moneda = 'PEN'
ORDER BY d.FechaCreacion DESC, d.IdDeposito DESC;
```
