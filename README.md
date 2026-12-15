# Compás · Academia de música

Tema 3 de Lenguajes de Programación II. El módulo está en `edu.org.academiamusica.inscripciones` y la pantalla en [Inscripciones](http://localhost:5173/inscripciones).

## Instalar en otro equipo

Se necesitan JDK 17 o superior, Maven, Node compatible con Vite 8 y PostgreSQL con pgcrypto. En pgAdmin crea la base **AcademiaMusica** y abre su herramienta de consultas. En una base vacía ejecuta una sola vez `bd.sql` y después `usuarios-demo.sql`. El segundo script es solo para desarrollo local. No vuelvas a crear las tablas si ya existen.

Crea `academia-local.properties` en la raíz, excluido de Git, con DB_PASSWORD y ACADEMIA_PEPPER. Esta última clave debe ser aleatoria y tener al menos 32 bytes. En PowerShell, solo para la primera instalación y antes del primer inicio de sesión, puedes usar

```powershell
if (!(Test-Path academia-local.properties)) {
  $clave = Read-Host 'Clave de PostgreSQL'
  $pepper = [guid]::NewGuid().ToString()
  [IO.File]::WriteAllText("$PWD/academia-local.properties", "DB_PASSWORD=$clave`nACADEMIA_PEPPER=$pepper`n")
}
mvn test
mvn spring-boot:run
```

Conserva el archivo. Al iniciar sesión, la base migra el hash BCrypt inicial a BCrypt con pepper. Si lo pierdes, las cuentas migradas no podrán iniciar sesión. Por defecto se usa postgres en localhost, puerto 5432. DB_USER y DB_URL permiten cambiar esos valores.

En otra terminal desde la raíz

```powershell
npm.cmd --prefix frontend ci
npm.cmd --prefix frontend run dev
```

Abre http://localhost:5173/inscripciones. El proxy de Vite envía las solicitudes al puerto 8080.

| Rol | Usuario | Clave local |
|---|---|---|
| ADMIN | admin | ClaveAdmin26! |
| SECRETARIA | secretaria | ClaveMusic26! |

## Demostración

1. Inicia sesión. Selecciona Nueva inscripción y escribe INS-0010, un nombre, diez dígitos, fecha, valor 0 y estado ACTIVA. Una cédula corta debe bloquear Guardar.
2. Elige Piano individual. Ana ya ocupa el único cupo. Debe responder 409. Cambia a Guitarra acústica y guarda. Edita la inscripción, pásala a RETIRADA y elimínala con admin.
3. Importa Academia.postman_collection.json. Ejecuta en orden con el almacén de cookies vacío y la semilla original. Se guarda el id creado y se elimina al terminar. La colección cierra la sesión al final. El login POST /api/v1/auth/login recibe username y password en JSON. Envía X-Restaurante-Request con valor 1 en las mutaciones REST y conserva la cookie JSESSIONID.
4. REST usa GET /api/v1/cursos, GET y POST /api/v1/inscripciones, GET, PUT y DELETE /api/v1/inscripciones/{id}. El POST devuelve 201 y Location. Se esperan 400 por formato, 401 sin sesión, 403 por rol, 404 por id desconocido y 409 por cupo o código duplicado.
5. Vuelve a iniciar sesión en Postman. Copia solo el valor de JSESSIONID a la propiedad de proyecto sesion en Academia-soapui-project.xml importado en SoapUI. Comprueba en Headers que se envíe Cookie con JSESSIONID y ese valor. Ejecuta INS-0001 e INS-9999. Se esperan datos y un SOAP Fault respectivamente. El contrato está en src/main/resources/inscripciones.wsdl y en http://localhost:8080/soap/inscripciones?wsdl con sesión. Desde el navegador autenticado por Vite también puedes usar http://localhost:5173/soap/inscripciones?wsdl.
6. Para repetir los casos por HTTP instala requests con `python -m pip install requests` y ejecuta `python verificar.py` con el backend activo. Reserva INS-9876 para esta prueba y conserva la semilla original.

## Decisiones

El controlador depende de InscripcionService, igual que SOAP. GestionInscripciones bloquea la fila del curso antes de contar activas en la misma transacción. Al editar, excluye el id actual para evitar contar dos veces al estudiante. La FK y UNIQUE protegen la integridad incluso si llegan altas simultáneas. ErrorResponse es el formato de errores del proyecto base y ApiError lo reutiliza.

La interfaz oculta Eliminar a Secretaría. El filtro comprueba la sesión y el rol antes de ejecutar la solicitud. Los módulos de restaurante heredados quedan fuera del escaneo de la academia.

