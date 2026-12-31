---
slug: refactorizar
title: "Refactorizar sin romper"
summary: "Reconocer malos olores, decidir cuándo la repetición es mala y mejorar código en pasos seguros."
minutes: 35
---
# Mejorar algo que ya funciona

**Refactorizar** es cambiar la estructura del código **sin cambiar lo que hace**. No es arreglar errores ni agregar funciones: esas son otras tareas y van en otros commits.

¿Para qué tocar lo que funciona? Porque el código se degrada solo. Cada arreglo de afán lo enreda un poco más, y un día un cambio de una hora toma una semana. A eso se le llama **deuda técnica**: como un préstamo, a veces conviene tomarla, pero si nunca abonas, los intereses te comen.

## El ciclo seguro

```mermaid
flowchart LR
    A[Pruebas en verde] --> B[Un cambio pequeño]
    B --> C{¿Sigue en verde?}
    C -- Sí --> D[Commit]
    D --> B
    C -- No --> E[Deshacer]
    E --> B
```

La clave es **pequeño**. Si cambias diez cosas y algo falla, no sabes cuál fue. Si cambias una, sí.

Y necesitas una forma de comprobar que nada cambió. Lo ideal son pruebas automáticas, que verás en este curso. Si no hay, guarda la salida del programa antes de empezar y compárala después, como has hecho en los ejercicios.

> 💡 IntelliJ refactoriza por ti: **Shift+F6** cambia un nombre en todo el proyecto y **Ctrl+Alt+M** extrae un método (en Mac, **Cmd+Option+M**). Son más seguros que hacerlo a mano.

## Los olores más comunes

| Olor | Remedio |
|---|---|
| Método largo | Extraer métodos |
| Código duplicado | Extraer y reutilizar |
| Muchos parámetros | Crear un `record` |
| Obsesión por primitivos: todo es `String` e `int` | Tipos propios: `Dinero`, `Correo` |
| Un método que usa más los datos de otra clase | Moverlo a esa clase |
| Clase que cambia por muchas razones distintas | Dividirla |
| Código muerto | Borrarlo: Git lo recuerda |

## DRY, con cuidado

