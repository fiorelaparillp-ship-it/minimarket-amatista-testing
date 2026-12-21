# Método del camino básico – `ReglasVenta.validarCompra`
(Sesión 2: caja blanca y cobertura)

```java
public Validacion validarCompra(int cantidad, int stock, boolean clienteActivo) {
    if (!clienteActivo)             { return CLIENTE_BLOQUEADO; }   // decisión 1
    if (cantidad <= 0)              { return CANTIDAD_INVALIDA; }   // decisión 2
    if (cantidad > MAX_POR_COMPRA)  { return EXCEDE_LIMITE; }       // decisión 3
    if (cantidad > stock)           { return STOCK_INSUFICIENTE; }  // decisión 4
    return OK;
}
```

## Grafo de flujo
```mermaid
flowchart TD
    N1["1: !clienteActivo ?"] -- sí --> N2["2: CLIENTE_BLOQUEADO"]
    N1 -- no --> N3["3: cantidad <= 0 ?"]
    N3 -- sí --> N4["4: CANTIDAD_INVALIDA"]
    N3 -- no --> N5["5: cantidad > 10 ?"]
    N5 -- sí --> N6["6: EXCEDE_LIMITE"]
    N5 -- no --> N7["7: cantidad > stock ?"]
    N7 -- sí --> N8["8: STOCK_INSUFICIENTE"]
    N7 -- no --> N9["9: OK"]
    N2 --> N10((fin))
    N4 --> N10
    N6 --> N10
    N8 --> N10
    N9 --> N10
```

## Complejidad ciclomática
- Por aristas y nodos: V(G) = A − N + 2 = 13 − 10 + 2 = **5**
- Por decisiones: V(G) = 4 + 1 = **5**

## Caminos independientes y su prueba
| Camino | Recorrido | Datos de entrada (cantidad, stock, activo) | Prueba JUnit |
|---|---|---|---|
| 1 | 1 → 2 → fin | 1, 10, no | `camino1_clienteBloqueado` |
| 2 | 1 → 3 → 4 → fin | 0, 10, sí | `camino2_cantidadInvalida` |
| 3 | 1 → 3 → 5 → 6 → fin | 11, 50, sí | `camino3_excedeElLimite` |
| 4 | 1 → 3 → 5 → 7 → 8 → fin | 5, 3, sí | `camino4_stockInsuficiente` |
| 5 | 1 → 3 → 5 → 7 → 9 → fin | 2, 10, sí | `camino5_compraPermitida` |

Además hay otros dos métodos con 2 decisiones cada uno (V(G) = 3): `porcentajeDescuento` y `estadoDeStock`. Se prueban con valores límite en `ReglasVentaCalculosTest`.

## Cobertura
En IntelliJ: clic derecho en `ReglasVentaCaminoBasicoTest` → **Run … with Coverage**.
`ReglasVenta` debe quedar cerca del **100 %** de líneas y ramas (ejecute también `ReglasVentaCalculosTest` para cubrir los otros métodos). Tome una captura para el informe.
