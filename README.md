# PanalSuite

PanalSuite sirve para gestionar las solicitudes internas de Panalbit. En la app se pueden crear solicitudes, asignar responsables, cambiar el estado, agregar comentarios y adjuntar fotos. Gerencia puede consultar un resumen.

**Integrantes:** Antonella González e Ingrid Castellanos.

## Funcionalidades y permisos

| Rol | Acciones principales |
| --- | --- |
| Solicitante | Crear solicitudes y consultar las propias. |
| Resolutor | Consultar solicitudes, actualizar estados, comentar y adjuntar evidencias. |
| Supervisor | Crear, consultar, asignar, actualizar y eliminar solicitudes. Puede adjuntar evidencias. |
| Administrador | Crear, consultar, asignar, actualizar y eliminar solicitudes. Puede adjuntar evidencias. |
| Gerencia | Consultar solicitudes y revisar el panel gerencial. |

Una solicitud pasa de Pendiente a En Proceso y luego a Resuelto. Room guarda una copia de las solicitudes y los comentarios. Las fotos y las notificaciones quedan en el dispositivo. La tarjeta económica consulta mindicador.cl.

## Diagramas

[Arquitectura y flujo de una solicitud (PDF)](docs/PanalSuite_diagramas.pdf)

| Tecnología | Función |
| --- | --- |
| Kotlin, Jetpack Compose y Material 3 | Lenguaje y componentes de la interfaz Android. |
| ViewModel, corrutinas y Flow | Separan el estado de pantalla y las operaciones asíncronas. |
| Room | Persiste datos locales y emite cambios a las pantallas. |
| Retrofit, OkHttp y Gson | Envía solicitudes HTTP y convierte respuestas JSON. |
| Spring Boot, Spring Data JPA y H2 | Exponen los endpoints, aplican reglas y guardan datos de cada servicio. |
| Swagger/OpenAPI | Permite consultar los contratos y probar endpoints. |
| JUnit, MockK y JaCoCo | Ejecutan pruebas unitarias, simulan dependencias y miden cobertura. |
| AndroidX Test | Ejecuta las pruebas instrumentadas de Room en Android. |
| Gradle, Maven, Git y GitHub | Compilación de Android y backend, historial y colaboración. |

## Endpoints

| Servicio | Método y ruta | Función |
| --- | --- | --- |
| Usuarios | POST /v1/auth/login | Inicia sesión. |
| Usuarios | GET /v1/auth/me | Valida la sesión y devuelve identidad y rol. |
| Usuarios | POST /v1/auth/logout | Revoca la sesión. |
| Usuarios | GET /v1/users?role=RESOLVER | Lista usuarios con filtro de rol opcional. |
| Solicitudes | GET /v1/tickets | Lista solicitudes visibles para el rol, con filtros opcionales. |
| Solicitudes | POST /v1/tickets | Crea una solicitud. |
| Solicitudes | GET /v1/tickets/{id} | Consulta el detalle. |
| Solicitudes | PATCH /v1/tickets/{id}/status | Cambia el estado. |
| Solicitudes | PATCH /v1/tickets/{id}/responsible | Asigna un responsable. |
| Solicitudes | DELETE /v1/tickets/{id} | Elimina la solicitud y sus comentarios. |
| Solicitudes | GET /v1/tickets/{id}/comments | Lista comentarios. |
| Solicitudes | POST /v1/tickets/{id}/comments | Agrega un comentario. |
| mindicador.cl | GET https://mindicador.cl/api | Consulta los indicadores económicos. |

Swagger está disponible en http://localhost:8082/swagger-ui.html y http://localhost:8081/swagger-ui.html tras arrancar los respectivos servicios.

## Ejecución local

1. Usa JDK 17 y Maven para los servicios. En una terminal dentro de **backend/user-service**, ejecuta **mvn spring-boot:run**. En una base nueva, configura **PANAL_DEMO_PASSWORD** para ese proceso antes de arrancar. Usa una contraseña de demostración privada. Espera el puerto 8082.
2. En otra terminal dentro de **backend/ticket-service**, ejecuta **mvn spring-boot:run**. Espera el puerto 8081. Por defecto, cada servicio guarda su base H2 en su propia carpeta **data**.
3. Abre la raíz en Android Studio. El Wrapper usa Gradle 9.5.0 y el proceso de Gradle solicita JDK 25. Instala la plataforma Android 37 con el SDK Manager y selecciona un emulador.
4. Ejecuta **app** en modo debug. Android llega al host por **10.0.2.2**. Usa las cuentas de demostración provistas por el equipo por un canal privado.

## Pruebas y cobertura

Desde la raíz, en PowerShell:

~~~powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:createDebugUnitTestCoverageReport
.\gradlew.bat :app:connectedDebugAndroidTest
mvn -f backend/user-service/pom.xml test
mvn -f backend/ticket-service/pom.xml test
~~~

El informe está en **app/build/reports/coverage/test/debug/index.html**. Para la rúbrica medimos toda la lógica de ViewModels, repositorios, mapeadores y modelos. El informe también muestra la cobertura del módulo completo.

## APK firmado

La configuración release lee cuatro propiedades Gradle locales: **PANAL_KEYSTORE**, **PANAL_STORE_PASSWORD**, **PANAL_KEY_ALIAS** y **PANAL_KEY_PASSWORD**. Mantén los valores y el archivo de firma fuera de Git y usa una llave académica.

1. Configura las propiedades en el perfil local de Gradle.
2. Ejecuta **.\gradlew.bat :app:assembleRelease** desde la raíz.
3. Verifica el APK resultante con **apksigner verify --verbose** del Android SDK y comprueba que se instala en el emulador.
4. Guarda una captura de la verificación y del archivo académico sin mostrar datos privados. El APK de prueba pasó la verificación v2 y se instaló en el Pixel 7. La firma definitiva sigue pendiente. Consulta las [evidencias](docs/evidencias.md).

## Preparación de la defensa

Consulta [la guía individual, ejercicios y estado de la rúbrica](docs/defensa.md).

Consulta la [organización de la entrega](docs/entrega.md) para revisar los archivos de AVA y GitHub.
