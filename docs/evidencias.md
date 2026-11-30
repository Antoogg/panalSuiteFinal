# Evidencias de verificación local

Proyecto verificado desde **C:\PanalFinal\panalSuiteFinal**. Entorno de prueba Android **Pixel_7** y bases H2 aisladas de los datos de demostración.

## Compilación y pruebas

| Comprobación | Resultado observado |
| --- | --- |
| Android debug | Gradle completó assembleDebug. |
| Android release | Gradle completó assembleRelease y la revisión de lint vital. |
| Pruebas unitarias Android | 62 aprobadas, sin fallos ni omisiones. |
| Pruebas unitarias de user-service | 2 aprobadas. |
| Pruebas unitarias de ticket-service | 3 aprobadas. |
| Pruebas instrumentadas en Pixel 7 | 6 aprobadas mediante AndroidJUnitRunner. |
| Firma del release local | Esquema APK v2 válido, un firmante. |
| Instalación del release local | ADB informó Success en Pixel 7. |

La repetición del control ejecutó 67 pruebas unitarias y 6 instrumentadas. Las 73 aprobaron, con 0 fallidas. Los resultados unitarios se generan en **app/build/test-results/testDebugUnitTest** y en **backend/<servicio>/target/surefire-reports**. El ejecutor instrumentado informó **OK (6 tests)**. La salida original se conserva en el [registro de verificación del APK](evidencias/verificacion-apk.txt).

## Cobertura

| Alcance | Líneas | Ramas | Instrucciones |
| --- | ---: | ---: | ---: |
| Lógica móvil en ViewModels, repositorios, modelos y mapeadores | 356/396 (89,90%) | 87/102 (85,29%) | 1863/2112 (88,21%) |
| Módulo Android completo del informe JaCoCo | 436/3060 (14,25%) | 87/606 (14,36%) | 2269/21327 (10,64%) |

El alcance lógico incluye todos los archivos y líneas ejecutables de esos cuatro paquetes. El informe completo incluye también composición visual, navegación, infraestructura de Android y clases generadas por Room. No se configuraron exclusiones nuevas. Los contadores se pueden comprobar en **app/build/reports/coverage/test/debug/report.xml**.

## Pruebas funcionales

- Ambos servicios arrancaron y entregaron su especificación OpenAPI. Se autenticaron los cinco roles y se comprobó que la revocación invalida la sesión.
- Sobre la API de solicitudes se verificaron creación, consulta, asignación, transiciones de estado, comentario y eliminación. Un formulario inválido devolvió 400, una solicitud sin sesión 401, una acción no permitida 403 y una transición incorrecta 409. Tras eliminar el dato, consultarlo devolvió 404.
- Después de reiniciar el servicio de solicitudes se recuperaron el estado final, el responsable y el comentario desde H2.
- En Android se verificó el formulario de inicio de sesión, el acceso como solicitante y supervisor, la validación del formulario de solicitud y el CRUD desde la interfaz. Se comprobó el dato en el servidor, incluido el 404 después de eliminar. También se comprobó que la lista se refresca al abrirla, se guardó una foto tomada con la cámara del emulador y se importó una imagen real desde el selector nativo. Una consulta de solo lectura a Room recuperó la referencia y se comprobó que su SHA-256 coincide con la captura original de la solicitud actualizada. Android también registró un aviso en el canal de solicitudes. Consulta el [registro de galería y notificaciones](evidencias/galeria-y-notificaciones.txt). El panel gerencial se mostró después de iniciar sesión con el rol de Gerencia.
- El emulador mostró que no se pudieron cargar los indicadores. La ruta **https://mindicador.cl/api** resolvió DNS y completó TCP y TLS, pero agotó 12 segundos sin recibir bytes ni código HTTP. La ruta **/api/uf** presentó un fallo TLS en otra solicitud y el subdominio **www** cerró sin respuesta HTTP. El origen del fallo no quedó confirmado. Falta registrar una respuesta exitosa y capturar la tarjeta con datos reales.

Capturas y video del emulador registrados durante el ensayo:

- [Validación del formulario](evidencias/formulario-validado.png)
- [Solicitud creada desde Android](evidencias/solicitud-creada.png)
- [Responsable y estado actualizados](evidencias/solicitud-actualizada.png)
- [Foto guardada desde la cámara](evidencias/evidencia-camara.png)
- [Panel de Gerencia](evidencias/panel-gerencia.png)
- [Grabación de la navegación al detalle](evidencias/transicion-a-detalle.mp4)

## Firma y entrega

El release de comprobación está en **app/build/outputs/apk/release/app-release.apk**. Se firmó con una llave académica temporal y se verificó sin publicar datos privados. Antes de entregar queda decidir qué llave académica conservará el equipo y acordar con el docente cómo presentar el material de firma sin exponerlo en GitHub.

El historial local conserva el commit **b4931fd** como último commit. Las evidencias de contribución por autora están en [la guía de defensa](defensa.md) y en el [historial local](evidencias/historial-local.txt). La API pública de GitHub respondió HTTP 200 para el repositorio y 404 para la rama integracion-final. Publicar la versión final y entregar en AVA quedan pendientes de autorización y del plazo oficial. El commit local **9ed772b** contiene la contraseña de demostración retirada del código actual. Es alcanzable desde **integracion-final** y **feature/usuarios-api**. En la comprobación pública, GitHub solo listó **main**, que no contiene ese commit. La revisión por patrones no detectó llaves privadas, tokens de proveedores ni archivos de firma en los 44 commits revisados. Antes de publicar, invalida cualquier uso de la contraseña anterior y acuerda cómo entregar la evidencia sin exponer esa versión del historial ni las llaves privadas.
