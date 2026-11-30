# Defensa individual de PanalSuite

## Demo de 10 minutos

| Tiempo aproximado | Acción |
| --- | --- |
| 0–2 min | Abrir los diagramas, explicar las capas y señalar dónde se guardan las solicitudes y fotos. |
| 2–5 min | Iniciar sesión, provocar una validación, crear una solicitud, consultarla, asignarla y actualizar su estado. Mostrar comentarios y eliminación con una solicitud de prueba. |
| 5–6 min | Mostrar Room, cámara o galería, notificación local, animación e indicadores económicos. |
| 6–8 min | Explicar la comunicación entre los servicios y ejecutar una prueba representativa. |
| 8–10 min | Mostrar evidencia de firma y commits propios. Explicar un problema real y la solución aplicada. |

Prepara el entorno antes de empezar. Usa este guion para practicar sin IA y sin diapositivas. La ronda de preguntas puede incluir un cambio funcional en vivo.

## Antonella González

- **Usuarios y sesiones.** Usa los commits **88f8fb** y **e3747aa** para explicar cómo el servicio crea, valida y revoca una sesión y cómo responde la app.
- **Indicadores y Gerencia.** Usa **8725fd6**, **691502b** y **e3df0c0** para explicar Retrofit, el ViewModel, la tarjeta y las pruebas. Recorre un caso de error de la API externa.
- **Integración.** Usa **07e9358** y **b4931fd** para explicar el ensamblaje de componentes compartidos y la configuración Gradle.
- **Prueba para practicar.** Ejecuta **LoginViewModelTest** o **SessionServiceTest** y explica la dependencia simulada o el cambio de estado de la sesión.

## Ingrid Castellanos

- **Solicitudes.** Usa **d99f6a5**, **f7d7884** y **b1c9790** para explicar la ruta desde Retrofit al controlador y la escritura en H2 antes de actualizar Room.
- **Interfaz y recursos nativos.** Usa **3532d31**, **d1e26b1** y **77d7a03** para mostrar creación, detalle, evidencias y notificaciones.
- **Pruebas y firma.** Usa **6345d3d**, **b6b45c1** y **0a75a7c** para explicar cómo se comprueban los permisos y cómo se configura el APK.
- **Prueba para practicar.** Ejecuta **TicketRepositoryTest** y explica cómo comprueba que la copia local cambia después de la respuesta del servidor.

## Ejercicios de modificación en vivo

Ejecuten cada ejercicio solo en un entorno de práctica. Cada estudiante debe poder explicar primero qué archivo cambia y cómo se comprobará el dato persistido.

1. **Descripción mínima de una solicitud.** Cambia el mínimo de 10 a 12 caracteres en la validación de Android y en las validaciones del DTO y servicio. Prueba que una descripción válida para el límite anterior queda rechazada y que otra con 12 o más caracteres se guarda y aparece al volver a consultar.
2. **Límite del comentario.** Consulta el límite actual de **CreateCommentRequest**. Cámbialo en el backend y aplica el mismo límite al flujo de comentarios de Android. Entra como resolutor, comprueba ambos lados del límite y vuelve a listar los comentarios guardados. Añade o ajusta una prueba unitaria que ejercite el nuevo límite.

## Seguimiento de la rúbrica

| Parte e indicador | Peso | Estado |
| --- | ---: | --- |
| A · IE 3.1.1 Interfaz y flujos | 15% | Login, formularios, navegación, foto de cámara y panel gerencial comprobados. Galería verificada por archivo y referencia Room. Android registró una notificación local. |
| A · IE 3.1.2 Microservicios | 15% | Ambos servicios arrancaron. OpenAPI, roles y persistencia H2 comprobados. |
| A · IE 3.1.3 CRUD integrado | 15% | CRUD desde Android y persistencia H2 verificados. |
| A · IE 3.1.4 API externa | 15% | Error de consulta observado en Android y por HTTP. Éxito con datos reales pendiente. |
| A · IE 3.2.1 Cobertura | 15% | Informe JaCoCo generado. 356 de 396 líneas del alcance lógico cubiertas (89,90%). |
| A · IE 3.3.1 Firma | 10% | APK v2 de comprobación generado, verificado e instalado. Llave definitiva de entrega pendiente. |
| A · IE 3.3.2 GitHub | 15% | Repositorio público confirmado. 44 commits locales y dos autoras verificados. Rama final aún no visible públicamente. |
| B · IE 3.1.1 Diagramas y demo | 12% | Diagramas disponibles. Demo pendiente de ensayo. |
| B · IE 3.1.2 Backend | 12% | Rutas y arquitectura documentadas. Explicación individual pendiente de ensayo. |
| B · IE 3.1.3 Cambio en vivo | 40% | Dos ejercicios preparados. Práctica individual pendiente. |
| B · IE 3.2.1 Prueba en vivo | 12% | Pruebas propuestas. Ensayo individual pendiente. |
| B · IE 3.2.2 Calidad | 8% | Ejemplos de reglas, acceso, sesión y persistencia identificados para explicar. |
| B · IE 3.3.1 Proceso de firma | 8% | Flujo documentado. Ensayo individual pendiente. |
| B · IE 3.3.2 Aportes | 8% | Commits seleccionados por autora. Defensa y visibilidad en GitHub pendientes. |


## Entrega y defensa

El encargo grupal pesa 6% y la defensa individual 24% de la asignatura. Una integrante realiza la entrega grupal en AVA. Cada estudiante activa su enlace individual con nombre, número de equipo y proyecto. La versión evaluada debe estar disponible antes de la fecha límite.
