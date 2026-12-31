---
slug: lambdas
title: "Lambdas: pasar comportamiento"
summary: "Funciones que se guardan en variables y se pasan como parámetros, y las interfaces que las hacen posibles."
minutes: 35
---
# Un método como parámetro

Quieres filtrar una lista de productos: a veces los baratos, a veces los agotados, a veces los de una marca. ¿Escribes un método por cada filtro?

```java
static List<Producto> baratos(List<Producto> productos) { ... }
static List<Producto> agotados(List<Producto> productos) { ... }
```

El recorrido es idéntico y solo cambia **la pregunta**. Una **lambda** te permite pasar esa pregunta como parámetro:

```java
filtrar(productos, producto -> producto.precio() < 10000);
filtrar(productos, producto -> producto.unidades() == 0);
```

Se lee: "dado un producto, devuelve si su precio es menor que 10.000".

## Cómo se escriben

```java
x -> x * 2                        // un parámetro
(a, b) -> a + b                   // varios
() -> System.out.println("Hola")  // ninguno
texto -> {                        // varias líneas: llaves y return
    String limpio = texto.strip();
    return limpio.toUpperCase();
}
```

## ¿De qué tipo es una lambda?

De una **interfaz funcional**: una interfaz con **un solo método abstracto**. La lambda es la implementación de ese método. ¿Recuerdas `Descuento`, con su único método `aplicar`? Entonces esto ya funciona:

```java
interface Descuento { int aplicar(int total); }

Descuento mitad = total -> total / 2;
mitad.aplicar(50000);              // 25000
```

Java trae las más comunes listas en `java.util.function`:

| Interfaz | Recibe → devuelve | Método | Ejemplo |
|---|---|---|---|
| `Predicate<T>` | `T` → `boolean` | `test` | ¿está agotado? |
| `Function<T, R>` | `T` → `R` | `apply` | producto → su nombre |
| `Consumer<T>` | `T` → nada | `accept` | imprimirlo |
| `Supplier<T>` | nada → `T` | `get` | crear uno nuevo |

Con eso, `filtrar` se escribe una sola vez y sirve para cualquier tipo:

```java
static <T> List<T> filtrar(List<T> lista, Predicate<T> condicion) {
    List<T> resultado = new ArrayList<>();
    for (T elemento : lista) {
        if (condicion.test(elemento)) {
            resultado.add(elemento);
        }
    }
    return resultado;
}
```

## Referencias a métodos

Si la lambda solo llama a un método que ya existe, hay un atajo:

```java
nombres.forEach(nombre -> System.out.println(nombre));
nombres.forEach(System.out::println);       // lo mismo

producto -> producto.nombre()     // equivale a  Producto::nombre
texto -> Integer.parseInt(texto)  // equivale a  Integer::parseInt
() -> new ArrayList<>()           // equivale a  ArrayList::new
```

Usa la que se lea más fácil.

## Ordenar como quieras

`Comparator` es la interfaz para decir cuál va primero, y se arma por piezas:

```java
productos.sort(Comparator.comparing(Producto::nombre));

productos.sort(Comparator.comparing(Producto::categoria)
        .thenComparing(Producto::precio, Comparator.reverseOrder()));
```

La segunda dice: "por categoría y, si empatan, del más caro al más barato". Casi se lee como español.

## Variables de afuera

Una lambda puede usar variables del método donde está, siempre que **no cambien**:

```java
int tope = 10000;
filtrar(productos, p -> p.precio() < tope);    // ✅

int contador = 0;
productos.forEach(p -> contador++);            // ❌ no compila
```

El mensaje es *variables used in lambda should be final or effectively final*. No busques trucos para evitarlo: suele significar que quieres un `for` normal o un stream, que es el tema que sigue.

> 📏 **Lambdas cortas.** Si pasa de tres líneas, sácala a un método con un buen nombre y usa la referencia: `filtrar(pedidos, this::necesitaRevision)`. El nombre explica más que el código.

```quiz
id: quiz-lambdas
title: "Lambdas"
questions:
  - prompt: "¿Qué necesita una interfaz para que puedas usar una lambda en su lugar?"
    options: ["Tener un solo método abstracto", "Estar dentro de java.util.function", "No tener ningún método default", "Recibir al menos un parámetro"]
    answer: 0
    explanation: "Así Java sabe qué método implementa la lambda. Puede tener métodos default y puede ser tuya."
  - prompt: "Necesitas una función que reciba un Cliente y diga si es mayor de edad. ¿Qué tipo usas?"
    options: ["Consumer<Cliente>", "Supplier<Boolean>", "Predicate<Cliente>", "Function<Boolean, Cliente>"]
    answer: 2
    explanation: "Predicate recibe un objeto y responde sí o no."
  - prompt: "¿Cuál es equivalente a c -> c.nombre()?"
    options: ["Cliente.nombre()", "Cliente::nombre", "c::nombre()", "new Cliente::nombre"]
    answer: 1
    explanation: "Una referencia a método se escribe con :: y sin paréntesis, porque no lo llama: lo señala."
  - prompt: "Dentro de una lambda haces total += precio, con total declarado afuera como int. ¿Qué pasa?"
    options: ["Funciona, y total queda con la suma al terminar", "Compila, pero total conserva su valor inicial", "Lanza una excepción al ejecutar", "No compila: esa variable no puede cambiar"]
    answer: 3
    explanation: "Las variables locales capturadas deben ser finales o comportarse como si lo fueran."
```

```codigo
id: codigo-lambdas
title: "Un buscador flexible"
points: 20
language: java
prompt: |
  Completa dos métodos genéricos y úsalos desde `main`:

  - `filtrar(lista, condicion)`: devuelve los elementos que cumplen.
  - `transformar(lista, funcion)`: devuelve una lista nueva con el resultado de aplicar la función a cada elemento.

  Luego completa el `main` **solo con lambdas o referencias a métodos**, para imprimir:

  1. Los nombres de los productos con precio menor que `tope`.
  2. Los productos agotados, en mayúsculas.
  3. Todos los nombres, ordenados por categoría y luego del más caro al más barato.
starter: |
  import java.util.*;
  import java.util.function.*;

  record Producto(String nombre, String categoria, int precio, int unidades) {}

  public class Main {
      // filtrar y transformar aquí

      public static void main(String[] args) {
          List<Producto> productos = List.of(
                  new Producto("Leche", "lácteos", 4200, 0),
                  new Producto("Queso", "lácteos", 15000, 6),
                  new Producto("Pan", "panadería", 6000, 12),
                  new Producto("Torta", "panadería", 38000, 0));
          int tope = 10000;

          // Tu código aquí
      }
  }
expectedOutput: |
  Baratos: [Leche, Pan]
  Agotados: [LECHE, TORTA]
  Ordenados: [Queso, Leche, Torta, Pan]
hints:
  - "transformar necesita dos parámetros de tipo: static <T, R> List<R> transformar(List<T> lista, Function<T, R> funcion)."
  - "List.of no se puede ordenar: copia la lista primero."
rubric: |
  La salida debe coincidir. Verifica: métodos genéricos con Predicate<T> y Function<T, R>; main los reutiliza sin ciclos propios;
  Comparator.comparing con thenComparing y reverseOrder; copia de la lista antes de ordenar. Si usó streams, felicita y pide la
  versión con sus propios métodos: máximo 80. Penaliza filtros escritos a mano para cada caso.
```
