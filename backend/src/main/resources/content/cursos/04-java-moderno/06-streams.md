---
slug: streams
title: "Streams: describir qué quieres"
summary: "Filtrar, transformar y reducir colecciones encadenando pasos que se leen como una frase."
minutes: 40
---
# Del "cómo" al "qué"

Quieres los nombres de los productos agotados, en orden alfabético. Con un ciclo:

```java
List<String> nombres = new ArrayList<>();
for (Producto producto : productos) {
    if (producto.unidades() == 0) {
        nombres.add(producto.nombre());
    }
}
nombres.sort(null);
```

Con un **stream**:

```java
List<String> nombres = productos.stream()
        .filter(producto -> producto.unidades() == 0)
        .map(Producto::nombre)
        .sorted()
        .toList();
```

El ciclo cuenta **cómo** hacerlo paso a paso. El stream dice **qué** quieres: filtra, transforma, ordena, entrega una lista.

## Una línea de ensamblaje

```mermaid
flowchart LR
    A[Fuente<br/>productos] --> B[filter]
    B --> C[map]
    C --> D[sorted]
    D --> E[Final<br/>toList]
```

Todo stream tiene tres partes: una **fuente**, cero o más pasos **intermedios** y **una operación final** que produce el resultado.

| Intermedias | Qué hacen |
|---|---|
| `filter(condición)` | Deja pasar los que cumplen |
| `map(función)` | Convierte cada elemento en otra cosa |
| `sorted()` / `sorted(comparador)` | Ordena |
| `distinct()` | Quita repetidos |
| `limit(n)` / `skip(n)` | Toma o salta los primeros |

| Finales | Qué entregan |
|---|---|
| `toList()` | Una lista inmutable |
| `count()` | Cuántos quedaron |
| `anyMatch` / `allMatch` / `noneMatch` | `true` o `false` |
| `findFirst()` | El primero, si existe |
| `forEach(acción)` | Nada: ejecuta algo con cada uno |

## Tres cosas que sorprenden

**1. No modifican la lista original.** `productos` queda igual. El resultado es algo nuevo.

**2. Nada ocurre hasta la operación final.** Los pasos intermedios son **perezosos**: solo se anotan.

```java
productos.stream().filter(p -> {
    System.out.println("Revisando " + p.nombre());
    return true;
});                                  // no imprime nada: falta la operación final
```

Gracias a eso, `findFirst()` puede parar apenas encuentra el primero sin recorrer los demás.

**3. Un stream se usa una sola vez.** Si lo guardas en una variable y lo recorres dos veces, lanza `IllegalStateException`. Crea otro con `.stream()`.

## Números

Para sumar o promediar, pasa a un stream de números con `mapToInt`:

```java
int total = productos.stream()
        .mapToInt(producto -> producto.precio() * producto.unidades())
        .sum();

double promedio = productos.stream()
        .mapToInt(Producto::precio)
        .average()
        .orElse(0);          // ¿y si la lista está vacía? Hay que decidir
```

También sirven `max()`, `min()` e `IntStream.rangeClosed(1, 10)`, que genera los números del 1 al 10.

`reduce` es la versión general: combina todos los elementos en uno solo.

```java
int producto = Stream.of(2, 3, 4).reduce(1, (acumulado, n) -> acumulado * n);   // 24
```

## Listas dentro de listas: `flatMap`

Cada pedido tiene varias líneas. ¿Todos los productos vendidos, en una sola lista?

```java
List<String> vendidos = pedidos.stream()
        .flatMap(pedido -> pedido.lineas().stream())   // de pedidos a líneas
        .map(Linea::producto)
        .distinct()
        .toList();
```

`map` daría una lista de listas. `flatMap` las **aplana**.

## ¿Stream o `for`?

**Stream** para filtrar, transformar y resumir. **`for`** cuando hay varios efectos por elemento, cuando necesitas excepciones comprobadas, o cuando el stream queda tan enredado que hay que leerlo tres veces.

Dentro de un stream, evita modificar cosas de afuera:

