# Guía para la defensa

Material de estudio. En el examen no se puede leer respuestas preparadas, así que la idea es entenderlo y decirlo con tus palabras.

## 1. Antes del examen

- **Completa `IA.md`** (apartados 5, 6, 7 y 8) y tus datos en el README.
- **Cuidado con el commit `base-examen`.** El PDF dice que solo se califica lo agregado después de ese commit. Si subes todo el proyecto ahí, el módulo no contaría.
- El desarrollo del módulo es de 10:00 a 11:20. Pregunta al docente si puedes llevar el módulo preparado.

Qué es base y qué es módulo:

| Base (`base-examen`) | Módulo (después de las 10:00) |
|---|---|
| `bd-base.sql`, `pom.xml`, `scripts/` | `bd.sql` |
| `base/error`, `base/seguridad` | `pedidos/` del back y `pedidos.xsd` |
| Front: `core/`, `login/`, estilos | Front: `pedidos/` y sus rutas en `app.routes.ts` |
| | `src/test/`, `pruebas/`, README e `IA.md` |

Commits mínimos que pide el PDF: `base-examen`, 3 o más del módulo, y la etiqueta:

```
git tag examen-final
git push --tags
```

## 2. Demostración de 3 minutos

1. Entra como `admin`. Crea un pedido: muestra el select y el total.
2. **400:** en el formulario pon una fecha futura y guarda. El mensaje del back aparece debajo del campo.
3. **409:** pon el código `IMP-0002`, que ya existe. También puedes intentar eliminar `IMP-0001`, que está ENTREGADO.
4. Edita y elimina el pedido que creaste.
5. **401 y 403:** en Postman, carpeta «4. Seguridad».
6. **SOAP:** consulta `IMP-0001` (datos reales) y `IMP-9999` (SOAP Fault). Muestra `?wsdl`.

## 3. Qué pasa al guardar un pedido

1. Angular valida el formulario y envía el JSON. El interceptor agrega el token.
2. `SeguridadConfig` revisa el token. Si falta, 401.
3. `PedidoController` recibe el `PedidoRequest` y `@Valid` revisa los campos. Si algo falla, 400.
4. `PedidoServiceImpl` aplica las reglas y calcula el total. Si algo choca, 409.
5. `PedidoRepository` guarda con SQL.
6. PostgreSQL revisa UNIQUE, CHECK y FK. Si rechaza, `ManejadorErrores` lo convierte en 409.
7. Se responde 201 con la cabecera `Location`.

## 4. Decisiones técnicas para justificar

**La regla está en el Service.** Lo usan REST y SOAP, así que la regla se escribe una sola vez. Alternativa: ponerla en el Controller, pero otro punto de entrada podría saltársela.

**La regla responde 409 y no 400.** El JSON está bien escrito; el problema es que choca con el estado actual del pedido. 400 es para datos mal formados.

**El total lo calcula el back.** Si lo enviara el front, alguien podría mandar un precio falso. Alternativa: recibirlo y compararlo, que es más código para lo mismo.

**`FOR UPDATE` al editar y eliminar.** Bloquea la fila mientras se revisa la regla. Sin eso, otra persona podría marcar el pedido como ENTREGADO justo entre la revisión y el cambio.

**Estado como VARCHAR con CHECK.** Es fácil de leer y de cambiar. Alternativa: un tipo ENUM de PostgreSQL, más difícil de modificar.

**SOAP con Basic Auth y REST con JWT.** SoapUI maneja Basic Auth sin copiar tokens. Los dos usan los mismos usuarios y el mismo BCrypt.

## 5. Practica el cambio en vivo

Tienes 2 minutos y sin IA. Practica estos hasta que salgan solos, y reinicia el back después de cada cambio:

| Cambio | Dónde |
|---|---|
| Cantidad máxima 1000 | `@Max` en `PedidoRequest` y `Validators.max` en `pedido-form.component.ts` |
| Cliente con mínimo 3 letras | `@Size(min = 3, max = 100)` en `PedidoRequest` |
| Cambiar el mensaje de la regla | `validarNoEntregado` en `PedidoServiceImpl` |
| La regla responde 422 | `HttpStatus` en el método `reglaNegocio` de `ManejadorErrores` |
| El operador también elimina | `hasRole` por `hasAnyRole("ADMINISTRADOR", "OPERADOR")` en `SeguridadConfig` |

Si subes la cantidad por encima de 5000, cambia también el CHECK `ck_pedido_cantidad`.

## 6. Preguntas teóricas con ejemplos de tu código

**Grupo A**

- **MVC y capas:** Controller recibe HTTP, Service decide, Repository guarda. Cada clase tiene un solo motivo para cambiar.
- **SOLID:** el Controller depende de la interfaz `PedidoService`, no de la clase concreta (inversión de dependencias).
- **Patrones:** Repository (`PedidoRepository`), Singleton (los beans de Spring), Builder (`JwtClaimsSet.builder()`), Cadena de responsabilidad (los filtros de seguridad).
- **401 y 403:** 401 es «no sé quién eres»; 403 es «sé quién eres, pero no puedes».
- **HttpSession y JWT:** la sesión vive en el servidor y usa una cookie; el JWT viaja completo en cada petición y el servidor no guarda nada.
- **Forward y redirect:** forward es interno y la URL no cambia (así funciona `?wsdl` en `SoapConfig`); redirect manda al navegador a otra URL.

**Grupo B**

- **DTO:** `PedidoRequest` no tiene total y `PedidoResponse` sí. No se expone la tabla directamente.
- **IoC e inyección:** Spring crea `PedidoServiceImpl` y lo entrega por el constructor. Por eso en las pruebas se puede pasar uno simulado.
- **JavaBean:** clase con constructor vacío, campos privados y getters y setters, como `ConsultarPedidoPorCodigoRequest`.
- **Paginación:** `LIMIT` y `OFFSET` en `PedidoRepository`, más un `count(*)` para saber cuántas páginas hay.
- **JSP, EL, JSTL y JSF:** este proyecto no los usa porque la vista es Angular. Repásalos con el material de clase.

**Grupo C**

- **WSDL:** es el contrato del servicio: operaciones, mensajes, tipos y dirección. Aquí se genera desde `pedidos.xsd`.
- **SOAP Fault:** es el error estándar de SOAP. Trae `faultcode` (Client: culpa de quien llama) y `faultstring`.
- **wsimport:** genera clases Java cliente a partir de un WSDL.
- **PreparedStatement:** envía el SQL y los valores por separado y evita la inyección SQL. `JdbcClient` lo usa con los `:parametros`.
- **Transacción:** `@Transactional` hace que todo se guarde o nada se guarde.
- **Pool de conexiones:** HikariCP mantiene conexiones abiertas y las reutiliza; aquí hasta 10.
- **BCrypt:** guarda un hash lento y con sal. No se puede revertir: en el login se calcula de nuevo y se compara.
- **Autenticación y autorización:** la primera es el login; la segunda es `hasRole("ADMINISTRADOR")`.
