# AGENT.md

## Resumen técnico

`hojasruta` es una aplicación web MVC construida con Spring Boot para gestionar correspondencia interna y flujo documental. El sistema modela documentos administrativos, su registro inicial y sus derivaciones entre responsables, con el objetivo de mantener trazabilidad operativa.

Actualmente el repositorio implementa una versión base del dominio, centrada en:

- creación de documentos
- derivación entre usuarios mediante IDs directos
- consulta del historial de derivaciones

## Stack actual

- Java 17
- Spring Boot 4.0.5
- Spring Web MVC
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- Lombok
- Maven Wrapper (`./mvnw`)

Archivo de configuración principal:

- `src/main/resources/application.properties`

Configuración observada:

- base de datos PostgreSQL `correspondencia`
- `spring.jpa.hibernate.ddl-auto=none`
- SQL visible en consola con `spring.jpa.show-sql=true`

## Regla de trabajo para agentes

No ejecutar validaciones automáticas de compilación ni pruebas como paso por defecto.

Esto incluye:

- no correr `./mvnw compile`
- no correr `./mvnw test`
- no correr verificaciones equivalentes de build

Si se requiere validación, debe solicitarse explícitamente.

## Estructura del proyecto

- `src/main/java/com/correspondencia/hojasruta/model`
  Contiene entidades JPA.
- `src/main/java/com/correspondencia/hojasruta/repository`
  Contiene repositorios JPA.
- `src/main/java/com/correspondencia/hojasruta/service`
  Contiene lógica de aplicación.
- `src/main/java/com/correspondencia/hojasruta/controller`
  Controladores MVC para vistas Thymeleaf.
- `src/main/resources/templates`
  Vistas HTML.

## Arquitectura actual

El proyecto sigue una separación clásica por capas:

1. `controller`
   Recibe requests HTTP, arma el `Model` y resuelve vistas.
2. `service`
   Ejecuta lógica de negocio simple.
3. `repository`
   Acceso a datos con Spring Data JPA.
4. `model`
   Entidades persistentes del dominio.

No hay capa DTO, validaciones formales ni manejo explícito de errores de negocio en esta versión.

## Dominio implementado

### Documento

Archivo:

- `src/main/java/com/correspondencia/hojasruta/model/Documento.java`

Tabla:

- `documento`

Campos actuales:

- `idDocumento`
- `referencia`
- `estado`
- `idUsuarioCreador`

Responsabilidad:

- representar el documento base dentro del sistema
- almacenar referencia y estado general
- asociar el documento al usuario creador por ID

Observación técnica:

- `idUsuarioCreador` está modelado como `Long`, no como relación JPA.

### HojaRuta

Archivo:

- `src/main/java/com/correspondencia/hojasruta/model/HojaRuta.java`

Tabla:

- `hoja_ruta`

Campos actuales:

- `idHojaRuta`
- `fechaRegistro`
- `documento`

Relación:

- `@OneToOne` con `Documento`

Responsabilidad:

- representar el registro principal de un documento

Observación técnica:

- aunque la entidad existe, el flujo actual no persiste `HojaRuta` al crear un documento.

### Derivacion

Archivo:

- `src/main/java/com/correspondencia/hojasruta/model/Derivacion.java`

Tabla:

- `derivacion`

Campos actuales:

- `idDerivacion`
- `documento`
- `idRemitente`
- `idDestinatario`
- `fechaEnvio`
- `fechaRecepcion`
- `proveido`
- `estado`

Relación:

- `@ManyToOne` con `Documento`

Responsabilidad:

- modelar cada movimiento del documento entre actores

Observaciones técnicas:

- `idRemitente` e `idDestinatario` están modelados como `Long`, no como relaciones a `Usuario`.
- `fechaRecepcion` existe en el modelo, pero no se usa en el flujo actual.

## Dominio esperado pero aún no implementado

Según el contexto funcional del sistema, todavía faltan entidades o módulos como:

- `Persona`
- `Usuario`
- `Rol`
- `Accion`
- `AccionDerivacion`

