# Plan de pruebas – MiniMarket Amatista
**Unidad didáctica:** Testing y Automatización de Pruebas Funcionales · IESTP "Manuel Núñez Butrón" · 2026-II
**Indicadores:** C5.IL1 (técnicas de script) · C5.IL2 (herramientas de automatización) · C5.IL3 (patrones de diseño)

## 1. Qué se prueba
**MiniMarket Amatista** es una tienda de barrio en línea. El cliente crea una cuenta, inicia sesión, busca productos en el catálogo y compra.

| Parte | Tecnología | Dónde está |
|---|---|---|
| Reglas, API y servicios | Java 21 + Spring Boot (puerto 8080) | `tienda/src/main/java` |
| Páginas web | HTML + CSS + JavaScript, servidas por la misma aplicación | `tienda/src/main/resources/static` |
| Base de datos | MySQL (XAMPP), base `minimarket` | `sql/minimarket.sql` |

**Reglas de negocio**
- Máximo **10 unidades** por compra.
- **Descuento por cantidad:** 5 a 9 unidades = 5 %; 10 o más = 10 %.
- **IGV 18 %** sobre el monto ya descontado.
- **Estado del producto:** stock 0 = *Agotado*; de 1 a 5 = *Stock bajo*; 6 o más = *Disponible*.
- Un cliente **bloqueado** no puede ingresar ni comprar.
- Una compra guarda la venta **y** descuenta el stock (las dos cosas o ninguna).

## 2. Estrategia (QA, QC y Testing – Sesión 1)
- **QA (prevención):** casos de prueba escritos antes de automatizar, datos de prueba reconocibles (`prueba_…`) y pruebas repetibles (cada prueba limpia lo que crea).
- **QC (detección):** ejecución de las suites y revisión de los reportes.
- **Pirámide de pruebas:** muchas unitarias (rápidas) → varias de API → pocas de interfaz (lentas).

| Nivel | Herramienta | Carpeta | Sesiones |
|---|---|---|---|
| Unitarias (caja blanca) | JUnit 5 | `tienda/src/test` | 2 y 3 |
| Integración / API | Postman + Newman | `postman/` | 4 y 5 |
| Funcionales (interfaz) | Selenium IDE → WebDriver | `selenium-ide/`, `pruebas-web/` | 6 a 12 |
| Patrones y ciclo de vida | Page Object Model + TestNG | `pruebas-web/` | 13 y 14 |
| Con base de datos | JDBC + MySQL | `pruebas-web/…/basedatos` | 15 |

## 3. Casos de prueba
### 3.1 Unitarios (JUnit)
| ID | Qué se prueba | Resultado esperado | Clase |
|---|---|---|---|
| CU-01 a CU-05 | `validarCompra`: los 5 caminos independientes | BLOQUEADO / INVÁLIDA / EXCEDE / SIN STOCK / OK | `ReglasVentaCaminoBasicoTest` |
| CU-06 | Valores límite de cantidad y stock (8 filas) | según la tabla de la prueba | `ReglasVentaCaminoBasicoTest` |
| CU-07 | Descuento: 1, 4, 5, 9, 10 y 12 unidades | 0 %, 0 %, 5 %, 5 %, 10 %, 10 % | `ReglasVentaCalculosTest` |
| CU-08 | Cotización con redondeo (2 × 4.50, 5 × 9.90, 10 × 1.50) | S/ 10.62, S/ 55.48, S/ 15.93 | `ReglasVentaCalculosTest` |
| CU-09 | Estado del stock: −1, 0, 1, 5, 6, 50 | Agotado, Agotado, Stock bajo, Stock bajo, Disponible, Disponible | `ReglasVentaCalculosTest` |
| CU-10 | Compra correcta, descuento de stock y errores 403, 404 y 400 | mensajes de la API | `VentaServicioTest` |
| CU-11 | Login, registro, usuario repetido y campos vacíos | 200, 201, 401, 403, 409, 400 | `ClienteServicioTest` |
| CU-12 | Búsqueda, filtro por categoría y estado de cada producto | según los datos | `ProductoServicioTest` |

