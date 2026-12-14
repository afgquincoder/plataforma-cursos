---
slug: arreglos-y-strings
title: "Arreglos y cadenas de texto"
summary: "Guardar varios valores en un arreglo, recorrerlos, y trabajar con String y StringBuilder."
minutes: 30
---
# Arreglos

Un **arreglo** (*array*) guarda **varios valores del mismo tipo** bajo un solo nombre. Cada valor se ubica por su **índice**, que empieza en **0**.

```java
int[] notas = {45, 38, 50, 29};
System.out.println(notas[0]);       // 45 (primer elemento)
System.out.println(notas.length);   // 4
notas[3] = 32;                      // modificar

String[] dias = new String[7];      // arreglo de 7 posiciones vacías (null)
```

```mermaid
flowchart LR
    subgraph notas
    A["[0]<br/>45"] --- B["[1]<br/>38"] --- C["[2]<br/>50"] --- D["[3]<br/>29"]
    end
```

> ⚠️ Si accedes a `notas[4]` en un arreglo de 4 elementos obtienes `ArrayIndexOutOfBoundsException`. El último índice siempre es `length - 1`.

## Recorrer un arreglo

```java
double suma = 0;
for (int nota : notas) {
    suma += nota;
}
double promedio = suma / notas.length;

// Con índice, cuando lo necesitas:
for (int i = 0; i < notas.length; i++) {
    System.out.println("Nota " + (i + 1) + ": " + notas[i]);
}
```

### Patrón: buscar el máximo

```java
int mayor = notas[0];
for (int nota : notas) {
    if (nota > mayor) mayor = nota;
}
```

### Utilidades de `java.util.Arrays`

```java
import java.util.Arrays;

Arrays.sort(notas);                          // ordena
System.out.println(Arrays.toString(notas));  // [29, 38, 45, 50]
```

Los arreglos tienen **tamaño fijo**. En la vida real usarás más `List` (que crece sola); la verás en el curso de colecciones.

# Strings

`String` es inmutable: sus métodos **devuelven un nuevo String** en lugar de modificar el original.

```java
String correo = "  Ana.Perez@Correo.com ";
String limpio = correo.trim().toLowerCase();   // "ana.perez@correo.com"
limpio.length();            // 20
limpio.contains("@");       // true
limpio.startsWith("ana");   // true
limpio.indexOf("@");        // 9
limpio.substring(0, 9);     // "ana.perez"
limpio.replace(".", "_");   // "ana_perez@correo_com"
limpio.split("@");          // ["ana.perez", "correo.com"]
limpio.isBlank();           // false
"Ana".equalsIgnoreCase("ANA"); // true
```

## StringBuilder: construir textos en ciclos

Concatenar con `+` dentro de un ciclo crea muchos objetos temporales. Para construir textos grandes usa `StringBuilder`:

```java
StringBuilder sb = new StringBuilder();
for (int i = 1; i <= 5; i++) {
    sb.append(i).append(", ");
}
String resultado = sb.toString(); // "1, 2, 3, 4, 5, "
```

## Text blocks (Java 15+)

Para textos de varias líneas (JSON, SQL, HTML):

```java
String json = """
        {
          "nombre": "Ana",
          "ciudad": "Bogotá"
        }
        """;
```

```quiz
id: quiz-arreglos
title: "Arreglos y Strings"
questions:
  - prompt: "En int[] datos = {4, 8, 15, 16, 23, 42}; ¿cuál es datos[2]?"
    options: ["8", "15", "16", "4"]
    answer: 1
    explanation: "Los índices empiezan en 0: datos[0]=4, datos[1]=8, datos[2]=15."
  - prompt: "¿Cuál es el último índice válido de un arreglo de longitud 10?"
    options: ["10", "9", "11", "Depende"]
    answer: 1
    explanation: "Siempre length - 1."
  - prompt: "¿Qué imprime: String s = \"hola\"; s.toUpperCase(); System.out.println(s);"
    options: ["HOLA", "hola", "Hola", "Error"]
    answer: 1
    explanation: "Los String son inmutables: toUpperCase devuelve uno nuevo que aquí se ignoró. Habría que hacer s = s.toUpperCase();"
  - prompt: "¿Cuándo conviene StringBuilder?"
    options: ["Siempre", "Para construir textos concatenando muchas veces, por ejemplo en ciclos", "Nunca, está obsoleto", "Solo para números"]
    answer: 1
    explanation: "Evita crear muchos String intermedios; para un par de concatenaciones simples el + está bien."
```

```codigo
id: codigo-notas
title: "Análisis de notas"
points: 20
language: java
prompt: |
  Tienes las notas de un curso (escala de 0 a 50, como en muchas universidades colombianas):

  ```java
  String[] estudiantes = {"Ana", "Luis", "Marta", "Pedro", "Sofía"};
  int[] notas = {45, 28, 39, 30, 50};
  ```

  Escribe métodos para: calcular el **promedio**, encontrar la **nota más alta** y **quién la obtuvo**, y contar
  cuántos **aprobaron** (nota ≥ 30). Imprime un reporte. Usa `StringBuilder` para armar la lista de aprobados
  separada por comas.
starter: |
  public class Main {
      public static void main(String[] args) {
          String[] estudiantes = {"Ana", "Luis", "Marta", "Pedro", "Sofía"};
          int[] notas = {45, 28, 39, 30, 50};

      }
  }
expectedOutput: |
  Promedio: 38.4
  Nota más alta: 50 (Sofía)
  Aprobaron 4 de 5: Ana, Marta, Pedro, Sofía
rubric: |
  Resultados correctos: promedio 38.4 (cuidado con la división entera), máximo 50 de Sofía, 4 aprobados (30 incluido).
  Debe usar métodos con responsabilidad única, recorrer los arreglos con ciclos, una constante para la nota mínima,
  y StringBuilder para la lista (sin coma sobrante al final idealmente). Penaliza división entera que da 38.0.
```
