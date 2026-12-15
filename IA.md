# Uso de IA · Tema 3

## Herramientas y alcance

Codex basado en GPT-6.3 Astra, revisó el proyecto base, adaptó la sesión, escribió SQL, backend, interfaz React, pruebas, colecciones y documentación y ejecutó comandos de verificación y Git. GPT Image mediante image_gen generó el logo y la ilustración de piano y guitarra. La herramienta de imagen no informó la versión exacta del modelo.

## Solicitudes del estudiante

> Prompt 1 – Control de versiones y repositorio remoto
Configura el control de versiones del proyecto mediante Git y vincúlalo con un repositorio remoto en GitHub. Realiza un commit inicial con el mensaje base-examen para establecer un punto de referencia antes de implementar las modificaciones.

> Prompt 2 – Análisis de requerimientos e implementación
Analiza el documento IndicacionesExamen.pdf e identifica los requerimientos funcionales y técnicos correspondientes al tema número 3. Adapta la estructura y funcionalidad del proyecto existente para cumplir con todas las especificaciones establecidas en el documento.

> Prompt 3 – Diseño e implementación del frontend
Desarrolla una interfaz de usuario moderna, intuitiva y responsiva, con una identidad visual relacionada con la temática musical. Utiliza GPT Image para generar el logotipo y los recursos gráficos necesarios, siempre que la herramienta esté disponible, manteniendo una estética coherente en toda la aplicación.

> Prompt 4 – Documentación del código y conexión a la base de datos
Incorpora comentarios breves y descriptivos en las secciones relevantes del código para facilitar su comprensión y mantenimiento. Configura la conexión con la base de datos PostgreSQL denominada AcademiaMusica, administrada mediante pgAdmin 4. Gestiona las credenciales de conexión de forma segura, evitando su exposición en el código fuente y en el repositorio de GitHub.
Se omite la contraseña de la base de datos por motivos de seguridad.

## Cambios y limitaciones observados

El estudiante precisó la base real y pidió comentarios cortos. Codex cambió la URL inicial de academia a AcademiaMusica y separó las credenciales del repositorio. El proyecto base declara ErrorResponse. La clase ApiError añadida traduce excepciones al formato existente.

El primer manejo generado de la sesión al cargar React provocó una advertencia de oxlint por actualizar estado desde un efecto. Codex modificó el efecto para recuperar la sesión de forma asíncrona y cancelar la consulta al desmontar. La revisión posterior pasó. Otro problema fue intentar pruebas antes de que Tomcat escuchara en 8080. Se repitieron después del arranque.

## Verificación ejecutada por Codex

- PostgreSQL 18 con psql. Se ejecutaron los scripts en una instancia temporal y en AcademiaMusica inicialmente vacía. Se insertaron cinco cursos, cinco inscripciones y dos cuentas de demostración.
- Maven ejecutó AcademiaMusicaApplicationTests con una prueba de contexto sin fallos. npm ejecutó build y lint.
- verificar.py contra el puerto 8080 comprobó el listado, creación con Location, consulta, edición y eliminación. Se obtuvieron 400 por cédula, 401 sin sesión, 403 al eliminar como secretaria, 404 para id ausente y 409 por cupo lleno en alta y edición y por código duplicado. Se registró una inscripción gratuita y se comprobó que una retirada puede ir a un curso lleno.
- Con la misma sesión se obtuvo el WSDL y se consultó INS-0001 por SOAP, con Ana Vega y Piano individual. INS-9999 devolvió SOAP Fault de cliente con HTTP 500. Las pruebas fueron por HTTP con Python. No se ha comprobado manualmente la importación en Postman ni en SoapUI.

## Autoría individual

El estudiante indicó el tema, la identidad musical, la base y el estilo de comentarios. El código de partida consta en base-examen. No hay evidencia en esta sesión de código nuevo escrito sin IA ni de ediciones manuales del estudiante a las propuestas. Las correcciones anteriores las realizó Codex. La defensa oral, las comprobaciones personales y el cambio en vivo corresponden al estudiante.
