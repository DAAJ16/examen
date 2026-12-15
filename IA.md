# DECLARACIÓN DE USO DE INTELIGENCIA ARTIFICIAL

**Proyecto:** Centro de copiado – Sistema de pedidos de impresión  
**Asignatura:** Lenguajes de Programación II  
**Tema:** 4. Centro de copiado: pedidos de impresión

## 1. Herramientas y versiones utilizadas

| Herramienta | Versión | Utilización |
|---|---|---|
| Claude Code | Claude Opus [verificar modelo exacto] | Desarrollo asistido del sistema y generación de componentes. |
| ChatGPT | GPT-6 | Orientación técnica, revisión de requisitos y resolución de dudas. |
| IntelliJ IDEA | [Completar] | Revisión y ejecución del backend. |
| Insomnia | 13.4.0 | Importación y ejecución de pruebas REST. |
| PostgreSQL | [Completar] | Administración de la base de datos. |
| SoapUI | [Completar] | Pruebas del servicio SOAP. |

## 2. Objetivo y utilización de la inteligencia artificial

Utilicé herramientas de inteligencia artificial como apoyo durante las diferentes etapas del desarrollo del proyecto. Mi objetivo fue construir un sistema funcional para administrar pedidos de impresión de un centro de copiado, cumpliendo los requisitos establecidos en el documento del examen final.

No me limité a solicitar la generación de código. Proporcioné el documento del examen, definí el tema asignado, establecí las características que debía tener el sistema y fui realizando consultas específicas para comprender, configurar y verificar los componentes desarrollados.

Claude Code se utilizó para generar la estructura y gran parte de la implementación del sistema. ChatGPT se utilizó como apoyo para comprender los requisitos, resolver dudas sobre la configuración, revisar la arquitectura y orientar la ejecución de las pruebas.

Mi participación se concentró en las siguientes actividades:

- Identificación del tema asignado y de los requisitos obligatorios.
- Definición de las funcionalidades esperadas para el centro de copiado.
- Revisión de la estructura de paquetes y separación de responsabilidades.
- Revisión de los roles ADMINISTRADOR y OPERADOR.
- Configuración y comprensión de las variables de entorno.
- Revisión del funcionamiento de la autenticación JWT.
- Importación de la colección de pruebas REST en Insomnia.
- Ejecución de peticiones de autenticación y revisión de sus respuestas.
- Comparación de tokens generados durante diferentes inicios de sesión.
- Identificación de las pruebas que todavía necesitaban ejecutarse.

## 3. Prompts principales utilizados

Los prompts se fueron orientando según las necesidades de cada etapa. Se buscó que las instrucciones incluyeran los requisitos técnicos, las restricciones y los resultados esperados.

### 3.1. Definición del proyecto y análisis de requisitos

**Prompt inicial:**

«Lee el documento PDF del examen final de Lenguajes de Programación II y desarrolla el proyecto correspondiente al Tema 4: Centro de copiado – pedidos de impresión. Necesito una aplicación funcional, lista para ejecutar y presentar, que cumpla los requisitos establecidos en el documento. Utiliza el PDF como referencia principal y considera tanto los requisitos comunes como las especificaciones particulares del tema».

**Objetivo:** establecer el alcance del proyecto y evitar que se desarrollaran funcionalidades que no correspondieran al tema asignado.

### 3.2. Diseño de la base de datos

**Instrucción específica de desarrollo:**

«Implementa la base de datos PostgreSQL para el sistema de pedidos de impresión. Separa la información de los tipos de trabajo y los pedidos mediante las dos tablas solicitadas. Utiliza claves primarias BIGINT GENERATED ALWAYS AS IDENTITY, claves foráneas, restricciones NOT NULL, UNIQUE y CHECK según corresponda. Define correctamente los tipos de datos para cantidades, precios, fechas y estados. Genera un archivo bd.sql que permita crear las tablas desde cero e incluya cinco registros iniciales por tabla. Comprueba que las relaciones y restricciones funcionen».

**Objetivo:** garantizar la integridad de los datos y cumplir el requisito R1.

### 3.3. Arquitectura del backend y API REST

**Instrucción específica de desarrollo:**

«Desarrolla el backend utilizando Spring Boot y una arquitectura en capas. Separa los controladores REST, DTO, modelos, repositorios y servicios. Utiliza inyección de dependencias por constructor e interfaces para los servicios. Implementa el CRUD de pedidos bajo /api/v1/pedidos. No coloques reglas de negocio directamente en los controladores. Devuelve los códigos HTTP correspondientes: 201 con Location al crear, 200 al consultar o editar, 204 al eliminar y los errores 400, 404 y 409 cuando corresponda. Mantén un manejo centralizado de errores mediante ApiError».

