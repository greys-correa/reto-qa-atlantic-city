# language: es
# Casos de diseño (preguntas 1 y 2 del reto). No tienen pasos automatizados:
# el tag @disenio los deja fuera de la ejecución.
#
# Del Anexo 1: montos S/10, S/100, S/300 y "Otro monto"; mínimo S/10, máximo S/500;
# SIGUIENTE aparece deshabilitado mientras no hay monto.
# Los escenarios con @supuesto dependen de una regla que el reto no define
# y que debe confirmarse con el negocio.
@deposito @pago_qr @disenio
Característica: Depósito mediante la pasarela "Pago con QR"
  Como jugador autenticado del Casino Online
  Quiero depositar escaneando un código QR desde mi billetera digital
  Para recargar mi saldo de forma rápida y segura

  Antecedentes:
    Dado que el jugador inició sesión
    Y se encuentra en la pantalla "Pago con QR" del módulo Depósito

  # ---------------------------------------------------------------- Happy Path
  @happy_path @critical @smoke @regression
  Escenario: CP01 - Depósito exitoso con un monto predefinido
    Dado que el jugador tiene un saldo de S/50.00
    Cuando selecciona el monto "S/100"
    Y da clic en "SIGUIENTE"
    Y paga el código QR generado desde su billetera digital
    Entonces visualiza la confirmación del depósito por S/100.00
    Y su saldo se actualiza a S/150.00
    Y el depósito se registra con monto 100.00, moneda "PEN" y estado "Exitoso"

  @happy_path @critical @smoke @regression
  Esquema del escenario: CP02 - Generar el QR con el monto predefinido <monto>
    Cuando selecciona el monto "<monto>"
    Y da clic en "SIGUIENTE"
    Entonces se muestra un código QR por "<monto>"
    Y el depósito se registra con estado "Pendiente"

    Ejemplos:
      | monto |
      | S/10  |
      | S/100 |
      | S/300 |

  @happy_path @critical @regression
  Escenario: CP03 - Depósito exitoso ingresando otro monto
    Cuando ingresa 150 en "Otro monto"
    Y da clic en "SIGUIENTE"
    Y paga el código QR generado desde su billetera digital
    Entonces visualiza la confirmación del depósito por S/150.00
    Y su saldo aumenta en S/150.00

  # ---------------------------------------------------------- Alternative Path
  @alternative_path @critical @regression
  Esquema del escenario: CP04 - Valores límite permitidos en otro monto: <monto>
    Cuando ingresa <monto> en "Otro monto"
    Entonces el botón "SIGUIENTE" se habilita
    Y al dar clic en "SIGUIENTE" se muestra un código QR por S/<monto>

    Ejemplos:
      | monto |
      | 10    |
      | 11    |
      | 499   |
      | 500   |

  @alternative_path @regression
  Esquema del escenario: CP05 - Pagar el QR con la billetera <billetera>
    Dado que generó un código QR por S/10.00
    Cuando paga el código QR con "<billetera>"
    Entonces el depósito cambia a estado "Exitoso"
    Y su saldo aumenta en S/10.00

    Ejemplos:
      | billetera                       |
      | Yape                            |
      | Plin                            |
      | Otra billetera o banco afiliado |

  @alternative_path @regression
  Escenario: CP06 - Cambiar el monto antes de generar el QR
    Dado que seleccionó el monto "S/10"
    Cuando selecciona el monto "S/300"
    Y da clic en "SIGUIENTE"
    Entonces se muestra un código QR por "S/300"

  @alternative_path @regression
  Escenario: CP07 - Regresar al listado de pasarelas
    Dado que seleccionó el monto "S/100"
    Cuando da clic en la flecha de regresar
    Entonces visualiza el listado de pasarelas de depósito
    Y no se registra ningún depósito

  @alternative_path @regression
  Escenario: CP08 - Cerrar la pasarela sin generar el QR
    Dado que seleccionó el monto "S/100"
    Cuando cierra la ventana "Pago con QR"
    Entonces regresa a la página del casino con el mismo saldo
    Y no se registra ningún depósito

  @alternative_path @regression
  Escenario: CP09 - Consultar las instrucciones de depósito
    Cuando despliega la sección "¿Cómo depositar?"
    Entonces visualiza las instrucciones para pagar con QR

  # ------------------------------------------------------------- Negative Path
  @negative_path @critical @smoke @regression
  Escenario: CP10 - No se puede continuar sin un monto
    Cuando no selecciona ni ingresa un monto
    Entonces el botón "SIGUIENTE" permanece deshabilitado

  @negative_path @critical @regression
  Esquema del escenario: CP11 - Monto fuera del rango permitido: <monto>
    Cuando ingresa <monto> en "Otro monto"
    Entonces se informa que el monto debe estar entre S/10 y S/500
    Y no se genera un código QR

    Ejemplos:
      | monto  |
      | 0      |
      | 9      |
      | 9.99   |
      | 500.01 |
      | 501    |

  @negative_path @regression
  Esquema del escenario: CP12 - Formato de monto no válido: <caso>
    Cuando ingresa "<valor>" en "Otro monto"
    Entonces el campo no acepta el valor
    Y el botón "SIGUIENTE" permanece deshabilitado

    Ejemplos:
      | caso                  | valor |
      | letras                | abc   |
      | negativo              | -50   |
      | caracteres especiales | @#$   |

  @negative_path @regression
  Escenario: CP13 - El jugador rechaza el pago en su billetera
    Dado que generó un código QR por S/100.00
    Cuando rechaza el pago en su billetera digital
    Entonces su saldo no cambia
    Y el depósito no queda en estado "Exitoso"

  @negative_path @regression
  Escenario: CP14 - Fondos insuficientes en la billetera
    Dado que generó un código QR por S/300.00
    Y su billetera digital tiene un saldo de S/20.00
    Cuando intenta pagar el código QR
    Entonces la billetera rechaza el pago
    Y su saldo en el casino no cambia

  @negative_path @critical @regression @supuesto
  Escenario: CP15 - Pagar un QR expirado
    Dado que generó un código QR por S/100.00
    Y el código QR superó su tiempo de vigencia
    Cuando intenta pagar el código QR
    Entonces el pago es rechazado
    Y su saldo no cambia
    Y la web le permite generar un nuevo código QR

  # ------------------------------------------------------------ Exception Path
  @exception_path @critical @regression
  Escenario: CP16 - Timeout de la pasarela al generar el QR
    Dado que la pasarela de pago no responde dentro del tiempo límite
    Cuando selecciona el monto "S/100"
    Y da clic en "SIGUIENTE"
    Entonces se informa que no se pudo generar el código QR y que puede reintentar
    Y su saldo no cambia

  @exception_path @regression
  Escenario: CP17 - La pasarela responde con un error interno
    Dado que la pasarela de pago responde con un error HTTP 500
    Cuando selecciona el monto "S/100"
    Y da clic en "SIGUIENTE"
    Entonces se muestra un mensaje de error sin detalles técnicos
    Y no se muestra un código QR

  @exception_path @critical @regression
  Escenario: CP18 - Confirmación tardía de un pago realizado
    Dado que generó y pagó un código QR por S/100.00
    Y el depósito sigue en estado "Pendiente" porque la pasarela no notificó el resultado
    Cuando la pasarela notifica que el pago fue exitoso
    Entonces el depósito cambia a estado "Exitoso"
    Y su saldo aumenta en S/100.00 una sola vez

  @exception_path @regression
  Escenario: CP19 - Pérdida de conexión durante el pago
    Dado que generó un código QR por S/100.00
    Y perdió la conexión a internet en la web del casino
    Cuando paga el código QR desde su billetera digital
    Y recupera la conexión
    Entonces visualiza el depósito con estado "Exitoso"
    Y su saldo aumenta en S/100.00

  @exception_path @critical @regression
  Escenario: CP20 - Falla al acreditar el saldo después del pago
    Dado que generó un código QR por S/100.00
    Y el servicio de saldo no está disponible
    Cuando paga el código QR desde su billetera digital
    Entonces el pago queda registrado para su conciliación
    Y el saldo se acredita una sola vez cuando el servicio se recupera

  # ------------------------------------------------------------- Security Path
  @security_path @critical @regression
  Escenario: CP21 - No se permite reutilizar un QR pagado
    Dado que generó y pagó un código QR por S/100.00
    Cuando se intenta pagar nuevamente el mismo código QR
    Entonces el segundo pago es rechazado
    Y su saldo aumenta en S/100.00 una sola vez

  @security_path @critical @regression
  Escenario: CP22 - Manipular el monto en la petición
    Cuando modifica a 5000 el monto de la petición que genera el código QR
    Entonces el servidor rechaza la petición
    Y no se registra ningún depósito

  @security_path @critical @regression
  Escenario: CP23 - Notificación duplicada de la pasarela
    Dado que el depósito por S/100.00 ya está en estado "Exitoso"
    Cuando la pasarela envía otra vez la misma notificación de pago
    Entonces el saldo no se incrementa nuevamente

  @security_path @critical @regression
  Escenario: CP24 - Notificación de pago falsificada
    Dado que generó un código QR por S/100.00
    Cuando se recibe una notificación de pago con firma no válida
    Entonces la notificación es rechazada
    Y el depósito se mantiene en estado "Pendiente"

  @security_path @critical @regression
  Escenario: CP25 - Generar un QR con la sesión expirada
    Dado que la sesión del jugador expiró
    Cuando intenta generar un código QR por S/100.00
    Entonces se le solicita iniciar sesión nuevamente
    Y no se registra ningún depósito

  @security_path @critical @regression
  Escenario: CP26 - Acceder al depósito de otro jugador
    Dado que existe un depósito que pertenece a otro jugador
    Cuando consulta ese depósito usando su identificador
    Entonces el acceso es denegado
    Y no se exponen datos del otro jugador

  # ---------------------------------------------------------- Performance Path
  @performance_path @critical @regression
  Escenario: CP27 - El QR se genera en menos de 3 segundos
    Cuando selecciona el monto "S/100"
    Y da clic en "SIGUIENTE"
    Entonces el código QR se muestra en menos de 3 segundos

  @performance_path @regression @supuesto
  Escenario: CP28 - Múltiples depósitos en simultáneo de distintos jugadores
    Dado que 100 jugadores autenticados se encuentran en la pantalla "Pago con QR"
    Cuando todos generan un código QR al mismo tiempo
    Entonces el 95% de los códigos QR se genera en menos de 3 segundos
    Y la tasa de error es menor al 1%
    Y cada jugador recibe un código QR único

  @performance_path @critical @regression @supuesto
  Escenario: CP29 - Pagos simultáneos acreditados a un mismo jugador
    Dado que el jugador tiene un saldo de S/0.00
    Y generó dos códigos QR por S/100.00 cada uno
    Cuando ambos códigos QR se pagan al mismo tiempo
    Entonces su saldo se actualiza a S/200.00
    Y ambos depósitos quedan en estado "Exitoso"
