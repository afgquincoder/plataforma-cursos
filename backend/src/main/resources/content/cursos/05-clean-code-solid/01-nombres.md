---
slug: nombres-que-explican
title: "Nombres que explican"
summary: "El código se lee muchas más veces de las que se escribe: cómo nombrar para que no haga falta un traductor."
minutes: 30
---
# El código es para personas

A la máquina le da igual cómo llames a tus variables. A quien lee tu código dentro de seis meses, que probablemente serás tú, no.

```java
int d = 15;
if (x.g() > d) { x.s(2); }
```

```java
int diasDeGracia = 15;
if (factura.diasDeMora() > diasDeGracia) {
    factura.suspenderServicio();
}
```

Hacen lo mismo. El primero hay que **descifrarlo** y el segundo se **lee**. Código limpio no significa código elegante: significa código que otra persona entiende y puede cambiar sin miedo.

## Reglas para nombrar

**1. Que revele la intención.** Si un nombre necesita un comentario al lado, el nombre está mal.

```java
int t;                     // ❌ tiempo de espera en segundos
int segundosDeEspera;      // ✅
```

Fíjate en que incluye la **unidad**. En 1999 la NASA perdió la sonda *Mars Climate Orbiter*, de más de 100 millones de dólares, porque un equipo usaba unidades métricas y otro inglesas.

**2. Que no mienta.** Una variable `listaClientes` que en realidad es un `Map`, o un método `validar` que además guarda en la base de datos, son trampas.

**3. Que se pueda pronunciar y buscar.** `fchUltMod` no se puede decir en una reunión. `fechaUltimaModificacion`, sí.

**4. Una palabra por concepto.** Si en una clase dices `obtener`, en otra `traer` y en otra `buscar` para lo mismo, quien lea va a creer que son cosas distintas.

**5. El largo depende del alcance.** Una `i` en un ciclo de tres líneas está perfecta. Un atributo usado en toda la clase merece un nombre completo.

| Qué es | Cómo se nombra | Ejemplo |
|---|---|---|
| Clase | Sustantivo | `Factura`, `CalculadoraDeEnvio` |
| Método que hace algo | Verbo | `enviarRecordatorio` |
| Método que responde sí o no | Pregunta | `estaVencida`, `tieneSaldo` |
| Colección | Plural | `pedidosPendientes` |
| Constante | Mayúsculas | `MAXIMO_INTENTOS` |

> 🌎 **¿Español o inglés?** Muchas empresas programan en inglés, incluso en Colombia, porque el lenguaje y las librerías ya están así. Aquí usamos español para que te concentres en las ideas. La regla importante es **no mezclar**: `getClienteByCedula` es lo peor de los dos mundos.

## Números mágicos

```java
if (edad >= 18 && intentos < 3) { ... }
```

¿Ese `3` es el mismo de la otra clase? Una constante responde y además deja **un solo lugar** para cambiarlo:

```java
private static final int MAYORIA_DE_EDAD = 18;
private static final int MAXIMO_INTENTOS = 3;
```

No exageres: `total / 2` para la mitad no necesita una constante `DOS`.

## Condiciones con nombre

```java
// ❌ Hay que pensar
if (c.compras() > 10 && c.antiguedad() >= 2 && !c.moroso()) { ... }

// ✅ Se lee
boolean esClienteFrecuente = c.compras() > 10 && c.antiguedad() >= 2;
if (esClienteFrecuente && !c.moroso()) { ... }
```

Y evita las dobles negaciones: `if (!noEstaActivo)` obliga a leer dos veces.

## ¿Y los comentarios?

Un buen comentario explica **por qué**, no **qué**:

```java
// ❌ Suma uno al contador
contador++;

// ✅ El banco responde con error si se consulta más de una vez por segundo
Thread.sleep(1100);
```

Antes de escribir uno, pregúntate si un mejor nombre lo haría innecesario. Y borra el código comentado: para recordar está Git.

```quiz
id: quiz-nombres
title: "Nombrar bien"
questions:
  - prompt: "¿Cuál es el mejor nombre para un método que responde si un cupón ya no sirve?"
    options: ["verificarFechaDelCupon", "estaVencido", "cuponFlag", "procesarVencimiento"]
    answer: 1
    explanation: "Se lee como una pregunta de sí o no: if (cupon.estaVencido()). Los otros no dicen qué responden."
  - prompt: "Un método calcularTotal() también envía un correo. ¿Cuál es el problema?"
    options: ["El nombre debería estar en plural porque hace dos cosas distintas", "Los métodos que calculan algo deben ser siempre static", "Le falta un comentario que advierta sobre el correo", "El nombre oculta un efecto que nadie espera"]
    answer: 3
    explanation: "Quien lo llame dos veces mandará dos correos sin saberlo. Lo correcto es separarlo, no comentarlo."
  - prompt: "¿Cuál comentario vale la pena conservar?"
    options: ["// El banco exige redondear cada línea y no el total", "// Este método recorre la lista de productos y suma el precio de cada uno", "// Constructor de la clase Factura", "// int descuento = total * 10 / 100;"]
    answer: 0
    explanation: "Explica una razón que no se puede deducir del código. Los otros repiten lo evidente o guardan código muerto."
  - prompt: "¿Cuándo está bien usar una variable llamada i?"
    options: ["Cuando guarda un importe que se usa en toda la clase", "Nunca: todos los nombres deben tener al menos una palabra completa", "En un ciclo corto, como índice", "En los atributos privados"]
    answer: 2
    explanation: "Es una convención que todos conocen y su alcance es de pocas líneas."
```

```codigo
id: codigo-nombres
title: "Traduce este código"
points: 20
language: java
prompt: |
  Este programa funciona, pero nadie sabe qué hace. Ejecútalo, **descubre la regla del negocio** y mejora los nombres, las constantes y
  las condiciones. La salida debe quedar idéntica.

  Pista del negocio: es una biblioteca que cobra por los libros entregados tarde.
starter: |
  public class Main {
      static int c(int d, boolean e) {
          int r = 0;
          if (d > 3) {
              r = (d - 3) * 500;
              if (e == true) {
                  r = r / 2;
              }
              if (r > 20000) {
                  r = 20000;
              }
          }
          return r;
      }

      public static void main(String[] args) {
          System.out.println("Ana: $" + c(2, false));
          System.out.println("Luis: $" + c(10, false));
          System.out.println("Marta: $" + c(10, true));
          System.out.println("Pedro: $" + c(90, false));
      }
  }
expectedOutput: |
  Ana: $0
  Luis: $3500
  Marta: $1750
  Pedro: $20000
hints:
  - "Pregúntate qué representa cada número: 3, 500, 2 y 20000."
  - "e == true es lo mismo que e. ¿Qué nombre haría que se lea como una frase?"
rubric: |
  La salida debe ser idéntica. Evalúa: método con verbo claro (calcularMulta); parámetros con significado y unidad (diasDeRetraso,
  esEstudiante o similar); constantes para días de gracia, valor por día y multa máxima; elimina == true. Acepta retorno anticipado o
  Math.min. Penaliza comentarios que sustituyen buenos nombres, mezclar idiomas o constantes sin significado como TRES.
```