**Objetivo:** conseguir una API organizada, mantenible y compatible con los requisitos R2 y R3.

### 3.4. Reglas de negocio y validaciones

**Instrucción específica de desarrollo:**

«Implementa las reglas de negocio del centro de copiado en la capa Service. Un pedido que haya alcanzado el estado ENTREGADO no debe poder modificarse ni eliminarse. Esta restricción debe cumplirse incluso cuando la solicitud sea realizada por un administrador. Devuelve HTTP 409 Conflict con un mensaje claro. Agrega validaciones mediante Bean Validation en los DTO, incluyendo campos obligatorios, formatos, cantidades positivas y límites establecidos. Evita que cantidades decimales sean convertidas silenciosamente a números enteros».

**Objetivo:** asegurar que las restricciones del negocio se apliquen desde el backend y no solamente desde la interfaz.

### 3.5. Seguridad y autenticación JWT

**Instrucción específica de desarrollo:**

«Implementa la autenticación mediante JWT para el sistema. Deben existir los roles ADMINISTRADOR y OPERADOR. El administrador puede gestionar pedidos y eliminarlos cuando la regla de negocio lo permita. El operador puede listar, crear y editar pedidos, pero no puede eliminarlos. Protege las rutas del módulo y realiza la autorización en el backend. Una solicitud sin autenticación debe devolver 401 Unauthorized y un usuario autenticado sin permisos suficientes debe recibir 403 Forbidden. Mantén separadas la generación de tokens, la configuración de seguridad y la lógica de autenticación».

**Objetivo:** cumplir el requisito R5 y permitir demostrar las diferencias de permisos entre los dos usuarios.

### 3.6. Desarrollo del frontend

**Instrucción específica de desarrollo:**

«Desarrolla una interfaz web para administrar pedidos de impresión. Debe incluir inicio de sesión, listado de pedidos, formulario reactivo para crear y editar, selección de tipos de trabajo y visualización de estados. La interfaz debe mostrar mensajes de validación por campo, impedir el envío de formularios inválidos y presentar los errores devueltos por el backend. Adapta las acciones disponibles al rol autenticado, sin depender exclusivamente de ocultar botones para aplicar la seguridad».

**Objetivo:** proporcionar una interfaz funcional y conectada con la API REST, cumpliendo el requisito R4.

### 3.7. Servicio SOAP

**Instrucción específica de desarrollo:**

«Implementa un servicio SOAP para consultar pedidos mediante la operación consultarPedidoPorCodigo(codigo). Utiliza JAX-WS o Spring-WS, según la arquitectura del proyecto. La consulta debe llamar al mismo Service utilizado por REST y devolver los datos reales del pedido. Cuando el código no exista, debe generar un SOAP Fault. Publica el WSDL y proporciona un proyecto de pruebas compatible con SoapUI».

**Objetivo:** cumplir el requisito R6 y evitar duplicar la lógica de negocio.

### 3.8. Preparación de las pruebas en Insomnia

**Instrucción específica de desarrollo:**

«Prepara una colección de pruebas REST para el centro de copiado. Organiza las solicitudes por autenticación, CRUD, validaciones, seguridad y reglas de negocio. Incluye el inicio de sesión de ADMINISTRADOR y OPERADOR, el uso de sus respectivos tokens JWT y las pruebas de los códigos HTTP 200, 201, 204, 400, 401, 403, 404 y 409. Incluye casos para comprobar que OPERADOR no puede eliminar pedidos y que ningún rol puede modificar o eliminar pedidos ENTREGADOS. Genera una colección exportable y un entorno de variables para utilizar en Insomnia. No inventes rutas ni estructuras de datos».

**Objetivo:** disponer de pruebas organizadas para verificar el funcionamiento de la API y preparar la demostración del examen.

### 3.9. Verificación y documentación

**Instrucción específica de desarrollo:**

«Prepara la documentación de ejecución del proyecto. Explica cómo configurar PostgreSQL, las variables del archivo .env, la clave JWT, cómo levantar Spring Boot y el frontend, y cómo ejecutar las pruebas REST y SOAP. Incluye los usuarios de prueba y sus roles. Documenta los resultados de las pruebas sin afirmar que una operación fue verificada si no se ejecutó realmente. Incluye también los pasos para presentar y demostrar las funcionalidades durante la defensa».

**Objetivo:** facilitar la ejecución del proyecto y disponer de instrucciones para su revisión y presentación.

## 4. Partes del proyecto asistidas por IA

