---
slug: agrupar-y-resumir
title: "Agrupar y resumir datos"
summary: "Collectors para responder preguntas de negocio: totales por ciudad, promedios y reportes."
minutes: 35
---
# Las preguntas que hace un jefe

*"¿Cuánto vendimos por ciudad? ¿Cuál es el producto más vendido? ¿Qué clientes compraron más de una vez?"* Casi todas tienen la misma forma: **agrupar** y luego **resumir** cada grupo.

En la lección de mapas lo hiciste con `merge` y `computeIfAbsent`. Con streams se hace con `collect` y los **Collectors**, que son recetas para juntar los elementos.

```java
record Venta(String ciudad, String producto, int valor) {}
```

## `groupingBy`: un grupo por clave

```java
Map<String, List<Venta>> porCiudad = ventas.stream()
        .collect(Collectors.groupingBy(Venta::ciudad));
```

El resultado es un mapa: la clave es la ciudad y el valor es la lista de sus ventas.

Casi nunca quieres la lista, sino un **resumen**. Se pide con un segundo parámetro:

```java
Map<String, Integer> totalPorCiudad = ventas.stream()
        .collect(Collectors.groupingBy(Venta::ciudad,
                Collectors.summingInt(Venta::valor)));

Map<String, Long> cantidadPorCiudad = ventas.stream()
        .collect(Collectors.groupingBy(Venta::ciudad, Collectors.counting()));
```

```mermaid
flowchart LR
    V["ventas"] --> G{"groupingBy<br/>ciudad"}
    G --> C["Cali<br/>300, 200"] --> SC["summingInt<br/>500"]
    G --> P["Pasto<br/>50"] --> SP["summingInt<br/>50"]
```

| Resumen | Entrega |
|---|---|
| `counting()` | Cuántos (`Long`) |
| `summingInt(f)` | La suma |
| `averagingInt(f)` | El promedio (`Double`) |
| `mapping(f, otro)` | Transforma antes de resumir |
| `maxBy(comparador)` | El mayor de cada grupo |

Para que las claves salgan ordenadas, pide un `TreeMap` en el medio:

```java
Collectors.groupingBy(Venta::ciudad, TreeMap::new, Collectors.counting())
```

## `partitioningBy`: solo dos grupos

```java
Map<Boolean, List<Venta>> partes = ventas.stream()
        .collect(Collectors.partitioningBy(venta -> venta.valor() >= 100000));

partes.get(true);      // las grandes
partes.get(false);     // las demás
```

## `toMap`: armar un índice

```java
Map<String, Producto> porCodigo = productos.stream()
        .collect(Collectors.toMap(Producto::codigo, producto -> producto));
```

> ⚠️ Si dos elementos tienen la misma clave, `toMap` lanza `IllegalStateException`. Es bueno que avise. Si repetirse es normal, di qué hacer con un tercer parámetro: `(anterior, nuevo) -> nuevo`.

## `joining`: unir textos

```java
String resumen = ventas.stream()
        .map(Venta::producto)
        .distinct()
        .collect(Collectors.joining(", ", "[", "]"));     // [café, pan]
```

¿Recuerdas el truco para quitar la coma sobrante con `StringBuilder`? Ya no hace falta.

## Ordenar por el resultado

Un mapa se ordena por clave, pero el jefe quiere las ciudades **de mayor a menor venta**. Vuelve a hacer un stream con las parejas del mapa:

```java
totalPorCiudad.entrySet().stream()
        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
        .limit(3)
        .forEach(e -> System.out.println(e.getKey() + ": $" + e.getValue()));
```

Los tipos `<String, Integer>` están ahí porque al encadenar `.reversed()` Java no alcanza a deducirlos.

## Traducir la pregunta

Antes de escribir código, divide la pregunta en tres:

> *"¿Cuánto vendió cada ciudad en productos de más de 10.000?"*

1. **¿Qué elementos cuentan?** Los de más de 10.000: `filter`.
2. **¿Por qué se agrupa?** Por ciudad: `groupingBy`.
3. **¿Qué se calcula?** La suma: `summingInt`.