Total: **49 pruebas JUnit**.

### 3.2 API (Postman) – `postman/MiniMarket-API.postman_collection.json`
| Carpeta | Casos |
|---|---|
| Autenticación | login correcto, clave incorrecta (401), bloqueado (403), campos vacíos (400) |
| Clientes | registrar (201), repetir el usuario (409), iniciar sesión con la cuenta nueva, registrar sin nombre (400) |
| Productos | listar 11, buscar por texto, filtrar por categoría, estados Disponible / Stock bajo / Agotado, id inexistente (404) |
| Compras (cotizar) | sin descuento, 5 %, 10 %, cantidad 0 (400), producto inexistente (404), sin parámetros (400) |
| Ventas | comprar y comprobar que el stock bajó 1, bloqueado (403), más de 10 (400), agotado (400), cantidad 0, cliente o producto inexistente (404) |

Total: **30 peticiones y 62 verificaciones**, más la colección con datos CSV (**8 iteraciones**).

### 3.3 Funcionales y con base de datos (Selenium + TestNG + JDBC)
| ID | Caso | Clase |
|---|---|---|
| CF-01 | Conexión y consultas JDBC (los 5 pasos) | `ConexionTest` |
| CF-02 | Catálogo en pantalla = catálogo en la BD (cantidad y estado de cada producto) | `CatalogoBDTest` |
| CF-03 | Cada cliente activo de la BD ingresa; el bloqueado es rechazado; clave incorrecta | `LoginBDTest` |
| CF-04 | La compra hecha en pantalla se guarda en `ventas` y baja el stock; descuento; límite de 10; producto que se agota | `CompraBDTest` |
| CF-05 | Registro de cliente crea el registro en la BD; la cuenta nueva ingresa; usuario repetido | `RegistroBDTest` |
| CF-06 | Registro válido (2 casos) e inválido (4 casos) con DataProvider | `RegistroDatosTest` |
| CF-07 | Un producto insertado en la BD aparece en pantalla | `ProductoPreparadoTest` |
| CF-08 | Localizadores: id, css, xpath, texto, clase, relativos y listas desplegables | `LocalizadoresTest` |
| CF-09 | Excepciones: NoSuchElement, Timeout, ElementNotInteractable y try/catch | `ExcepcionesTest` |
| CF-10 | Esperas: ninguna, implícita, explícita y fluida | `EsperasTest` |
| CF-11 | Flujo completo: ingresar → buscar → comprar → verificar la BD → salir | `FlujoCompletoTest` |

Suite de **humo: 8 pruebas**. Suite de **regresión: 36 pruebas**.

## 4. Hallazgos y mejoras detectadas
| ID | Descripción | Gravedad | Sugerencia |
|---|---|---|---|
| H-01 | Las claves se guardan **en texto plano** en la tabla `clientes` | Alta | Guardarlas con hash (por ejemplo BCrypt) |
| H-02 | `POST /api/ventas` confía en el `usuario` que llega en el cuerpo: no hay token de sesión | Alta | Usar sesión o JWT y no aceptar el usuario desde el cliente |
| H-03 | La API no limita los intentos de login (se puede probar claves sin fin) | Media | Bloquear tras varios intentos fallidos |

(Si durante las pruebas encuentra otro defecto, agréguelo aquí con su evidencia.)

## 5. Criterios
- **Entrada:** MySQL encendido, base importada, `MiniMarketApplication` corriendo en el puerto 8080.
- **Salida:** 0 pruebas fallidas en humo y regresión, y las tablas como al inicio (4 clientes, 11 productos y 1 venta).
- **Datos:** `minimarket.sql` se vuelve a importar para reiniciar. Los datos de prueba empiezan con `prueba_` o `api_`.