| Componente | Participación de IA |
|---|---|
| Base de datos PostgreSQL | Generación del esquema, restricciones y datos iniciales. |
| Backend Spring Boot | Generación de la arquitectura por capas y componentes. |
| API REST | Implementación asistida del CRUD y respuestas HTTP. |
| DTO y validaciones | Generación de estructuras de entrada y salida y validaciones. |
| Reglas de negocio | Implementación asistida de las restricciones de pedidos. |
| Seguridad JWT | Generación de autenticación, tokens y autorización por roles. |
| Servicio SOAP | Generación de la operación de consulta por código. |
| Frontend Angular | Generación de componentes, formularios y vistas. |
| Pruebas REST | Generación de la colección Postman. |
| Pruebas SOAP | Generación del proyecto SoapUI. |
| Documentación | Asistencia para README, instrucciones y documentación técnica. |

## 5. Mi participación personal en el desarrollo

Durante el desarrollo asumí actividades de planificación, configuración, revisión y comprobación del sistema.

### 5.1. Definición del alcance

- Identifiqué el Tema 4 como el tema que debía desarrollar.
- Proporcioné el PDF del examen para que las funcionalidades se ajustaran a los requisitos.
- Definí como resultado esperado un sistema de pedidos de impresión que permitiera registrar, consultar, modificar y administrar pedidos.
- Tuve en cuenta la separación entre tipos de trabajo y pedidos.

### 5.2. Revisión de la organización del proyecto

Revisé la estructura de carpetas del backend y comprobé que estuvieran separadas las responsabilidades:

- `base/error`: manejo de excepciones y respuestas de error.
- `base/seguridad`: autenticación y autorización.
- `pedidos/api`: controladores REST.
- `pedidos/dto`: objetos de transferencia de datos.
- `pedidos/modelo`: entidades del sistema.
- `pedidos/repositorio`: acceso a datos.
- `pedidos/servicio`: reglas y operaciones de negocio.
- `pedidos/soap`: implementación del servicio SOAP.

Esta revisión me permitió comprender cómo se organiza una aplicación por capas y dónde se implementa cada funcionalidad.

### 5.3. Revisión de la autenticación y los roles

Revisé los usuarios de prueba y sus permisos:

| Usuario | Rol | Permisos esperados |
|---|---|---|
| admin | ADMINISTRADOR | Gestionar pedidos y eliminar los que no estén ENTREGADOS. |
| operador | OPERADOR | Listar, crear y editar pedidos que no estén ENTREGADOS. |

También identifiqué las clases relacionadas con la seguridad:

- `AuthController`
- `LoginRequest`
- `LoginResponse`
- `SeguridadConfig`
- `TokenService`
- `UsuarioService`
- `UsuarioSesion`

Mediante esta revisión identifiqué la separación entre la autenticación, la generación del token y la configuración de los permisos.

### 5.4. Configuración de variables de entorno

Revisé la configuración de conexión a PostgreSQL y JWT en `application.properties`.

Comprendí la función de las variables:

- `DB_URL`: dirección de conexión a PostgreSQL.
- `DB_USER`: usuario de la base de datos.
- `DB_PASSWORD`: contraseña de PostgreSQL.
- `JWT_CLAVE`: clave secreta utilizada para firmar los tokens.

La configuración permite mantener las credenciales fuera del código fuente y utilizar un archivo `.env` local.

### 5.5. Preparación y ejecución de pruebas

Realicé las siguientes actividades:

1. Abrí Insomnia versión 13.4.0.
2. Importé la colección `centro-copiado.postman_collection.json` en Insomnia.
3. Comprobé que se cargaran las carpetas de autenticación, CRUD y casos inválidos.
4. Ejecuté la solicitud `Login admin`.
5. Comprobé que la respuesta fuera `200 OK`.
6. Revisé el contenido de la respuesta y localicé los campos `token`, `usuario`, `nombre` y `rol`.
7. Comparé dos tokens obtenidos en diferentes inicios de sesión del mismo usuario.
8. Comprobé que ambos tokens identificaban a `admin` y al rol `ADMINISTRADOR`, aunque sus valores eran diferentes.

Estas actividades me permitieron comprender el funcionamiento del inicio de sesión y la generación de tokens JWT.

### 5.6. Revisión de los requisitos del examen

Consulté los requisitos para distinguir las funcionalidades obligatorias de las mejoras adicionales. Por ejemplo, identifiqué que el examen exige autenticación y autorización por roles, pero no exige expresamente un registro público de usuarios.

Esta decisión permitió mantener el alcance centrado en los requisitos evaluados.

## 6. Verificación del funcionamiento

### 6.1. Resultados reportados por la IA

Durante la generación del proyecto se reportaron los siguientes resultados:

- 17 pruebas automáticas mediante `mvn package`.
- 32 peticiones de Postman y 54 comprobaciones.
- Respuestas HTTP 200, 201, 204, 400, 401, 403, 404 y 409.
- Pruebas de restricciones UNIQUE, CHECK, FK y NOT NULL en PostgreSQL.
- Recorrido del frontend con los dos roles.