Es exactamente el mismo razonamiento de SQL, con `WHERE`, `GROUP BY` y `SUM`. Cuando llegues al curso de bases de datos ya vas a tener la mitad ganada. Y un aviso: si los datos están en una base, **deja que ella agrupe**. Traer un millón de filas para sumarlas en Java es un error común.

```quiz
id: quiz-agrupar
title: "Agrupar y resumir"
questions:
  - prompt: "groupingBy(Empleado::area) sin segundo parámetro. ¿Qué tipo de valores tiene el mapa?"
    options: ["Long, con la cantidad de empleados de cada área", "Boolean, según si el área tiene empleados", "List<Empleado>", "Empleado"]
    answer: 2
    explanation: "Por defecto cada clave queda con la lista de sus elementos."
  - prompt: "Usas toMap(Cliente::cedula, c -> c) y hay dos clientes con la misma cédula. ¿Qué pasa?"
    options: ["Se conserva el primero sin avisar", "Lanza una excepción", "Se conserva el último sin avisar", "Se guarda una lista con los dos clientes en esa clave"]
    answer: 1
    explanation: "Es IllegalStateException. Te obliga a decidir qué hacer con los duplicados."
  - prompt: "Quieres el salario promedio por ciudad. ¿Cuál es la combinación correcta?"
    options: ["groupingBy(ciudad, averagingInt(salario))", "partitioningBy(ciudad, counting())", "toMap(salario, ciudad) y luego un ciclo", "groupingBy(salario, mapping(ciudad, toList()))"]
    answer: 0
    explanation: "Se agrupa por ciudad y se resume con el promedio. partitioningBy solo admite condiciones de sí o no."
  - prompt: "Las ventas están en una base de datos con dos millones de filas. ¿Dónde sumas por ciudad?"
    options: ["En Java, con groupingBy, porque los streams son perezosos", "En Java, con un ciclo, porque usa menos memoria que un stream", "En el navegador, para no cargar el servidor", "En la base de datos"]
    answer: 3
    explanation: "Agrupar es su especialidad, y así por la red solo viaja el resultado."
```

```codigo
id: codigo-agrupar
title: "Reporte de domicilios"
points: 25
language: java
prompt: |
  Con la lista de domicilios, imprime usando streams y Collectors:

  1. El total por barrio, en orden alfabético de barrio.
  2. Cuántos llegaron a tiempo y cuántos tarde (tarde es más de 40 minutos).
  3. El repartidor con más entregas y su cantidad.
  4. Los barrios de cada repartidor, sin repetir, ordenados y unidos con ` + `. Los repartidores, en orden alfabético.
starter: |
  import java.util.*;
  import java.util.stream.*;

  record Domicilio(String repartidor, String barrio, int valor, int minutos) {}

  public class Main {
      public static void main(String[] args) {
          List<Domicilio> domicilios = List.of(
                  new Domicilio("Nico", "Laureles", 32000, 25),
                  new Domicilio("Sara", "Belén", 18000, 55),
                  new Domicilio("Nico", "Belén", 41000, 38),
                  new Domicilio("Sara", "Laureles", 27000, 40),
                  new Domicilio("Nico", "Laureles", 15000, 47));

          // Tu código aquí
      }
  }
expectedOutput: |
  {Belén=59000, Laureles=74000}
  A tiempo: 3, tarde: 2
  Más entregas: Nico (3)
  Nico: Belén + Laureles
  Sara: Belén + Laureles
hints:
  - "Para el 2, partitioningBy con counting. Los valores son Long."
  - "Para el 4, agrupa con mapping(Domicilio::barrio, toCollection(TreeSet::new)) y une cada conjunto con String.join."
rubric: |
  La salida debe coincidir. Verifica: groupingBy con TreeMap::new y summingInt; partitioningBy o dos conteos, con 40 minutos exactos a
  tiempo; counting y luego el máximo por valor sobre entrySet; agrupación con mapping y sin repetidos. Penaliza ciclos y repetir el
  recorrido por cada barrio escrito a mano. Si queda difícil de leer, sugiere separar en métodos con nombre.
```
