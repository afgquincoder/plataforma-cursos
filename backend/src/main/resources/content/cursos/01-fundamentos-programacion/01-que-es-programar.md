---
slug: que-es-programar
title: "¿Qué es programar? Tu primer programa en Java"
summary: "Qué es un programa, cómo Java convierte tu código en algo que la máquina ejecuta y tu primer Hola Mundo."
minutes: 20
---
# ¿Qué es programar?

Un computador es muy rápido pero no entiende intenciones: solo sigue **instrucciones exactas**. Programar es escribir esas instrucciones en un lenguaje que una persona pueda leer y que una herramienta pueda traducir para la máquina.

Piensa en una receta de cocina:

- Tiene **pasos en orden** (secuencia).
- Tiene **decisiones**: "si la masa está muy seca, agrega agua" (condicionales).
- Tiene **repeticiones**: "revuelve hasta que espese" (ciclos).
- Usa **ingredientes** con nombre y cantidad (variables).

Todo programa, desde una calculadora hasta la app de tu banco, está hecho de esas mismas cuatro piezas. En este curso aprenderás cada una.

## ¿Por qué Java?

- Es uno de los lenguajes más usados en empresas grandes: bancos, aseguradoras, telecomunicaciones y gobierno. En Colombia, buena parte de las ofertas backend piden **Java + Spring Boot**.
- Es **tipado estáticamente**: el compilador revisa tu código antes de ejecutarlo y te avisa de muchos errores temprano.
- Su lema histórico es *"write once, run anywhere"*: el mismo programa corre en Windows, macOS o Linux gracias a la **JVM**.

## De tu código a la máquina

```mermaid
flowchart LR
    A["Main.java<br/>(código fuente)"] -->|javac| B["Main.class<br/>(bytecode)"]
    B -->|java| C[JVM]
    C --> D[Instrucciones del<br/>procesador]
```

1. Escribes código fuente en un archivo `.java`.
2. El **compilador** `javac` lo revisa y lo traduce a *bytecode* (`.class`). Si hay errores de sintaxis, aquí se detienen las cosas.
3. La **JVM** ejecuta el bytecode, traduciéndolo a instrucciones de tu procesador.

> Desde Java 11 puedes ejecutar un archivo directamente con `java Main.java`: compila en memoria y ejecuta en un solo paso. Es ideal para practicar.

## Tu primer programa

```java
public class Main {
    public static void main(String[] args) {
        System.out.println("¡Hola, mundo!");
    }
}
```

Vamos pieza por pieza:

| Parte | Qué significa |
|---|---|
| `public class Main` | Todo código Java vive dentro de una **clase**. El nombre de la clase pública debe coincidir con el nombre del archivo: `Main.java`. |
| `public static void main(String[] args)` | El **punto de entrada**: la JVM busca exactamente este método para empezar. `args` son los argumentos que recibe el programa. |
| `System.out.println(...)` | Imprime un texto en la consola y salta de línea. |
| `"¡Hola, mundo!"` | Un **String** (cadena de texto). Siempre va entre comillas dobles. |
| `;` | Cada instrucción termina en punto y coma. |
| `{ }` | Las llaves agrupan bloques de código. |

### Convenciones que usan los profesionales

- Clases en **PascalCase**: `Main`, `CuentaBancaria`.
- Métodos y variables en **camelCase**: `calcularTotal`, `nombreCompleto`.
- Indentación de 4 espacios. Tu IDE lo hace por ti (en IntelliJ: `Ctrl + Alt + L` formatea el archivo).

> No son caprichos: el código se lee muchas más veces de las que se escribe. Seguir convenciones hace que cualquier persona del equipo lo entienda rápido.

## Los errores son normales

Si olvidas un `;` verás algo como:

```text
Main.java:3: error: ';' expected
        System.out.println("¡Hola, mundo!")
                                           ^
1 error
```