También se indicó que el archivo de SoapUI no se abrió en SoapUI durante la generación.

Estos resultados se registran como pruebas reportadas por la herramienta y no como verificaciones personales independientes.

### 6.2. Resultados comprobados personalmente

| Comprobación | Resultado |
|---|---|
| Insomnia 13.4.0 | Aplicación abierta correctamente. |
| Importación de colección Postman | Colección visible en Insomnia. |
| Inicio de sesión como admin | HTTP 200 OK. |
| Recepción del token JWT | Token recibido en la respuesta. |
| Identificación del usuario | `admin`. |
| Identificación del rol | `ADMINISTRADOR`. |
| Comparación de tokens | Se observaron dos tokens diferentes para el mismo usuario. |

### 6.3. Pruebas pendientes de verificación personal

- [ ] Inicio de sesión como OPERADOR.
- [ ] Acceso sin token: 401.
- [ ] Eliminación como OPERADOR: 403.
- [ ] Crear pedido: 201.
- [ ] Listar pedidos: 200.
- [ ] Consultar pedido por ID: 200.
- [ ] Editar pedido: 200.
- [ ] Consultar pedido inexistente: 404.
- [ ] Datos inválidos: 400.
- [ ] Editar pedido ENTREGADO: 409.
- [ ] Eliminar pedido ENTREGADO: 409.
- [ ] Eliminar pedido permitido como ADMINISTRADOR: 204.
- [ ] Ejecutar el servicio SOAP con código existente.
- [ ] Ejecutar el servicio SOAP con código inexistente.
- [ ] Ejecutar `bd.sql` desde una base de datos vacía.

Los resultados de esta sección se actualizarán después de ejecutar personalmente las pruebas.

## 7. Errores y limitaciones detectados

### 7.1. Verificación de la restricción UNIQUE

Durante las pruebas iniciales se enviaron ocho solicitudes iguales de manera simultánea. Siete respondieron con HTTP 409, pero se detectó que el rechazo provenía de la capa Service y no necesariamente de la restricción de PostgreSQL.

La herramienta repitió la comprobación con una transacción abierta en psql, verificando que PostgreSQL también rechazaba el dato duplicado.

### 7.2. Problema de visualización en dispositivos móviles

Durante una prueba de visualización a 375 píxeles se detectó que el texto «Entregados» sobresalía de la franja de estados.

Se reportó una corrección mediante `min-width: min-content` en `styles.css`.

### 7.3. Limitación de las pruebas SOAP

Se generó el archivo `centro-copiado-soapui-project.xml`, pero no se abrió en SoapUI durante la generación. Por tanto, su importación y ejecución todavía deben comprobarse personalmente.

### 7.4. Limitaciones identificadas durante mi revisión

[Agregar aquí problemas reales detectados personalmente, indicando el archivo, el comportamiento observado y la corrección realizada. No inventar errores.]

## 8. Aprendizajes y decisiones técnicas

El proceso me permitió comprender mejor los siguientes conceptos:

- La importancia de separar las responsabilidades de Controller, Service y Repository.
- La función de los DTO para controlar los datos que entran y salen de la API.
- La utilización de restricciones en PostgreSQL para proteger la integridad de los datos.
- La diferencia entre autenticación y autorización.
- La función de JWT para identificar al usuario y transportar información sobre su rol.
- La diferencia entre HTTP 401 y HTTP 403.
- La utilización de HTTP 409 para representar conflictos con las reglas de negocio.
- La importancia de que REST y SOAP compartan la misma lógica de negocio.
- La necesidad de comprobar las respuestas reales de la aplicación mediante herramientas de pruebas.

Una de las decisiones importantes fue mantener los roles ADMINISTRADOR y OPERADOR, diferenciando sus permisos desde el backend. También consideré importante mantener la regla que impide modificar o eliminar pedidos que ya estén ENTREGADOS.

## 9. Conclusión

La inteligencia artificial fue una herramienta de apoyo importante para el desarrollo del proyecto, especialmente en la generación de código, la organización de la arquitectura y la preparación de las pruebas.

Mi participación consistió en definir el alcance del sistema, proporcionar los requisitos del examen, orientar las funcionalidades, revisar la estructura del código, configurar el entorno de trabajo, importar la colección de pruebas y comprobar personalmente el inicio de sesión y la respuesta de autenticación.

El desarrollo también me permitió comprender mejor cómo se relacionan los componentes del sistema y qué aspectos deben verificarse para considerar funcional una aplicación.

Reconozco que generar código no es suficiente: es necesario ejecutarlo, probarlo, comprenderlo y poder modificarlo. Por ello, la verificación de los requisitos y la capacidad de explicar las decisiones técnicas forman parte de mi responsabilidad como estudiante.