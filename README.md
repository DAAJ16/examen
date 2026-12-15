# Centro de copiado: pedidos de impresión

Examen final de Lenguajes de Programación II, tema 4.

- **Estudiante:** [COMPLETAR]
- **Fecha:** [COMPLETAR]

Registra pedidos de impresión y anillado con un precio por tipo de trabajo. Tiene API REST, servicio SOAP, pantallas en Angular y acceso por rol.

**Regla de negocio:** un pedido ENTREGADO no se puede editar ni eliminar (409).

## Cómo ejecutarlo en Windows

Necesitas Java 21 o superior, Node.js y PostgreSQL encendido. La primera vez también necesitas internet.

1. Doble clic en `preparar-base.cmd`. Pide la clave de tu PostgreSQL, crea la base `centro_copiado`, carga los datos y guarda la conexión en `.env`.
2. Doble clic en `iniciar.cmd`. Enciende el back y el front, y abre http://localhost:4200.

Para apagar, cierra las ventanas BACK y FRONT.

### Cómo hacerlo a mano

```
psql -U postgres -c "CREATE DATABASE centro_copiado"
psql -U postgres -d centro_copiado -f bd-base.sql
psql -U postgres -d centro_copiado -f bd.sql
```

Copia `.env.example` como `.env`, escribe tu clave y ejecuta:

```
mvn spring-boot:run
cd frontend
npm install
npm start
```

## Usuarios de prueba

| Usuario | Clave | Rol | Puede |
|---|---|---|---|
| `admin` | `Admin.2026` | ADMINISTRADOR | Todo, incluido eliminar |
| `operador` | `Operador.2026` | OPERADOR | Listar, crear y editar |

## API REST

Todas las rutas piden el token que entrega el login, en la cabecera `Authorization: Bearer <token>`.

| Método | Ruta | Respuestas |
|---|---|---|
| POST | `/api/v1/auth/login` | 200, 400, 401 |
| GET | `/api/v1/pedidos?texto=&estado=&pagina=0&tamano=10` | 200, 400, 401 |
| GET | `/api/v1/pedidos/resumen` | 200, 401 |
| GET | `/api/v1/pedidos/{id}` | 200, 401, 404 |
| POST | `/api/v1/pedidos` | 201 + Location, 400, 401, 409 |
| PUT | `/api/v1/pedidos/{id}` | 200, 400, 401, 404, 409 |
| DELETE | `/api/v1/pedidos/{id}` | 204, 401, 403, 404, 409 |
| GET | `/api/v1/tipos-trabajo` | 200, 401 |

Ejemplo para crear:

```json
{
  "codigo": "IMP-0010",
  "clienteNombre": "Ana Torres",
  "cantidad": 100,
  "fechaPedido": "2026-12-01",
  "estado": "PENDIENTE",
  "tipoTrabajoId": 2
}
```

Todos los errores tienen el mismo formato, `ApiError`:

```json
{
  "fecha": "2026-12-15T15:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Hay campos con errores",
  "ruta": "/api/v1/pedidos",
  "campos": [{ "campo": "cantidad", "mensaje": "La cantidad no puede pasar de 5000" }]
}
```

## Servicio SOAP

- Contrato: http://localhost:8080/ws/pedidos?wsdl
- Operación: `consultarPedidoPorCodigo(codigo)`
- Acceso: Basic Auth con cualquiera de los usuarios de prueba. El WSDL es público.

Si el código no existe, responde un SOAP Fault. Llega con HTTP 500 porque así lo define SOAP 1.1.

## Cómo probarlo

- **Insomnia o Postman:** importa `pruebas/centro-copiado.postman_collection.json` y ejecuta las carpetas en orden. Empieza por «1. Login», que guarda los tokens. Incluye los casos inválidos y el SOAP.
- **SoapUI:** importa `pruebas/centro-copiado-soapui-project.xml` con el back encendido. También puedes crear un proyecto nuevo con la URL del WSDL y poner el usuario en la pestaña Auth.
- **Pruebas automáticas:** `mvn test`. No necesitan base de datos.

## Estructura

```
bd.sql                 Las 2 tablas del tema, restricciones y semilla
bd-base.sql            Tabla de usuarios para el login
src/main/java/ec/edu/itq/centrocopiado/
  base/error/          ApiError y manejo de errores
  base/seguridad/      Login, JWT y roles
  pedidos/             MÓDULO DEL EXAMEN
    api/               Controllers REST
    servicio/          Interfaces y reglas de negocio
    repositorio/       Consultas SQL
    dto/               Datos de entrada y salida
    modelo/            Pedido, TipoTrabajo y EstadoPedido
    soap/              Servicio SOAP
src/main/resources/pedidos.xsd   Contrato del servicio SOAP
frontend/src/app/
  core/                Sesión, guard, interceptor y errores
  login/               Pantalla de ingreso
  pedidos/             MÓDULO DEL EXAMEN: listado y formulario
```

## Supuestos

El enunciado no define estos puntos y se eligió lo más simple:

1. El total lo calcula el back: cantidad × precio unitario. Se recalcula al editar.
2. La fecha del pedido no puede ser futura.
3. Se puede pasar de cualquier estado a otro mientras el pedido no esté ENTREGADO.
4. Los tipos de trabajo solo se consultan; se cargan con `bd.sql`.
5. El rol que no es administrador se llama OPERADOR.
