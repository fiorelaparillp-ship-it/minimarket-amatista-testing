# ¿Para qué sirve cada archivo?
Todo lo de este proyecto es propio de **MiniMarket Amatista**. Cada archivo indica la sesión del sílabo que cubre.

## Raíz
| Archivo | Para qué sirve | Sesión |
|---|---|---|
| `pom.xml` | Proyecto padre: une `tienda` y `pruebas-web` para abrirlos juntos en IntelliJ | — |
| `README.md` | Guía paso a paso para abrir y ejecutar todo | — |
| `logo/` | Logo en SVG y PNG (morado con acento ámbar) | — |
| `sql/minimarket.sql` | Crea la base de datos con sus datos iniciales; al reimportarlo se reinicia todo | 15 |

## `tienda/`: lo que se prueba (la tienda)
| Archivo | Para qué sirve |
|---|---|
| `reglas/ReglasVenta.java` | Las reglas de negocio en Java puro: validar compra, descuento, IGV y estado del stock |
| `reglas/ReglaNegocioException.java` | Error con su código HTTP (400, 401, 403, 404, 409) |
| `modelo/*.java` | Los datos: `Producto`, `Cliente`, `ProductoDto`, `Cotizacion`, `VentaRegistrada` |
| `repositorio/*Repositorio.java` | Interfaces: qué datos se necesitan (permiten usar repositorios falsos en las pruebas) |
| `repositorio/*Jdbc.java` | Implementaciones con `JdbcTemplate` que hablan con MySQL |
| `servicio/*Servicio.java` | La lógica de cada caso: ingresar, registrar, listar productos, cotizar y comprar |
| `controlador/ApiControlador.java` | Los endpoints `/api/...` (lo que prueba Postman) |
| `controlador/ManejadorErrores.java` | Convierte los errores de negocio en JSON `{"mensaje": "..."}` |
| `MiniMarketApplication.java` | Arranca la tienda en el puerto 8080 |
| `static/*.html`, `css/`, `js/`, `img/` | Las páginas web: login, registro, catálogo y compra (lo que prueba Selenium) |
| `application.properties` | Conexión a MySQL y puerto |

## `tienda/src/test`: pruebas unitarias con JUnit (sesiones 2 y 3)
| Archivo | Para qué sirve |
|---|---|
| `ReglasVentaCaminoBasicoTest` | Los 5 caminos de `validarCompra` y valores límite |
| `ReglasVentaCalculosTest` | Descuento, IGV, redondeo y estado del stock |
| `VentaServicioTest` | Compra correcta y todos los errores, con repositorios falsos |
| `ClienteServicioTest` | Login y registro |
| `ProductoServicioTest` | Búsqueda, filtro y estado de cada producto |
| `Falsos.java` | Repositorios falsos en memoria: pruebas rápidas y sin base de datos |

## `postman/` (sesiones 4 y 5)
| Archivo | Para qué sirve |
|---|---|
| `MiniMarket-API.postman_collection.json` | 30 peticiones con 62 verificaciones; usa variables para encadenar pasos |
| `MiniMarket-API-datos.postman_collection.json` + `datos-cotizar.csv` | Una petición que se repite con 8 filas de datos |
| `local.postman_environment.json` | Guarda `baseUrl = http://localhost:8080` |

## `selenium-ide/` (sesión 6)
| Archivo | Para qué sirve |
|---|---|
| `MiniMarket.side` | 3 tests grabables: login correcto, cliente bloqueado y registro vacío |

## `pruebas-web/` (sesiones 7 a 15)
| Archivo | Para qué sirve | Sesión |
|---|---|---|
| `pom.xml` | Dependencias: Selenium, TestNG y el conector de MySQL | 7 |
| `drivers/geckodriver.exe` | Puente entre Selenium y Firefox | 7 |
| `utilidades/Navegador` | Abre Firefox, Chrome o Edge (`-Dnavegador=chrome`) | 7 |
| `pages/PaginaBase` | Lo común a todas las páginas: esperas explícitas, pausa, `existe()` | 11, 12, 13 |
| `pages/LoginPagina`, `RegistroPagina`, `CatalogoPagina`, `CompraPagina` | Un Page Object por pantalla | 13 |
| `basedatos/BaseDatos`, `ConsultasBD` | Conexión JDBC y todas las consultas | 15 |
| `pruebas/PruebaBase` | Abre y cierra el navegador en cada prueba | 14 |
| `ConexionTest` | JDBC puro (5 pasos) | 15 |
| `CatalogoBDTest` | Pantalla = base de datos | 15 |
| `LoginBDTest` | DataProvider desde la base de datos | 14, 15 |
| `CompraBDTest` | La compra se guarda en `ventas` y baja el stock | 15 |
| `RegistroBDTest`, `RegistroDatosTest` | Registro con verificación en la BD y DataProvider | 14, 15 |
| `ProductoPreparadoTest` | Se prepara un dato en la BD y se ve en pantalla | 15 |
| `LocalizadoresTest` | id, css, xpath, relativos y listas desplegables | 8, 9, 10 |
| `ExcepcionesTest` | Excepciones provocadas a propósito y manejadas | 12 |
| `EsperasTest` | Sin espera, implícita, explícita y fluida | 11 |
| `FlujoCompletoTest` | Todo junto en una sola prueba | 7 a 15 |
| `suites/humo.xml`, `regresion.xml` | Qué pruebas corre cada suite (8 y 36) | 14 |
| `utilidades/Ejecutar*` | Ejecutan una suite y generan el reporte HTML | 14 |
| `utilidades/Capturas` | Toma y guarda capturas de pantalla en `pruebas-web/capturas/` (las usa `PruebaBase`) | 14 |