```java
List<String> nombres = new ArrayList<>();
productos.stream().map(Producto::nombre).forEach(nombres::add);     // ❌ un for disfrazado
List<String> mejor = productos.stream().map(Producto::nombre).toList();   // ✅
```

**Formato:** un paso por línea. Se lee como una receta y, cuando algo falla, el error señala el paso exacto.

```quiz
id: quiz-streams
title: "Streams"
questions:
  - prompt: "Escribes lista.stream().filter(x -> x > 5); y nada más. ¿Qué pasa?"
    options: ["La lista original pierde los elementos menores o iguales a 5", "Se filtra la lista y el resultado queda guardado en memoria", "No compila", "No se filtra nada"]
    answer: 3
    explanation: "Falta la operación final. Los pasos intermedios son perezosos y además nunca cambian la lista original."
  - prompt: "Tienes una lista de Cliente y quieres una lista con sus correos. ¿Qué operación usas?"
    options: ["map", "filter", "reduce", "limit"]
    answer: 0
    explanation: "map convierte cada elemento en otra cosa. filter solo decide cuáles pasan."
  - prompt: "¿Cuál es la forma más clara de saber si hay algún pedido vencido?"
    options: ["pedidos.stream().filter(Pedido::vencido).toList().size() > 0", "pedidos.stream().map(Pedido::vencido).count() > 0", "pedidos.stream().anyMatch(Pedido::vencido)", "pedidos.stream().allMatch(Pedido::vencido)"]
    answer: 2
    explanation: "Dice exactamente lo que preguntas y para en el primero que encuentra. La segunda cuenta todos los pedidos, vencidos o no."
  - prompt: "Cada curso tiene una lista de estudiantes. ¿Cómo obtienes un solo stream con todos los estudiantes?"
    options: ["Con map, porque convierte cada curso en su lista de estudiantes", "Con flatMap", "Con distinct", "Con sorted y un comparador de cursos"]
    answer: 1
    explanation: "map produciría un stream de listas. flatMap las une en un solo stream de estudiantes."
```

```codigo
id: codigo-streams
title: "El tablero de una tienda"
points: 25
language: java
prompt: |
  Calcula estos datos con streams, **sin ciclos**:

  1. Los clientes distintos que han comprado, en orden alfabético.
  2. El total vendido (precio por cantidad de todas las líneas).
  3. Los 2 productos más caros vendidos, sin repetir.
  4. Si algún pedido no tiene líneas.
starter: |
  import java.util.*;
  import java.util.stream.*;

  record Linea(String producto, int precio, int cantidad) {}
  record Pedido(String cliente, List<Linea> lineas) {}

  public class Main {
      public static void main(String[] args) {
          Linea cafe = new Linea("Café", 18000, 2);
          Linea pan = new Linea("Pan", 6000, 1);
          Linea queso = new Linea("Queso", 15000, 1);
          List<Pedido> pedidos = List.of(
                  new Pedido("Marta", List.of(cafe, pan)),
                  new Pedido("Ana", List.of(queso)),
                  new Pedido("Marta", List.of(cafe, queso)),
                  new Pedido("Luis", List.of()));

          // Tu código aquí. Ojo: Luis no ha comprado nada.
      }
  }
expectedOutput: |
  Clientes: [Ana, Marta]
  Total: $108000
  Más caros: [Café, Queso]
  ¿Pedidos vacíos? true
hints:
  - "Para llegar a las líneas desde los pedidos usa flatMap."
  - "Ordena las líneas de mayor a menor precio, pásalas a su nombre, quita repetidos y limita a 2."
rubric: |
  La salida debe coincidir. Verifica: filter de pedidos con líneas, map, distinct y sorted; flatMap con mapToInt y sum; sorted con
  comparador descendente, map, distinct y limit(2) en un orden correcto (limit antes de distinct daría solo Café); anyMatch con
  isEmpty. Penaliza ciclos, forEach que llena listas externas o reduce donde sum es más claro.
```