Estas piezas son necesarias si se quiere llevar el sistema a un modelo completo de workflow documental.

## Repositorios actuales

### DocumentoRepository

Archivo:

- `src/main/java/com/correspondencia/hojasruta/repository/DocumentoRepository.java`

Tipo:

- `JpaRepository<Documento, Long>`

No define consultas personalizadas actualmente.

### HojaRutaRepository

Archivo:

- `src/main/java/com/correspondencia/hojasruta/repository/HojaRutaRepository.java`

Tipo:

- `JpaRepository<HojaRuta, Long>`

No define consultas personalizadas actualmente.

### DerivacionRepository

Archivo:

- `src/main/java/com/correspondencia/hojasruta/repository/DerivacionRepository.java`

Tipo:

- `JpaRepository<Derivacion, Long>`

Consultas disponibles:

- `findByDocumentoIdDocumento(Long id)`
- `findByDocumentoIdDocumentoOrderByFechaEnvioAsc(Long documentoId)`

Uso actual:

- recuperar historial cronológico de derivaciones por documento

## Servicio actual

Archivo:

- `src/main/java/com/correspondencia/hojasruta/service/HojaRutaService.java`

Métodos implementados:

### `crearHojaRuta(String referencia, Long usuarioId)`

Comportamiento real actual:

- crea una instancia `Documento`
- asigna `referencia`
- asigna estado `"PENDIENTE"`
- asigna `idUsuarioCreador`
- persiste el documento
- retorna el `Documento`

Observación importante:

- el nombre del método sugiere creación de hoja de ruta, pero en realidad solo persiste `Documento`.

### `derivar(Long documentoId, Long remitente, Long destinatario, String proveido)`

Comportamiento:

- busca el documento por ID
- crea una `Derivacion`
- asigna remitente, destinatario, proveído
- asigna estado `"ENVIADO"`
- asigna `fechaEnvio = LocalDateTime.now()`
- persiste la derivación

Limitaciones:

- no actualiza el estado del documento
- no registra recepción
- no valida si remitente y destinatario existen
- no evita auto-derivaciones o derivaciones inválidas

### `obtenerHistorial(Long documentoId)`

Comportamiento:

- recupera las derivaciones ordenadas por `fechaEnvio` ascendente

## Controlador actual

Archivo:

- `src/main/java/com/correspondencia/hojasruta/controller/HojaRutaController.java`

Base path:

- `/sistema`

Endpoints MVC implementados:

### `GET /sistema/nuevo`

Vista:

- `nuevo`

Propósito:

- mostrar formulario para crear documento

### `POST /sistema/crear`

Parámetros:

- `referencia`
- `usuarioId`

Flujo:

- invoca `service.crearHojaRuta(...)`
- redirige a `/sistema/derivar/{idDocumento}`

### `GET /sistema/derivar/{id}`

Vista:

- `derivar`

Modelo:

- `documentoId`

Propósito:

- mostrar formulario de derivación

### `POST /sistema/derivar`

Parámetros:

- `documentoId`
- `remitente`
- `destinatario`
- `proveido`

Flujo:

- invoca `service.derivar(...)`
- redirige a `/sistema/seguimiento/{documentoId}`

### `GET /sistema/seguimiento/{id}`

Vista:

- `seguimiento`

Modelo:

- `historial`
- `documentoId`

Propósito:

- mostrar historial de derivaciones

## Flujo implementado hoy

El flujo realmente soportado por el código es:

1. El usuario abre `/sistema/nuevo`.
2. Registra referencia y `usuarioId`.
3. El sistema crea un `Documento` con estado inicial `PENDIENTE`.
4. El sistema redirige al formulario de derivación.
5. El usuario registra remitente, destinatario y proveído.
6. El sistema crea una `Derivacion` con estado `ENVIADO`.
7. El usuario consulta el historial cronológico del documento.

## Flujo objetivo del negocio

El flujo de negocio completo esperado, todavía no implementado del todo, es:

