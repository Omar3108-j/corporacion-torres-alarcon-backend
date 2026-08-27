# Corporacion Torres Alarcon Backend

Backend Spring Boot del proyecto independiente de Corporacion Torres y Alarcon.

## Base de datos

La aplicación espera una base MySQL vacía llamada `torres_alarcon_db`. Flyway crea y versiona las tablas al iniciar. Hibernate solo valida el esquema y no lo actualiza automáticamente.

La base debe crearse manualmente antes del primer inicio. No se debe reutilizar ni modificar `wg_goicha_db`.

## Variables de entorno

- `DATABASE_URL` (valor local habitual: `jdbc:mysql://localhost:3306/torres_alarcon_db`)
- `DATABASE_USERNAME`
- `DATABASE_PASSWORD`
- `CLOUDINARY_CLOUD_NAME`
- `CLOUDINARY_API_KEY`
- `CLOUDINARY_API_SECRET`
- `CLOUDINARY_FOLDER` (opcional; por defecto `torres-alarcon/productos`)
- `APP_UPLOAD_DIR` (opcional)
- `CORS_ALLOWED_ORIGINS` (opcional; lista separada por comas, por defecto `http://localhost:5173`)
- `JWT_SECRET` (obligatoria; mínimo 32 bytes)
- `JWT_EXPIRATION_MS` (opcional; por defecto 8 horas)
- `APP_ADMIN_USERNAME`, `APP_ADMIN_PASSWORD`, `APP_ADMIN_NAME`, `APP_ADMIN_EMAIL` (creación inicial opcional)
- `PORT` (opcional; por defecto `8080`)

No se deben registrar contraseñas ni credenciales reales en Git.

## Administrador inicial

Si `usuarios` está vacía, el arranque crea un administrador únicamente cuando las cuatro variables `APP_ADMIN_*` están definidas. La contraseña se persiste con BCrypt y ninguna credencial tiene valor predeterminado. Después del primer arranque, retire esas variables del entorno si ya no son necesarias.

## Ejecución local

El archivo `application-local.properties`, ubicado en la raíz del backend, se importa de
forma opcional y contiene únicamente la configuración local que no debe versionarse. Esto
permite iniciar `TorresAlarconBackendApplication` directamente con **Run** desde IntelliJ.
El archivo está excluido por `.gitignore` y no se incluye en el JAR.

En producción el archivo no existe y `JWT_SECRET` continúa obteniéndose de la variable de
entorno configurada en la VPS.

También puede iniciarse localmente desde Maven:

```powershell
.\mvnw.cmd spring-boot:run
```

## Migraciones

Las migraciones se encuentran en `src/main/resources/db/migration`. La migración `V1__initial_schema.sql` crea únicamente la estructura inicial vacía.

## Tests

```powershell
.\mvnw.cmd test
```

Los tests utilizan H2 en memoria en modo MySQL. No requieren ni deben acceder a una base MySQL local o productiva.

## Frontend

Desde `corporacion-torres-alarcon-frontend`:

```powershell
npm install
npm run dev
```
