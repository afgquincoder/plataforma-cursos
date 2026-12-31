---
slug: mapas
title: "Mapas: buscar por clave"
summary: "Asociar claves con valores para contar, agrupar y buscar sin recorrer todo."
minutes: 35
---
# El diccionario de Java

Para encontrar una palabra en un diccionario no lees desde la A: vas directo. Un `Map` funciona así. Guarda parejas de **clave** y **valor**, y con la clave encuentra el valor de inmediato.

```java
Map<String, Integer> precios = new HashMap<>();
precios.put("café", 18000);
precios.put("panela", 4500);

precios.get("café");              // 18000
precios.get("arroz");             // null: no está
precios.containsKey("panela");    // true
precios.put("café", 19000);       // la clave ya existe: reemplaza el valor
precios.remove("panela");
```

Las claves **no se repiten**. Los valores sí pueden repetirse.

## Cuidado con el `null` de `get`

```java
int precio = precios.get("arroz");     // 💥 NullPointerException
```

`get` devuelve `null`, y Java intenta convertirlo en un `int`. Decide siempre qué pasa cuando la clave no está:

```java
int precio = precios.getOrDefault("arroz", 0);
```

## Recorrer un mapa

```java
for (Map.Entry<String, Integer> entrada : precios.entrySet()) {
    System.out.println(entrada.getKey() + ": $" + entrada.getValue());
}
```

También tienes `keySet()` para solo las claves y `values()` para solo los valores.

Igual que con los conjuntos, `HashMap` no garantiza ningún orden, `LinkedHashMap` conserva el de inserción y `TreeMap` ordena por clave.

> 💡 **`var`** le pide a Java que deduzca el tipo: `for (var entrada : precios.entrySet())`. Es útil cuando el tipo es largo y se entiende por el contexto. Si al leerlo te preguntas "¿y esto qué es?", escribe el tipo.

## Patrón 1: contar

Vas a contar cosas toda tu vida profesional: pedidos por ciudad, errores por día, votos por candidato.

```java
Map<String, Integer> pedidosPorCiudad = new TreeMap<>();
for (String ciudad : List.of("Cali", "Pasto", "Cali", "Cali")) {
    pedidosPorCiudad.merge(ciudad, 1, Integer::sum);
}
System.out.println(pedidosPorCiudad);     // {Cali=3, Pasto=1}
```

`merge` dice: "si la clave no está, pon `1`. Si está, combina el valor que hay con `1` sumándolos". `Integer::sum` es una forma corta de decir "usa el método `sum`".

## Patrón 2: agrupar

```java
Map<String, List<String>> alumnosPorCurso = new TreeMap<>();
alumnosPorCurso.computeIfAbsent("Java", curso -> new ArrayList<>()).add("Ana");
alumnosPorCurso.computeIfAbsent("Java", curso -> new ArrayList<>()).add("Luis");
System.out.println(alumnosPorCurso);      // {Java=[Ana, Luis]}
```

`computeIfAbsent` devuelve la lista de esa clave, y si no existe la crea primero.

## Patrón 3: un índice para no buscar

Tienes 5.000 productos en una lista y 1.000 pedidos que mencionan un código. Buscar cada código recorriendo la lista son hasta **5 millones** de comparaciones. Con un índice son 5.000 para armarlo y 1.000 búsquedas directas:

```java
Map<String, Producto> porCodigo = new HashMap<>();
for (Producto producto : productos) {
    porCodigo.put(producto.codigo(), producto);
}
```

Un ciclo dentro de otro ciclo que solo busca coincidencias casi siempre se arregla con un mapa. Es la optimización que más preguntan en entrevistas para cargos junior.

## Qué puede ser una clave

Cualquier objeto con `equals` y `hashCode` correctos que **no cambie**. `String`, los números, los enums y los records son excelentes claves. Si usas un objeto que cambia después de guardarlo, el mapa lo busca en el lugar equivocado y no lo encuentra.

Cuando la clave es un enum, existe `EnumMap`, que es más rápido y respeta el orden en que declaraste los valores.

```quiz
id: quiz-mapas
title: "Mapas"
questions:
  - prompt: "mapa tiene {a=1}. Ejecutas mapa.put(\"a\", 5). ¿Qué queda?"
    options: ["{a=1, a=5}, porque guarda las dos parejas", "{a=5}", "{a=6}", "Lanza una excepción por clave repetida"]
    answer: 1
    explanation: "Las claves son únicas: put reemplaza el valor anterior. Para sumar se usa merge."
  - prompt: "int total = ventas.get(\"Leticia\"); lanza NullPointerException. ¿Cuál es la causa más probable?"
    options: ["La variable ventas se declaró como HashMap y no como TreeMap", "El valor guardado para Leticia era exactamente cero", "El mapa se recorrió antes de usar el método get", "Leticia no está en el mapa y null no cabe en un int"]
    answer: 3
    explanation: "get devuelve null y falla al convertirlo a int. getOrDefault(\"Leticia\", 0) lo resuelve."
  - prompt: "Quieres imprimir las ventas por ciudad en orden alfabético. ¿Qué implementación te sirve sin código extra?"
    options: ["TreeMap", "HashMap", "LinkedHashMap", "EnumMap"]
    answer: 0
    explanation: "TreeMap mantiene las claves ordenadas."
  - prompt: "Para cada factura recorres toda la lista de clientes buscando su cédula. ¿Qué mejora aplicarías?"
    options: ["Ordenar las facturas por fecha antes de empezar el ciclo", "Cambiar la lista de clientes por una LinkedList", "Armar una vez un mapa de cédula a cliente", "Dividir el ciclo en dos métodos más pequeños"]
    answer: 2
    explanation: "El índice cambia una búsqueda completa por factura por un acceso directo."
```

```codigo
id: codigo-inventario
title: "Movimientos de inventario"
points: 20
language: java
prompt: |
  Una tienda registra entradas y salidas de bodega. Cada movimiento tiene un producto y una cantidad: positiva si entra, negativa
  si sale. Escribe:

  - `existencias(movimientos)`: un mapa ordenado alfabéticamente con el total por producto.
  - `agotados(existencias)`: la lista de productos con cero o menos unidades.
  - `historial(movimientos)`: un mapa que agrupa todas las cantidades de cada producto, en el orden en que aparecieron los productos.
starter: |
  import java.util.*;

  record Movimiento(String producto, int cantidad) {}

  public class Main {
      // Tus métodos static aquí

      public static void main(String[] args) {
          List<Movimiento> movimientos = List.of(
                  new Movimiento("panela", 20),
                  new Movimiento("café", 10),
                  new Movimiento("panela", -5),
                  new Movimiento("arroz", 8),
                  new Movimiento("café", -10));

          Map<String, Integer> existencias = existencias(movimientos);
          System.out.println(existencias);
          System.out.println("Agotados: " + agotados(existencias));
          System.out.println(historial(movimientos));
      }
  }
expectedOutput: |
  {arroz=8, café=0, panela=15}
  Agotados: [café]
  {panela=[20, -5], café=[10, -10], arroz=[8]}
hints:
  - "existencias es el patrón de contar, pero sumando la cantidad en vez de 1."
  - "historial es el patrón de agrupar con computeIfAbsent sobre un LinkedHashMap."
rubric: |
  La salida debe coincidir. Lo esperado: TreeMap con merge; recorrido de entrySet con condición <= 0; LinkedHashMap con
  computeIfAbsent. Acepta containsKey/get/put, pero muestra la versión corta. Penaliza recorrer la lista completa una vez por cada
  producto y usar HashMap confiando en el orden.
```
