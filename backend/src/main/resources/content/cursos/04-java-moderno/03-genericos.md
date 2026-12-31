---
slug: genericos
title: "Genéricos: código que sirve para muchos tipos"
summary: "Qué significa la T entre los símbolos, cómo escribir tus propias clases genéricas y cuándo no hacen falta."
minutes: 30
---
# ¿Qué hay detrás de `<String>`?

Antes de 2004, una lista guardaba "cualquier cosa":

```java
List nombres = new ArrayList();      // ❌ sin tipo
nombres.add("Ana");
nombres.add(42);                     // nadie lo impide
String s = (String) nombres.get(1);  // 💥 ClassCastException al ejecutar
```

Los **genéricos** mueven ese error de la noche del lanzamiento al momento en que escribes:

```java
List<String> nombres = new ArrayList<>();
nombres.add(42);                     // ❌ no compila
String s = nombres.get(0);           // sin cast
```

A un tipo con parámetros, como `List<String>`, se le dan "los datos que faltan" entre `< >`.

> Los genéricos solo aceptan objetos. Para números se usan las clases envoltorio: `Integer`, `Long`, `Double`. Java convierte entre `int` e `Integer` automáticamente. Compara `Integer` con `equals` y nunca con `==`, porque son objetos.

## Tu propia clase genérica

Imagina que varias partes de tu sistema muestran resultados por páginas: productos, clientes, pedidos. ¿Escribes `PaginaProductos`, `PaginaClientes` y `PaginaPedidos`? No: escribes una sola con un tipo por definir.

```java
record Pagina<T>(List<T> elementos, int numero, int totalPaginas) {
    boolean hayMas() {
        return numero < totalPaginas;
    }
}

Pagina<String> clientes = new Pagina<>(List.of("Ana", "Luis"), 1, 3);
Pagina<Integer> codigos = new Pagina<>(List.of(101, 102), 3, 3);

String primero = clientes.elementos().get(0);   // Java sabe que es String
```

`T` es un **parámetro de tipo**: un nombre que se reemplaza por el tipo real al usarla. Por convención se usa una letra: `T` de tipo, `E` de elemento, `K` y `V` de clave y valor.

Este `Pagina<T>` no es un juguete: Spring tiene una clase `Page<T>` casi igual, y la usarás en tu API.

## Métodos genéricos

Un método también puede tener su propio parámetro. Se declara **antes** del tipo de retorno:

```java
static <T> T ultimo(List<T> lista) {
    return lista.get(lista.size() - 1);
}

String nombre = ultimo(List.of("Ana", "Luis"));   // "Luis"
int numero = ultimo(List.of(4, 8, 15));           // 15
```

## Poner condiciones

Si quieres el mayor de una lista, necesitas poder **comparar** los elementos. Con `extends` exiges que el tipo sepa hacerlo:

```java
static <T extends Comparable<T>> T mayor(List<T> lista) {
    T mayor = lista.get(0);
    for (T elemento : lista) {
        if (elemento.compareTo(mayor) > 0) {
            mayor = elemento;
        }
    }
    return mayor;
}
```

`compareTo` devuelve un número positivo si el primero va después, negativo si va antes y cero si empatan. `String`, los números y las fechas ya implementan `Comparable`.

## Una sorpresa: `List<Gato>` no es una `List<Animal>`

Un `Gato` es un `Animal`, pero esto no compila:

```java
List<Gato> gatos = new ArrayList<>();
List<Animal> animales = gatos;      // ❌
animales.add(new Perro());          // porque esto metería un perro en la lista de gatos
```

Si un método solo va a **leer**, puedes aceptar cualquier subtipo con el comodín `?`:

```java
static void saludarTodos(List<? extends Animal> animales) {
    for (Animal animal : animales) {
        animal.saludar();
    }
}
```

Los comodines los vas a **leer** mucho en la documentación y a **escribir** poco. Con entender esa línea te alcanza por ahora.

> ⚖️ **¿Cuándo crear algo genérico?** Cuando ya tienes dos o tres clases que solo se diferencian en el tipo. Si empiezas por el genérico, terminas con código difícil de leer que se usa una sola vez.

```quiz
id: quiz-genericos
title: "Genéricos"
questions:
  - prompt: "¿Cuál es la ventaja principal de List<String> sobre una List sin tipo?"
    options: ["Ocupa bastante menos memoria cuando tiene muchos elementos", "Los errores de tipo aparecen al compilar", "Permite guardar textos y números en la misma lista", "Mantiene los elementos ordenados"]
    answer: 1
    explanation: "El compilador impide meter algo que no corresponde y evita los cast."
  - prompt: "En static <T> T primero(List<T> lista), ¿para qué está el primer <T>?"
    options: ["Para indicar que el método puede devolver null", "Para convertir los elementos de la lista a texto", "Para declarar el parámetro de tipo del método", "Para exigir que la lista tenga al menos un elemento"]
    answer: 2
    explanation: "Le dice a Java que T no es una clase existente, sino un tipo que se define en cada llamada."
  - prompt: "¿Por qué List<Integer> compila y List<int> no?"
    options: ["Porque los genéricos solo trabajan con objetos", "Porque int no permite números negativos en listas", "Porque Integer es más rápido que int al hacer sumas", "Porque int solo se puede usar dentro de un método"]
    answer: 0
    explanation: "int es un tipo primitivo. Integer es su versión como objeto y Java convierte entre ambos."
  - prompt: "Tienes RespuestaCliente y RespuestaPedido, iguales salvo por el tipo del dato que llevan. ¿Qué harías?"
    options: ["Unirlas en una sola clase con un atributo de tipo Object", "Hacer que una de las dos herede de la otra", "Dejarlas así, porque copiar es más claro", "Reemplazarlas por una Respuesta<T>"]
    answer: 3
    explanation: "Es el caso ideal. Con Object perderías la verificación de tipos y volverían los cast."
```

```codigo
id: codigo-historial
title: "Un historial con deshacer"
points: 20
language: java
prompt: |
  El botón de deshacer de esta plataforma guarda versiones anteriores de un valor. Crea la clase genérica `Historial<T>`:

  - `Historial(T inicial)`: empieza con ese valor.
  - `guardar(T nuevo)`: pasa a ser el valor actual y recuerda el anterior. Si el nuevo es **igual** al actual, no hace nada.
  - `actual()`: el valor actual.
  - `deshacer()`: vuelve al anterior y devuelve `true`. Si no hay anterior, devuelve `false`.
  - `versiones()`: cuántas versiones hay, incluida la actual.
starter: |
  import java.util.*;

  // Tu clase aquí

  public class Main {
      public static void main(String[] args) {
          Historial<String> texto = new Historial<>("Hola");
          texto.guardar("Hola mundo");
          texto.guardar("Hola mundo");
          texto.guardar("Adiós");
          System.out.println(texto.actual() + " (" + texto.versiones() + " versiones)");
          texto.deshacer();
          System.out.println(texto.actual());

          Historial<Integer> volumen = new Historial<>(50);
          volumen.guardar(80);
          System.out.println(volumen.deshacer() + " " + volumen.actual());
          System.out.println(volumen.deshacer() + " " + volumen.actual());
      }
  }
expectedOutput: |
  Adiós (3 versiones)
  Hola mundo
  true 50
  false 50
hints:
  - "Por dentro basta una List<T>: el valor actual es el último."
  - "Compara con equals, no con ==."
rubric: |
  La salida debe coincidir. Verifica: clase con parámetro T usado en la lista, los parámetros y el retorno, sin Object ni casts;
  lista privada; comparación con equals; deshacer no deja el historial vacío. Acepta List o Deque.
```
