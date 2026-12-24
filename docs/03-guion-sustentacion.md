# Guion para la sustentación (Sesión 16) – unos 12 minutos
1. **Problema (1 min):** ¿por qué probar? Una tienda puede mostrar "Compra registrada" y no haber guardado la venta ni descontado el stock. Presente el logo y qué hace MiniMarket Amatista.
2. **Plan de pruebas (1 min):** `docs/01-plan-de-pruebas.md`: pirámide de pruebas y reglas de negocio.
3. **Unitarias (2 min):** grafo del camino básico (`docs/02-camino-basico.md`), V(G) = 5, ejecutar `ReglasVentaCaminoBasicoTest` (verde) y mostrar la cobertura.
4. **API (2 min):** levantar `MiniMarketApplication`, correr la colección de Postman (30 peticiones) y Newman. Mostrar el flujo: la petición 22 guarda el stock, la 23 compra y la 24 comprueba que bajó 1.
5. **Interfaz (2 min):** abrir un script de Selenium IDE; luego `LocalizadoresTest`, `ExcepcionesTest` y `EsperasTest` en WebDriver (explicar por qué `sinEsperaFalla` falla a propósito).
6. **Patrones (1 min):** carpeta `pages/` (Page Object Model) y `PruebaBase` (ciclo de vida de TestNG).
7. **Base de datos (2 min):** `FlujoCompletoTest` con pausa de 2 s: preparar → actuar → verificar en pantalla y BD → limpiar.
8. **Resultados (1 min):** reportes de humo (8) y regresión (48) y la BD como al inicio (4 clientes, 11 productos, 1 venta).
9. **Conclusiones:** qué se automatizó, qué hallazgos se encontraron (H-01 a H-03) y qué mejoraría.

## Lista de evidencias (capturas)
- [ ] 49 pruebas JUnit en verde y la cobertura de `ReglasVenta`
- [ ] Postman: 30 peticiones en verde y la colección CSV (8 iteraciones)
- [ ] Newman con 0 fallas
- [ ] `emailable-report.html` de humo y de regresión
- [ ] phpMyAdmin: 4 clientes, 11 productos y 1 venta después de ejecutar