1. registrar persona
2. registrar usuario y rol
3. crear documento
4. crear hoja de ruta asociada
5. derivar documento
6. registrar acciones por derivación
7. registrar recepción
8. consultar trazabilidad completa

## Inconsistencias o gaps actuales

### 1. La hoja de ruta no se persiste

Existe la entidad `HojaRuta` y su repositorio, pero el servicio no crea una fila en `hoja_ruta`.

Impacto:

- el modelo persistido no coincide con el nombre del servicio ni con el dominio esperado

### 2. Relaciones incompletas

Los campos `idUsuarioCreador`, `idRemitente` e `idDestinatario` están modelados como IDs escalares.

Impacto:

- no hay integridad referencial JPA a nivel del modelo
- el sistema no puede navegar fácilmente entre usuario, persona y rol

### 3. Sin recepción formal

`fechaRecepcion` existe, pero no hay endpoint ni servicio para marcar recepción.

Impacto:

- la trazabilidad está incompleta

### 4. Sin catálogo de acciones

No existe modelado para acciones de negocio como aprobar, observar o revisar.

Impacto:

- el historial solo registra movimientos, no decisiones o eventos funcionales

### 5. Estado del documento subutilizado

El documento inicia como `PENDIENTE`, pero no hay transición posterior.

Impacto:

- el estado global del documento no refleja el progreso real del workflow

### 6. Sin validaciones de entrada

No hay uso de `@Valid`, DTOs ni validaciones de integridad de negocio.

Impacto:

- el sistema puede aceptar datos inconsistentes o incompletos

### 7. Manejo de errores mínimo

`documentoRepo.findById(documentoId).orElseThrow()` lanza excepción genérica si el documento no existe.

Impacto:

- mala experiencia de usuario y poca trazabilidad de errores

## Reglas de negocio recomendadas

Para la siguiente iteración del sistema, asumir estas reglas:

- un `Documento` debe tener exactamente una `HojaRuta`
- un `Documento` puede tener muchas `Derivacion`
- una `Derivacion` debe tener remitente y destinatario válidos
- no debería permitirse derivar un documento inexistente
- debería existir transición explícita entre envío y recepción
- las acciones deben registrarse como eventos auditables
- el estado del documento debe derivarse del flujo real

## Recomendaciones de implementación

### Prioridad alta

1. Persistir `HojaRuta` dentro de `crearHojaRuta(...)`.
2. Modelar `Usuario` y `Rol`.
3. Reemplazar IDs escalares por relaciones JPA donde corresponda.
4. Incorporar endpoint o caso de uso para recepción de derivaciones.
5. Definir estados válidos para `Documento` y `Derivacion`.

### Prioridad media

1. Agregar DTOs para formularios.
2. Incorporar validaciones con Bean Validation.
3. Manejar errores de negocio con excepciones específicas.
4. Agregar pruebas de servicio y controlador.
5. Normalizar nombres de vistas y rutas.

### Prioridad de dominio

1. Crear `Accion`.
2. Crear `AccionDerivacion`.
3. Permitir auditoría detallada por evento.
4. Preparar reportes de seguimiento y bandejas por usuario.

## Convenciones sugeridas para seguir desarrollando

- usar nombres consistentes entre método y comportamiento real
- evitar campos `Long` cuando el dominio requiere relación explícita
- separar claramente estado de documento y estado de derivación
- mantener consultas de historial ordenadas cronológicamente
- centralizar transiciones de estado en servicios, no en controladores

## Comandos útiles

Ejecutar aplicación:

```bash
./mvnw spring-boot:run
```

Ejecutar pruebas:

```bash
./mvnw test
```

## Conclusión

La base actual ya permite crear documentos, derivarlos y consultar historial. Sin embargo, desde el punto de vista técnico y de negocio, todavía es una primera versión del workflow documental. La siguiente etapa debe enfocarse en completar el modelo relacional, persistir formalmente la hoja de ruta y registrar eventos de recepción y acciones para lograr trazabilidad completa.
