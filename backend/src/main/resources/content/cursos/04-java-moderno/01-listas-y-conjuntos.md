---
slug: listas-y-conjuntos
title: "Listas y conjuntos"
summary: "Elegir la colección correcta, recorrerla sin sorpresas y entender por qué importa el tipo de la variable."
minutes: 35
---
# Más allá de `ArrayList`

En el curso anterior usaste `ArrayList` para guardar las líneas de un pedido. Java trae muchas más colecciones, y escoger bien te ahorra código y errores. Todo empieza con una pregunta: **¿qué necesito hacer con estos datos?**

| Necesito... | Interfaz | Implementación habitual |
|---|---|---|
| Un orden y poder repetir | `List` | `ArrayList` |
| Que no haya repetidos | `Set` | `HashSet` |
| Buscar algo por una clave | `Map` | `HashMap` |
| Atender en orden de llegada | `Queue` | `ArrayDeque` |

Esta lección cubre las dos primeras. Los mapas tienen la suya.

## La interfaz a la izquierda

```java
List<String> ciudades = new ArrayList<>();
```

El tipo de la variable es la **interfaz** (`List`) y el objeto es la **implementación** (`ArrayList`). Es lo mismo que viste con `MedioPago`: el resto del código depende del contrato. Si mañana cambias la implementación, solo tocas esta línea.

## `List`: con orden y con índice

```java
List<String> turnos = new ArrayList<>(List.of("Ana", "Luis", "Marta"));

turnos.add("Pedro");              // al final
turnos.add(0, "Urgencia");        // en una posición
turnos.contains("Luis");          // true
turnos.indexOf("Marta");          // 3
turnos.set(1, "Ana María");       // reemplaza
turnos.isEmpty();                 // false
```

¿Y `LinkedList`? Aparece en todos los libros, pero en la práctica `ArrayList` casi siempre es más rápida. Úsala por defecto.

### Listas que no cambian

```java
List<String> dias = List.of("lunes", "martes");
dias.add("miércoles");            // UnsupportedOperationException
```

`List.of(...)` crea una lista **inmutable**. Si la necesitas modificable, cópiala: `new ArrayList<>(List.of(...))`. Devolver listas inmutables desde tus clases es una buena costumbre, porque nadie las daña por fuera.

## `Set`: sin repetidos

```java
Set<String> correos = new HashSet<>();
correos.add("ana@correo.com");    // true: lo agregó
correos.add("ana@correo.com");    // false: ya estaba
correos.size();                   // 1
```

Un `Set` responde muy rápido a "¿esto ya está?". Una lista de 100.000 elementos tiene que mirarlos uno por uno. Un `HashSet` va casi directo al sitio usando el `hashCode`. Por eso era tan importante que `equals` y `hashCode` fueran en pareja: **sin ellos, tus objetos se repiten en el conjunto**. Los `record` ya los traen.

| Implementación | Orden al recorrer |
|---|---|
| `HashSet` | Ninguno garantizado |
| `LinkedHashSet` | El de inserción |
| `TreeSet` | Ordenado |

> ⚠️ Con `HashSet`, el orden que ves hoy puede cambiar mañana. Si el orden importa, dilo con el tipo.

Los conjuntos también hacen operaciones de matemáticas:

```java
Set<String> inscritos = new TreeSet<>(Set.of("Ana", "Luis", "Marta"));
Set<String> pagaron = Set.of("Luis");

inscritos.removeAll(pagaron);     // quedan los que deben: [Ana, Marta]
```

## Ordenar

```java
List<Integer> notas = new ArrayList<>(List.of(45, 28, 39));
notas.sort(null);                           // orden natural: [28, 39, 45]
notas.sort(Comparator.reverseOrder());      // al revés: [45, 39, 28]
```

En la lección de lambdas aprenderás a ordenar objetos por el campo que quieras.

## El error clásico: borrar mientras recorres

```java
for (String turno : turnos) {
    if (turno.equals("Luis")) {
        turnos.remove(turno);     // 💥 ConcurrentModificationException
    }
}
```

