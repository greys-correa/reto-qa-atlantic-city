# language: es
@login @automatizado
Característica: Inicio de sesión en el Casino Online (Anexo 3)
  Como jugador registrado
  Quiero iniciar sesión desde la cabecera
  Para acceder a mi cuenta

  Antecedentes:
    Dado que el usuario abre el navegador con la URL del casino
    Cuando da clic en Iniciar sesión de la cabecera

  @critical @smoke @regression
  Escenario: Inicio de sesión con credenciales válidas
    Y ingresa su nombre de usuario y contraseña
    Y da clic en el botón Iniciar sesión del formulario
    Entonces la sesión se inicia y la cabecera muestra el botón Depositar

  @regression @campos_obligatorios
  Esquema del escenario: Campos obligatorios: <caso>
    Y ingresa el usuario "<usuario>" y la contraseña "<contrasena>"
    Entonces el botón Iniciar sesión del formulario permanece deshabilitado

    Ejemplos:
      | caso           | usuario     | contrasena |
      | ambos vacíos   |             |            |
      | sin contraseña | UsuarioDemo |            |
      | sin usuario    |             | Clave123   |
