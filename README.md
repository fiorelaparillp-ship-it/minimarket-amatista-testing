# MiniMarket Amatista · Proyecto final de Testing y Automatización de Pruebas Funcionales
IESTP "Manuel Núñez Butrón" · Desarrollo de Sistemas de Información · 2026-II

Una tienda de barrio en línea (registro, catálogo y compra) probada con **todos los temas del sílabo**:
JUnit, Postman, Newman, Selenium IDE, Selenium WebDriver, Page Object Model, TestNG y JDBC.

```
MiniMarketAmatista/
├── pom.xml                  ← proyecto padre (se abre ESTE en IntelliJ)
├── tienda/                  ← la tienda (Spring Boot) + pruebas JUnit      (Sesiones 2, 3)
├── postman/                 ← colecciones Postman, datos CSV y Newman       (Sesiones 4, 5)
├── selenium-ide/            ← script de Selenium IDE                        (Sesión 6)
├── pruebas-web/             ← Selenium + Page Objects + TestNG + JDBC       (Sesiones 7 a 15)
├── sql/minimarket.sql       ← la base de datos
├── logo/                    ← logo en SVG y PNG
└── docs/                    ← plan de pruebas, camino básico, guion, explicación de archivos, ramas y capturas
```

## PASO 0 – Requisitos
IntelliJ IDEA · JDK 21 (el `ms-21` que ya usa) · **XAMPP (solo MySQL)** · Firefox · Node.js (solo para Newman) · Postman.
No hace falta encender Apache: las páginas las sirve la propia tienda.

## PASO 1 – Colocar la carpeta
Descomprima el zip aquí:

    C:\Users\TU_USUARIO\IdeaProjects\MiniMarketAmatista

## PASO 2 – Abrirla en IntelliJ
1. **File → Open…** y elija la carpeta **MiniMarketAmatista** (la que contiene `pom.xml`, no una subcarpeta) → **OK** → **Trust Project**.
2. **File → Project Structure → Project → SDK:** elija el JDK **21**. En **Modules**, si algún módulo muestra otro SDK, póngale *Project SDK*.
3. En la ventana **Maven** pulse **Reload All Maven Projects** y espere a que termine (necesita internet).
4. Deben verse dos módulos: `tienda` y `pruebas-web`.

## PASO 3 – Base de datos
1. XAMPP Control Panel → **Start** en **MySQL**.
2. `http://localhost/phpmyadmin` → **Importar** → elija `sql/minimarket.sql` → **Importar**.
3. Debe aparecer la base `minimarket` con 3 tablas: `clientes` (4), `productos` (11) y `ventas` (1).

> Para dejar los datos como al inicio, en cualquier momento, vuelva a importar `minimarket.sql`.

## PASO 4 – Fase 1: Diseño (Sesión 1)
Lea y complete `docs/01-plan-de-pruebas.md` (reglas, casos de prueba y hallazgos).

## PASO 5 – Fase 2: JUnit (Sesiones 2 y 3)
1. En `tienda/src/test/java`, clic derecho en el paquete `pe.edu.iestp.minimarket` → **Run 'Tests in …'**.
2. Resultado esperado: **49 tests passed**.
3. Cobertura: clic derecho en `ReglasVentaCaminoBasicoTest` → **Run … with Coverage** y tome la captura.
4. El grafo y los 5 caminos están explicados en `docs/02-camino-basico.md`.

## PASO 6 – Arrancar la tienda
- Ventana **Maven** → `tienda` → **Plugins → spring-boot → spring-boot:run** (doble clic). Déjelo corriendo.
  *(También puede abrir `MiniMarketApplication.java` y ejecutar su `main`.)*
- En la consola debe verse `Tomcat started on port 8080` y `Started MiniMarketApplication`.
- Abra `http://localhost:8080/` y pruebe: usuario `carla`, clave `1234`.
- API de ejemplo: `http://localhost:8080/api/productos`

## PASO 7 – Fase 3: Postman y Newman (Sesiones 4 y 5)
1. **Postman → Import:** los 3 archivos `.json` de la carpeta `postman` (2 colecciones y el entorno). Elija el entorno **Local**.
2. **Run collection** sobre *MiniMarket API*: **30 peticiones, 62 verificaciones, 0 fallas**.
3. Sobre *MiniMarket API - datos CSV* elija `datos-cotizar.csv` en **Iteration data**: **8 iteraciones en verde**.
4. Newman (use **CMD**, no PowerShell, y pegue cada comando en una sola línea):

        npm install -g newman
        cd "C:\Users\TU_USUARIO\IdeaProjects\MiniMarketAmatista\postman"
        newman run MiniMarket-API.postman_collection.json -e local.postman_environment.json
        newman run MiniMarket-API-datos.postman_collection.json -e local.postman_environment.json -d datos-cotizar.csv