Lee el mensaje con calma: te dice el **archivo**, la **línea** (3) y **qué esperaba**. Aprender a leer errores es una de las habilidades más valiosas que vas a desarrollar.

```quiz
id: quiz-que-es-programar
title: "Conceptos básicos"
questions:
  - prompt: "¿Qué hace el compilador javac?"
    options: ["Ejecuta el programa", "Traduce el código fuente .java a bytecode .class", "Descarga librerías de internet", "Formatea el código"]
    answer: 1
    explanation: "javac compila: revisa la sintaxis y genera bytecode. Quien ejecuta es la JVM."
  - prompt: "Si tu clase pública se llama Calculadora, ¿cómo debe llamarse el archivo?"
    options: ["Main.java", "calculadora.java", "Calculadora.java", "Da igual"]
    answer: 2
    explanation: "El nombre del archivo debe coincidir exactamente con el de la clase pública, incluidas mayúsculas."
  - prompt: "¿Qué convención de nombres se usa para variables y métodos en Java?"
    options: ["PascalCase", "snake_case", "camelCase", "MAYÚSCULAS"]
    answer: 2
    explanation: "camelCase: primera palabra en minúscula y las siguientes con mayúscula inicial, por ejemplo totalAPagar."
  - prompt: "¿Por dónde empieza a ejecutarse un programa Java?"
    options: ["Por la primera línea del archivo", "Por el método main", "Por la clase más larga", "Por el constructor"]
    answer: 1
    explanation: "La JVM busca el método public static void main(String[] args) como punto de entrada."
```

```codigo
id: codigo-presentacion
title: "Preséntate"
points: 15
language: java
prompt: |
  Modifica el programa para que imprima **tres líneas**:

  1. Tu nombre.
  2. La ciudad donde vives.
  3. Por qué quieres aprender a programar (una frase).

  Usa un `System.out.println` por línea.
starter: |
  public class Main {
      public static void main(String[] args) {
          System.out.println("¡Hola, mundo!");
      }
  }
expectedOutput: |
  Me llamo Ana
  Vivo en Medellín
  Quiero aprender a programar para trabajar en tecnología
hints:
  - "Cada línea es una instrucción System.out.println(\"...\");"
  - "No olvides el punto y coma al final de cada instrucción."
rubric: |
  Debe ser un programa Java válido (clase Main con método main). Debe imprimir tres líneas con println, con nombre,
  ciudad y una motivación (el contenido exacto es libre). Penaliza errores de sintaxis que impedirían compilar
  (falta de ; o llaves, comillas mal cerradas). Valora indentación correcta. Es el primer ejercicio: sé muy motivador.
```

```salida
id: salida-hola-mundo
title: "Ejecuta tu primer programa en tu computador"
points: 15
prompt: |
  Ahora hazlo de verdad en tu máquina. Crea una carpeta `practicas`, y dentro un archivo `Main.java` con tu programa
  del ejercicio anterior. Ejecútalo desde la terminal y pega la salida.

  ```bash
  cd practicas
  java Main.java
  ```

  **Reto extra:** borra a propósito un punto y coma, vuelve a ejecutar y pega también el error que aparece.
steps:
  - "Crea la carpeta practicas y el archivo Main.java (con IntelliJ o cualquier editor)"
  - "Abre una terminal en esa carpeta y ejecuta: java Main.java"
  - "Pega la salida (y si hiciste el reto, el mensaje de error)"
rubric: |
  La salida debe mostrar tres líneas impresas coherentes con el ejercicio (nombre, ciudad, motivación). Si incluye el
  reto extra, debe verse un error de compilación tipo "';' expected" y suma puntos explicarle cómo leerlo (archivo,
  línea, causa). Si solo pegó un error sin la ejecución correcta, el puntaje debe ser menor a 70 y debes ayudarle a
  resolverlo. Si el código pegado tiene la clase con otro nombre que el archivo, explícalo.
```