**DRY** (*Don't Repeat Yourself*) dice que cada **conocimiento** debe vivir en un solo lugar. Si el IVA está escrito en seis archivos, el día que cambie vas a olvidar uno.

Pero ojo: se trata de conocimiento repetido, no de **líneas parecidas**.

```java
static boolean esEdadValida(int edad) { return edad >= 0 && edad <= 120; }
static boolean esPorcentajeValido(int p) { return p >= 0 && p <= 100; }
```

Se parecen, pero son reglas distintas que cambian por razones distintas. Unirlas crea una dependencia falsa. Una guía práctica es la **regla de tres**: la primera vez, escríbelo. La segunda, tolera la repetición. A la tercera, extrae.

Una mala abstracción cuesta más que un poco de duplicación.

## La regla del *boy scout*

> Deja el código un poco mejor de como lo encontraste.

No hace falta pedir dos semanas para "refactorizar todo". Si vas a cambiar un método y tiene un mal nombre, mejóralo de paso. Eso sí:

- En un **commit aparte**: primero `refactor:`, luego `feat:` o `fix:`. Quien revise tu PR te lo agradecerá.
- Solo en la zona que ya ibas a tocar.
- **No** refactorices sin pruebas algo que no entiendes, ni la víspera de un lanzamiento.

```quiz
id: quiz-refactor
title: "Refactorizar"
questions:
  - prompt: "¿Cuál de estos cambios es una refactorización?"
    options: ["Corregir un cálculo que daba mal los domingos", "Agregar un descuento para estudiantes", "Dividir un método largo sin cambiar sus resultados", "Actualizar una librería a su siguiente versión"]
    answer: 2
    explanation: "Cambia la estructura y conserva el comportamiento. Los demás cambian lo que hace el programa."
  - prompt: "Dos métodos tienen líneas casi iguales, pero uno valida edades y otro porcentajes. ¿Qué haces?"
    options: ["Los dejo separados: son reglas distintas", "Los uno en un método con un parámetro boolean", "Creo una clase padre con la validación común para ambos", "Borro uno y uso el otro en los dos casos"]
    answer: 0
    explanation: "Coinciden hoy por casualidad. Si cambia el límite de edad, no debe afectar los porcentajes."
  - prompt: "En medio de una refactorización encuentras un error viejo. ¿Qué es lo más ordenado?"
    options: ["Arreglarlo en el mismo commit y contarlo en el mensaje", "Terminar o guardar la refactorización y corregirlo aparte", "Ignorarlo, porque no lo causaste tú", "Empezar todo de nuevo desde el principio"]
    answer: 1
    explanation: "Separados se revisan mejor, y si el arreglo falla se puede revertir solo."
  - prompt: "¿Cuál es el mayor riesgo de refactorizar sin pruebas ni forma de comparar?"
    options: ["Que Git no pueda guardar los cambios en su historia", "Que el programa quede con más líneas que antes", "Que el compilador rechace los nombres nuevos", "Romper algo y no enterarte"]
    answer: 3
    explanation: "El compilador no sabe si el total sigue siendo correcto. Esa red de seguridad la pones tú."
```

```codigo
id: codigo-duplicado
title: "El reporte copiado y pegado"
points: 25
language: java
prompt: |
  Este programa de nómina creció a punta de copiar y pegar. Refactorízalo:

  - Elimina la duplicación de **conocimiento**: el cálculo de salud y pensión, y el formato de la línea.
  - Reemplaza los datos sueltos por un tipo.
  - Agrega un cuarto empleado, `Iván`, con básico 1000000 y 0 horas extra. Con tu diseño debería ser **una sola línea**.

  Las tres primeras líneas de la salida no cambian.
starter: |
  public class Main {
      public static void main(String[] args) {
          int basicoAna = 2000000;
          int extrasAna = 10;
          int brutoAna = basicoAna + extrasAna * 15000;
          int saludAna = brutoAna * 4 / 100;
          int pensionAna = brutoAna * 4 / 100;
          System.out.println("Ana: bruto $" + brutoAna + ", neto $" + (brutoAna - saludAna - pensionAna));

          int basicoLuis = 3000000;
          int extrasLuis = 0;
          int brutoLuis = basicoLuis + extrasLuis * 15000;
          int saludLuis = brutoLuis * 4 / 100;
          int pensionLuis = brutoLuis * 4 / 100;
          System.out.println("Luis: bruto $" + brutoLuis + ", neto $" + (brutoLuis - saludLuis - pensionLuis));

          int basicoSara = 1500000;
          int extrasSara = 20;
          int brutoSara = basicoSara + extrasSara * 15000;
          int saludSara = brutoSara * 4 / 100;
          int pensionSara = brutoSara * 4 / 100;
          System.out.println("Sara: bruto $" + brutoSara + ", neto $" + (brutoSara - saludSara - pensionSara));
      }
  }
expectedOutput: |
  Ana: bruto $2150000, neto $1978000
  Luis: bruto $3000000, neto $2760000
  Sara: bruto $1800000, neto $1656000
  Iván: bruto $1000000, neto $920000
hints:
  - "Un record Empleado con nombre, básico y horas extra puede calcular su bruto y su neto."
  - "Salud y pensión valen 4 % las dos, pero son conceptos distintos. ¿Una constante o dos?"
rubric: |
  La salida debe coincidir. Verifica: record o clase Empleado con métodos bruto() y neto(); una sola fórmula y un solo formato de
  línea; constantes para la hora extra y los porcentajes; una lista recorrida con un ciclo. Valora dos constantes separadas para salud
  y pensión: hoy coinciden, pero cambian por normas distintas. Penaliza que agregar un empleado exija más de una línea.
```

```caso
id: caso-deuda
title: "¿Refactorizar o entregar?"
points: 20
minWords: 80
prompt: |
  Trabajas en una app de domicilios. El módulo de pagos es un método de 600 líneas sin pruebas. Este viernes hay que lanzar un nuevo
  medio de pago, y tu compañero propone: *"Aprovechemos y reescribamos todo el módulo, así queda bien de una vez"*. Tu jefe dice:
  *"Métele un `if` más y ya"*.

  ¿Qué propones **tú**? Explica qué harías antes del viernes y qué después, cómo reducirías el riesgo, y cómo se lo explicarías a tu
  jefe **sin tecnicismos**.
rubric: |
  Evalúa el criterio: (1) reconoce el riesgo de reescribir pagos sin pruebas y con fecha encima; (2) propone un camino intermedio, por
  ejemplo escribir pruebas para lo que se toca, extraer solo la parte del medio de pago y agregar el nuevo como pieza aparte; (3) deja un
  plan concreto y por partes para después; (4) lo explica en términos de negocio: tiempo, errores en cobros, clientes afectados. 70+
  si cumple (1), (2) y (4). Acepta entregar con el if si justifica y agenda la mejora.
```