> **Importante:** esta colección registra un cliente `api_…`, hace una compra y baja el stock de los Fideos.
> **Antes de la Fase 5 vuelva a importar `sql/minimarket.sql`** para que los datos queden como al inicio.

## PASO 8 – Fase 4: Selenium IDE (Sesión 6)
Instale la extensión **Selenium IDE** en Firefox → **Open an existing project** → `selenium-ide/MiniMarket.side` → ejecute la suite *Humo MiniMarket*.
(Si la extensión no abre el archivo, grabe usted mismo el login con el botón de grabar: es el mismo flujo.)

## PASO 9 – Fase 5: Selenium WebDriver, POM, TestNG y JDBC (Sesiones 7 a 15)
Necesita: **MySQL encendido**, base recién importada y **la tienda corriendo** (Paso 6).

| Qué ejecutar | Cómo |
|---|---|
| Una clase | ▶ junto al nombre de la clase → Run |
| Suite de humo (**8** pruebas) | clic derecho en `pruebas-web/suites/humo.xml` → Run |
| Suite de regresión (**36** pruebas) | clic derecho en `pruebas-web/suites/regresion.xml` → Run |
| Con reporte HTML | ejecute `EjecutarHumo` o `EjecutarRegresion` (paquete `utilidades`); el reporte queda en `pruebas-web/test-output/emailable-report.html` |
| Con Maven | dentro de `pruebas-web`: `mvn test -Dsuite=suites/humo.xml` |

**Velocidad:** cada acción espera 1 segundo para que usted pueda verla. Cámbielo con *Edit Configurations → VM options*:
`-Dpausa=2500` (más lento) o `-Dpausa=0` (sin pausa; recomendado para la regresión completa).
**Otro navegador:** `-Dnavegador=chrome` o `-Dnavegador=edge`.

Al terminar revise en phpMyAdmin: **4 clientes, 11 productos y 1 venta**.

**Capturas automáticas:** al ejecutar las pruebas de `pruebas-web`, cada prueba guarda una captura de pantalla en `pruebas-web/capturas/`
(`…OK.png` si pasó, `…FALLO.png` si falló). Se pueden desactivar con `-Dcapturas=no` o limitar a los fallos con `-Dcapturas=fallos`.
Más detalles y el trabajo con ramas de Git en `docs/05-ramas-y-capturas.md`.

## PASO 10 – Fase 6: Sustentación (Sesión 16)
Siga `docs/03-guion-sustentacion.md` y reúna las capturas de su lista de evidencias.

## Qué tema está en qué archivo
| Sesión | Tema | Archivo |
|---|---|---|
| 1 | QA, QC, casos de prueba | `docs/01-plan-de-pruebas.md` |
| 2 | Camino básico y cobertura | `docs/02-camino-basico.md`, `ReglasVentaCaminoBasicoTest` |
| 3 | JUnit: anotaciones y aserciones | `tienda/src/test/…` |
| 4–5 | Postman y Newman | `postman/` |
| 6 | Selenium IDE | `selenium-ide/MiniMarket.side` |
| 7 | WebDriver y Cross Browser | `utilidades/Navegador.java` |
| 8–9 | Localizadores e interacciones | `LocalizadoresTest`, `pages/` |
| 10 | Relativos y Select | `LocalizadoresTest` |
| 11 | Esperas | `EsperasTest`, `PaginaBase` |
| 12 | Excepciones | `ExcepcionesTest`, `PaginaBase.existe()` |
| 13 | Page Object Model | `pages/` |
| 14 | TestNG: ciclo de vida, DataProvider, grupos | `PruebaBase`, `RegistroDatosTest`, `suites/` |
| 15 | Pruebas con base de datos | `basedatos/`, `CompraBDTest`, `FlujoCompletoTest` |
| 16 | Proyecto final | todo, con `docs/03-guion-sustentacion.md` |

## Problemas comunes
- **`Communications link failure`:** MySQL no está encendido en XAMPP.
- **La tienda no arranca (`Access denied` o `Unknown database`):** falta importar `minimarket.sql` o cambió la clave de MySQL (edite `application.properties` y `BaseDatos.java`).
- **`Port 8080 was already in use`:** otra aplicación usa el puerto; ciérrela o cambie `server.port`.
- **`Connection refused` en Postman, Newman o Selenium:** la tienda no está corriendo.
- **Una prueba de compra falla por stock o datos distintos:** vuelva a importar `minimarket.sql`.
- **IntelliJ no reconoce los módulos:** vea el Paso 2, punto 3.
- **No hay ▶ verde en una prueba:** el JDK del módulo está mal; vea el Paso 2, punto 2.
