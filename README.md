# EJERCICIOPRACTICO2_JEZRAEL — Cine Luciérnaga

Caso Práctico 2 · Desarrollo de Aplicaciones Web y Patrones · Universidad Fidélitas.
Aplicación web para consultar la cartelera, contactar al cine, reservar entradas y administrar películas, funciones y usuarios.

**Tecnologías:** Java 17 · Spring Boot 4.1.2 (Web MVC, Data JPA, Security, Validation, Thymeleaf) · MySQL 8.0+ · Bootstrap 5.3 · Maven.

## Requisitos
- JDK 17 o superior (NetBeans trae uno).
- Maven 3.9+ (NetBeans trae uno; opcional si solo usa el IDE).
- MySQL Server 8.0+ y MySQL Workbench.
- Conexión a internet al abrir las vistas (Bootstrap y los íconos se cargan desde CDN; el tráiler usa un iframe de YouTube).

## 1. Importar `cine.sql` en MySQL Workbench
El script [`database/cine.sql`](database/cine.sql) (el del anexo, sin cambios) ejecuta `CREATE DATABASE cine`, así que
**falla si el esquema ya existe y nunca debe ejecutarse para "reemplazar" uno con datos**. Primero compruebe:

```sql
SHOW DATABASES LIKE 'cine';
```

**A. No devuelve filas (instalación nueva):**
1. En Workbench: **File → Open SQL Script…** y elija `database/cine.sql`.
2. Ejecute todo con el rayo (**Execute**). Crea el esquema `cine`, las tablas y los datos de prueba.
3. Compruebe: `SELECT * FROM cine.usuario;` debe devolver 2 filas.

**B. Devuelve `cine` (ya existe y puede tener datos suyos): no lo borre.** Elija una opción:
- **Usar lo que ya tiene:** no importe nada; solo ejecute la app (sección 3) y compruebe con `SHOW TABLES FROM cine;`
  que existen `rol`, `usuario`, `pelicula`, `funcion` y `reserva`. Si faltan tablas o columnas, `ddl-auto=validate`
  detendrá el arranque con un error claro y no modificará nada.
- **Probar en un esquema aparte (recomendado):** cree una copia del script con otro nombre; el original no se toca.
  ```powershell
  (Get-Content database/cine.sql -Raw -Encoding UTF8) `
      -replace 'CREATE DATABASE cine ', 'CREATE DATABASE cine_prueba ' `
      -replace 'USE cine;', 'USE cine_prueba;' |
      Set-Content database/cine_prueba.sql -Encoding UTF8
  ```
  Abra `cine_prueba.sql` en Workbench, ejecútelo y, antes de correr la app, defina `DB_NAME=cine_prueba` (sección 2).
  Para entregar el proyecto, borre `cine_prueba.sql` o no lo suba a GitHub.
- **Si de verdad quiere recrear `cine`:** haga primero una copia de seguridad con **Server → Data Export**
  (esquema `cine`, *Export to Self-Contained File*) y verifique que el archivo se creó. Solo entonces ejecute
  `DROP DATABASE cine;` y el script.

## 2. Credenciales de la base (variables de entorno)
El proyecto **no guarda contraseñas**. `application.properties` lee:

| Variable | Obligatoria | Valor por defecto |
|---|---|---|
| `DB_USER` | sí | `root` |
| `DB_PASSWORD` | sí | *(vacía)* |
| `DB_HOST` | no | `localhost` |
| `DB_PORT` | no | `3306` |
| `DB_NAME` | no | `cine` |

**En NetBeans:** clic derecho en el proyecto → **Properties → Actions → Run project → Set Properties** y agregue una línea por variable:
```
Env.DB_USER=root
Env.DB_PASSWORD=su_clave_de_mysql
```
(Si su NetBeans no acepta `Env.`, defina las variables en Windows —*Editar las variables de entorno del sistema*— y reinicie NetBeans.)

**En PowerShell:**
```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "su_clave_de_mysql"
mvn spring-boot:run
```

## 3. Ejecutar
- **NetBeans:** abra la carpeta que contiene `pom.xml`. En **Properties → Actions → Run project**, configure **Execute Goals** con `spring-boot:run` y agregue las variables de MySQL en **Set Properties**. Luego seleccione **Run Project** (F6).
- **Consola:** `mvn spring-boot:run`

La aplicación escucha en el **puerto 93**: <http://localhost:93>

`spring.jpa.hibernate.ddl-auto=validate`: Hibernate solo verifica que las entidades coincidan con `cine.sql`; nunca modifica tablas.

## Cuentas de prueba (contraseña local: `Cine2026!`)
| Rol | Correo | Entra a |
|---|---|---|
| ADMIN | `admin@cine.example` | Panel `/admin` |
| USUARIO | `usuario@cine.example` | Cartelera y *Mis reservas* |

El registro público (`/registro`) crea siempre cuentas con rol USUARIO.

## Estructura
```
com.jezrael.cine
├── domain        Rol, Usuario, Pelicula, Funcion, Reserva (entidades JPA)
├── repository    interfaces Spring Data JPA (3 consultas de cartelera en FuncionRepository)
├── service       interfaces de la lógica de negocio
├── serviceimpl   implementaciones (@Service) y carga de usuarios para Spring Security
├── controllers   controladores web (públicos, reservas y administración)
├── config        SecurityConfig y atributos globales de las vistas
├── dto           formularios validados y modelos de vista
└── exception     errores de negocio

resources/templates   plantilla/base.html (encabezado, menú, pie) + vistas Thymeleaf
database/cine.sql     esquema y datos de prueba
```

## Reglas de negocio importantes
- **Cartelera pública:** funciones futuras y activas de películas activas. Los filtros (rango de fechas, género, título parcial) usan tres consultas JPA y **siempre** aplican esas reglas.
- **Reservas:** cantidad positiva; función disponible; la suma de entradas `CONFIRMADA` nunca supera la capacidad. Se valida dentro de una transacción que bloquea la fila de la función (`SELECT … FOR UPDATE`), por lo que dos solicitudes simultáneas por el último cupo no pueden ganar ambas.
- **Cancelación:** solo el titular y solo antes del inicio. La reserva se conserva con estado `CANCELADA` y el cupo queda libre.
- **Titularidad:** el correo del titular siempre sale de la sesión; una reserva ajena responde 404 aunque se cambie el ID en la URL.
- **Edición de funciones:** la capacidad no puede quedar por debajo de las entradas confirmadas.
- **Desactivar, no borrar:** usuarios, películas y funciones se desactivan; el historial de reservas se conserva.
- **Cuentas desactivadas** no pueden iniciar sesión. Contraseñas con BCrypt.

## Pruebas
```powershell
mvn test                                   # reglas de reservas (sin base de datos)

# Pruebas contra MySQL real: concurrencia y límites de SMALLINT UNSIGNED (0–65535).
# Use una base de PRUEBA (por ejemplo cine_prueba con DB_NAME): crean y borran sus propias filas "IT-...".
$env:CINE_IT_DB = "true"
mvn test -Dtest=ReservaConcurrenciaIT
```

## Subir a GitHub
```powershell
git init -b main
git add .
git commit -m "Cine Luciérnaga - Caso Práctico 2"
git remote add origin https://github.com/<su-usuario>/EJERCICIOPRACTICO2_JEZRAEL.git
git push -u origin main
```
El `.gitignore` excluye `target/`, `nbproject/private/` y archivos `.env`. Antes de subir, confirme que `git status` no muestra contraseñas ni tokens.