El `for` va por la lista y le cambias el piso. A veces falla y a veces **no falla y se salta elementos**, que es peor. La forma correcta es:

```java
turnos.removeIf(turno -> turno.equals("Luis"));
```

La flecha `->` es una **lambda**: "para cada turno, responde si se borra". En unas lecciones la vemos con calma.

```quiz
id: quiz-listas
title: "Elegir la colección"
questions:
  - prompt: "Guardas las placas de los carros que ya entraron hoy y preguntas mucho si una placa ya está. ¿Qué usas?"
    options: ["Un ArrayList, porque permite usar contains y conserva el orden", "Un arreglo de String con el tamaño máximo del parqueadero", "Un HashSet", "Una LinkedList"]
    answer: 2
    explanation: "Sin repetidos y con búsqueda rápida: es el caso típico de un Set."
  - prompt: "¿Qué pasa con List.of(1, 2).add(3)?"
    options: ["Lanza UnsupportedOperationException", "Agrega el 3 y la lista crece", "No compila, porque add no existe en List", "Ignora la orden y devuelve false"]
    answer: 0
    explanation: "add existe en la interfaz, así que compila. La implementación inmutable lo rechaza al ejecutar."
  - prompt: "Metes dos objetos con los mismos datos en un HashSet y quedan los dos. ¿Qué revisas?"
    options: ["Que la clase tenga un constructor vacío y sea pública", "Que el conjunto se haya declarado como final", "Que los atributos no sean privados", "Que la clase defina equals y hashCode"]
    answer: 3
    explanation: "Sin ellos, dos objetos con los mismos datos se consideran distintos. Un record lo resuelve."
  - prompt: "Quieres borrar los productos agotados de una lista. ¿Cuál opción es segura?"
    options: ["Un for-each que llame a remove", "removeIf con la condición", "Un for-each dentro de un try/catch", "Asignar null a cada producto agotado"]
    answer: 1
    explanation: "removeIf está hecho para eso. Atrapar la excepción dejaría la lista a medio limpiar."
```

```codigo
id: codigo-asistencia
title: "Control de asistencia"
points: 20
language: java
prompt: |
  Un curso toma lista escaneando carnés, y algunos estudiantes pasan el carné dos veces. Escribe los tres métodos:

  - `presentes(escaneos)`: los nombres **sin repetir**, en el orden en que llegaron.
  - `ausentes(inscritos, escaneos)`: los inscritos que no aparecieron, en **orden alfabético**.
  - `colados(inscritos, escaneos)`: los que escanearon pero no están inscritos, en orden alfabético.

  No modifiques las listas que recibes.
starter: |
  import java.util.*;

  public class Main {
      static Set<String> presentes(List<String> escaneos) {
          return Set.of();   // cámbialo
      }

      static Set<String> ausentes(List<String> inscritos, List<String> escaneos) {
          return Set.of();   // cámbialo
      }

      static Set<String> colados(List<String> inscritos, List<String> escaneos) {
          return Set.of();   // cámbialo
      }

      public static void main(String[] args) {
          List<String> inscritos = List.of("Sofía", "Ana", "Luis", "Marta");
          List<String> escaneos = List.of("Marta", "Ana", "Marta", "Pedro", "Ana");

          System.out.println("Presentes: " + presentes(escaneos));
          System.out.println("Ausentes: " + ausentes(inscritos, escaneos));
          System.out.println("Colados: " + colados(inscritos, escaneos));
      }
  }
expectedOutput: |
  Presentes: [Marta, Ana, Pedro]
  Ausentes: [Luis, Sofía]
  Colados: [Pedro]
hints:
  - "Todas las colecciones se pueden crear a partir de otra: new TreeSet<>(lista)."
  - "Repasa la tabla: ¿cuál Set conserva el orden de inserción y cuál ordena?"
rubric: |
  La salida debe coincidir. Lo esperado: LinkedHashSet para presentes; TreeSet y removeAll para ausentes y colados. Acepta ciclos o
  streams correctos, pero señala la versión con removeAll. Penaliza usar HashSet confiando en el orden, buscar repetidos con ciclos
  anidados o intentar modificar las listas recibidas, que son inmutables.
```
