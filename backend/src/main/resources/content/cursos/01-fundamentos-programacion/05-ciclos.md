---
slug: ciclos
title: "Ciclos: repetir sin repetirte"
summary: "while, for, do-while, for-each, break y continue, y cómo evitar ciclos infinitos."
minutes: 25
---
# Ciclos

Si tuvieras que imprimir los números del 1 al 1.000, no escribirías mil líneas. Los **ciclos** repiten un bloque mientras se cumpla una condición.

## while: mientras se cumpla

```java
int intentos = 0;
while (intentos < 3) {
    System.out.println("Intento " + (intentos + 1));
    intentos++;
}
```

Úsalo cuando **no sabes de antemano** cuántas veces vas a repetir (por ejemplo, "mientras el usuario no escriba salir").

## for: cuando sabes cuántas veces

```java
for (int i = 1; i <= 5; i++) {
    System.out.println("Vuelta " + i);
}
```

Las tres partes: **inicio** (`int i = 1`), **condición** (`i <= 5`) y **actualización** (`i++`).

```mermaid
flowchart TD
    A[i = 1] --> B{i <= 5?}
    B -- Sí --> C[Ejecutar el cuerpo]
    C --> D[i++]
    D --> B
    B -- No --> E([Sigue el programa])
```

## do-while: al menos una vez

```java
int opcion;
do {
    opcion = leerOpcionDelMenu();
} while (opcion != 0);
```

Garantiza que el cuerpo se ejecute **mínimo una vez**. Típico en menús.

## for-each: recorrer colecciones

```java
String[] ciudades = {"Bogotá", "Medellín", "Cali"};
for (String ciudad : ciudades) {
    System.out.println(ciudad);
}
```

Es el más legible cuando solo necesitas cada elemento (sin el índice).

## break y continue

```java
for (int i = 1; i <= 10; i++) {
    if (i % 2 == 0) continue; // salta los pares
    if (i > 7) break;          // termina el ciclo
    System.out.println(i);     // 1 3 5 7
}
```

## Acumuladores y contadores

Patrón que usarás muchísimo:

```java
int suma = 0;                 // acumulador
int cantidadPares = 0;        // contador
for (int n = 1; n <= 10; n++) {
    suma += n;
    if (n % 2 == 0) cantidadPares++;
}
```

## ⚠️ Ciclos infinitos

```java
int i = 0;
while (i < 10) {
    System.out.println(i);
    // olvidé i++ → nunca termina
}
```

Si tu programa "se congela", revisa que la condición del ciclo **pueda volverse falsa**. En IntelliJ detienes la ejecución con el botón rojo ⏹.

```quiz
id: quiz-ciclos
title: "Ciclos"
questions:
  - prompt: "¿Cuántas veces se ejecuta: for (int i = 0; i < 5; i++)?"
    options: ["4", "5", "6", "Infinitas"]
    answer: 1
    explanation: "i toma los valores 0, 1, 2, 3 y 4: cinco vueltas."
  - prompt: "¿Qué ciclo garantiza al menos una ejecución?"
    options: ["for", "while", "do-while", "for-each"]
    answer: 2
    explanation: "do-while evalúa la condición al final, después de ejecutar el cuerpo."
  - prompt: "¿Qué hace continue dentro de un ciclo?"
    options: ["Termina el ciclo", "Salta al siguiente ciclo (vuelta) sin ejecutar lo que falta", "Reinicia el programa", "Nada"]
    answer: 1
    explanation: "continue salta el resto del cuerpo y pasa a la siguiente iteración; break sale del ciclo."
```

```codigo
id: codigo-tabla
title: "Tabla de multiplicar y estadísticas"
points: 15
language: java
prompt: |
  1. Imprime la tabla de multiplicar del **7** (del 1 al 10) con el formato `7 x 3 = 21`.
  2. Después, recorre los números del **1 al 100** y calcula: cuántos son múltiplos de 3, y la suma de los múltiplos de 5.
  Imprime ambos resultados.
starter: |
  public class Main {
      public static void main(String[] args) {

      }
  }
expectedOutput: |
  7 x 1 = 7
  ...
  7 x 10 = 70
  Múltiplos de 3: 33
  Suma de múltiplos de 5: 1050
rubric: |
  Debe usar un for para la tabla con el formato pedido y un ciclo para el rango 1..100 con un contador y un acumulador.
  Resultados correctos: 33 múltiplos de 3 y suma 1050 de múltiplos de 5. Variables con nombres claros. Penaliza
  resultados escritos a mano o ciclos con límites incorrectos (off-by-one).
```

```codigo
id: codigo-js-fizzbuzz
title: "Bonus: FizzBuzz en JavaScript (se ejecuta en el navegador)"
points: 10
language: javascript
prompt: |
  Los ciclos son iguales en casi todos los lenguajes. Este ejercicio es en **JavaScript** para que puedas
  **ejecutarlo aquí mismo** con el botón ▶.

  Imprime los números del 1 al 30, pero: múltiplos de 3 → `Fizz`, múltiplos de 5 → `Buzz`,
  múltiplos de ambos → `FizzBuzz`. Es una pregunta clásica de entrevista.
starter: |
  for (let i = 1; i <= 30; i++) {
    // tu código aquí
    console.log(i);
  }
rubric: |
  Debe imprimir correctamente FizzBuzz del 1 al 30. El caso FizzBuzz (múltiplo de 15) debe evaluarse antes que los
  otros o construirse concatenando. Valora claridad. Es un bonus en JavaScript: no penalices diferencias de estilo
  entre let/const.
```
