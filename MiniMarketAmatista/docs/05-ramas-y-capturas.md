# Capturas automáticas y ramas de Git

## 1. Capturas de pantalla automáticas (Selenium)
Las pruebas de `pruebas-web` toman capturas **solas** y las guardan en:

    pruebas-web/capturas/

| Archivo | Cuándo se crea |
|---|---|
| `Clase.metodo.OK.png` | al terminar una prueba que **pasó** |
| `Clase.metodo.FALLO.png` | al terminar una prueba que **falló** (muestra cómo estaba la pantalla) |
| `Clase.metodo-dato1-dato2.OK.png` | pruebas con DataProvider: una captura por fila de datos |
| `FlujoCompleto.paso1-catalogo.png` … `paso4-…` | pasos importantes de `FlujoCompletoTest` |

- Los nombres **no llevan fecha**: cada ejecución reemplaza a la anterior, así la carpeta siempre tiene la evidencia de la última ejecución.
- Se controlan con una opción en *Edit Configurations → VM options*:
  `-Dcapturas=todas` (por defecto) · `-Dcapturas=fallos` (solo si falla) · `-Dcapturas=no` (ninguna).
- Cómo funciona: `PruebaBase` recibe de TestNG el resultado de cada prueba (`ITestResult`); si pasó o falló, la clase `utilidades/Capturas` pide al navegador la imagen (`TakesScreenshot`) y la guarda como PNG. Una captura que falla nunca hace fallar la prueba.
- Se suben a GitHub junto con el proyecto (la carpeta ya no está en `.gitignore`).

## 2. Ramas de Git (3 ramas)
Una **rama** es una línea de trabajo paralela. Sirve para probar cambios sin dañar la versión que ya funciona.

| Rama | Para qué sirve | Regla |
|---|---|---|
| `main` | La versión **estable y entregable** | Solo recibe código que ya se probó |
| `develop` | Donde se **juntan** los cambios nuevos | Se prueba aquí antes de pasar a `main` |
| `feature/capturas-automaticas` | El **trabajo en curso** de una función nueva | Se crea desde `develop` y se borra o conserva al terminar |

Flujo: `feature/…` → (Pull Request) → `develop` → (Pull Request) → `main`

### Comandos
```
# 1. Crear develop desde main
git checkout main
git pull
git checkout -b develop
git push -u origin develop

# 2. Crear la rama de trabajo desde develop
git checkout -b feature/capturas-automaticas

# 3. Hacer los cambios, y luego
git add .
git commit -m "Agregar capturas automaticas de pantalla en las pruebas de Selenium"
git push -u origin feature/capturas-automaticas
```
En GitHub: **Compare & pull request** → base `develop` ← compare `feature/capturas-automaticas` → **Create pull request** → **Merge pull request**.
Luego otro Pull Request: base `main` ← compare `develop` → **Merge**.

### Qué mostrar en la sustentación
- En GitHub, el selector de ramas con las 3 ramas, o la página `…/branches`.
- La pestaña **Pull requests → Closed**, con los dos Pull Requests fusionados.
- **Insights → Network**: el dibujo de las ramas y sus uniones.
