# Hojas de Ruta

Sistema web para la gestión de correspondencia de hojas de ruta en procesos de posgrado. Su objetivo es registrar la recepción de documentos físicos, crear la hoja de ruta correspondiente y mantener la trazabilidad del trámite mediante derivaciones internas entre usuarios responsables.

## Objetivo del proyecto

El proyecto busca que cada documento físico recibido, cuando corresponda a un procedimiento de posgrado, inicie una hoja de ruta que permita:

- registrar formalmente el trámite desde su ingreso;
- derivar el documento entre responsables según el procedimiento;
- consultar en qué área o usuario se encuentra actualmente;
- revisar el historial completo de movimientos;
- identificar trámites en proceso, completados o invalidados;
- invalidar hojas de ruta creadas por error.

## Funcionamiento general

El flujo principal del sistema es el siguiente:

1. Se recibe un documento físico.
2. Si el documento corresponde a un trámite de posgrado, el administrador crea una hoja de ruta.
3. La hoja se registra con solicitante, referencia, acción inicial, proveído opcional y usuario destino.
4. Cada usuario responsable deriva la hoja al siguiente usuario según corresponda.
5. El sistema conserva el historial de derivaciones para seguimiento e impresión.
6. Cuando el trámite concluye, la hoja puede marcarse como completada.
7. Si la hoja fue creada por error, puede invalidarse.

La trazabilidad depende de que los usuarios deriven correctamente cada hoja dentro del sistema.

## Reglas de visualización

- Cada usuario visualiza únicamente las hojas de ruta que le fueron derivadas o en las que participó.
- El administrador principal puede ver el listado general completo.
- El administrador puede crear, invalidar y finalizar hojas de ruta.
- Los usuarios destinatarios pueden derivar una hoja mientras esté en proceso.

## Funcionalidades implementadas

- Inicio de sesión con usuarios registrados en base de datos.
- Vista principal con tabla de hojas de ruta.
- Filtros por búsqueda, rango de fechas, estado y acción.
- Creación de nuevas hojas de ruta.
- Derivación entre usuarios.
- Seguimiento del historial de movimientos.
- Impresión de hoja de ruta.
- Finalización de trámites.
- Invalidación de hojas creadas por error.
- Vista separada de hojas invalidadas para administradores.

## Estados de la hoja de ruta

Actualmente el sistema trabaja con estos estados:

- `EN_PROCESO`
- `COMPLETADA`
- `INVALIDADA`

## Stack tecnológico

- Java 17
- Spring Boot 4.0.5
- Spring Web MVC
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- Lombok
- Maven Wrapper

## Estructura del proyecto

```text
src/main/java/com/correspondencia/hojasruta
├── controller    Controladores MVC
├── model         Entidades del dominio
├── repository    Repositorios JPA
├── service       Lógica de negocio

src/main/resources
├── templates     Vistas Thymeleaf
├── static        Recursos estáticos
├── application.properties

database
├── 001_modelo_hojas_ruta.sql
├── 002_usuarios_demo.sql
├── 003_rellenar_numeros_hoja.sql
├── 004_emisor_hoja_ruta.sql
├── 005_gestion_hoja_ruta.sql
└── 006_renumerar_hojas_por_gestion.sql
```

## Modelo funcional principal

Las entidades principales del sistema son:

- `Documento`: representa el documento asociado al trámite.
- `HojaRuta`: representa el registro principal de seguimiento.
- `Derivacion`: almacena cada movimiento del trámite entre usuarios.
- `Usuario`, `Persona` y `Rol`: gestionan acceso, identidad y permisos.

## Requisitos previos

- Java 17
- PostgreSQL
- Maven o uso de `./mvnw`

## Configuración de base de datos

La configuración actual se encuentra en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/correspondencia
spring.datasource.username=postgres
spring.datasource.password=1234
spring.jpa.hibernate.ddl-auto=none
```

Antes de iniciar la aplicación se debe:

1. Crear la base de datos `correspondencia`.
2. Ejecutar los scripts SQL de la carpeta `database`.
3. Verificar que existan las tablas y usuarios de prueba.

Ejemplo básico en PostgreSQL:

```sql
CREATE DATABASE correspondencia;
```

Luego ejecutar, en orden, los scripts necesarios del directorio `database/`.

## Usuarios de prueba

El script `database/002_usuarios_demo.sql` crea usuarios base:

- Administrador:
  `usuario: admin`
  `password: admin123`
- Funcionario:
  `usuario: usuario`
  `password: usuario123`

## Ejecución del proyecto

Con Maven Wrapper:

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en:

```text
http://localhost:8080/login
```

## Pantallas principales

- `/login`: autenticación de usuarios.
- `/sistema/hojas`: listado principal de hojas de ruta.
- `/sistema/hojas/nueva`: formulario de creación.
- `/sistema/hojas/{id}/derivar`: formulario para derivación.
- `/sistema/hojas/{id}/seguimiento`: historial del trámite.
- `/sistema/hojas/{id}/imprimir`: vista de impresión.
- `/sistema/hojas/invalidadas`: listado de hojas invalidadas.

## Observaciones

- El sistema está orientado al seguimiento de trámites iniciados a partir de documentos físicos.
- La correcta trazabilidad depende del registro oportuno de cada derivación.
- La configuración actual usa credenciales de base de datos fijas para desarrollo local.
- `spring.jpa.hibernate.ddl-auto=none` implica que la estructura de base de datos debe existir previamente.

## Posibles mejoras futuras

- Cifrado de contraseñas.
- Validaciones de formularios y reglas de negocio más estrictas.
- Auditoría de recepción y confirmación de entrega.
- Notificaciones internas por nuevas derivaciones.
- Reportes estadísticos por estado, usuario o gestión.
- Gestión de permisos más granular.

