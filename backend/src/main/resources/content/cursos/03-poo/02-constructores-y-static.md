---
slug: constructores-y-static
title: "Constructores, this y static"
summary: "Crear objetos que nacen completos, distinguir atributos de parámetros y saber cuándo algo es de la clase."
minutes: 35
---
# Objetos que nacen completos

En la lección anterior creaste un producto y luego llenaste sus datos uno por uno. ¿Qué pasa si olvidas el precio? El programa sigue como si nada, con un café que vale `0`.

Un **constructor** evita eso: exige los datos en el momento de crear el objeto.

```java
class Producto {
    String nombre;
    int precio;

    Producto(String nombre, int precio) {   // mismo nombre de la clase, sin tipo de retorno
        this.nombre = nombre;
        this.precio = precio;
    }
}

Producto cafe = new Producto("Café", 18000);
Producto error = new Producto();            // ❌ ya no compila
```

Que no compile es una **buena noticia**: el error lo ves tú al escribir, y no el cliente al pagar.

> Si no escribes ningún constructor, Java pone uno vacío. En cuanto escribes el tuyo, el vacío desaparece.

## `this`: "este objeto"

Dentro de un método, `this` es el objeto sobre el que se llamó. En el constructor de arriba hay dos cosas llamadas `nombre`: el parámetro y el atributo. `this.nombre` es el atributo.

```java
Producto(String nombre) {
    nombre = nombre;        // ⚠️ se asigna el parámetro a sí mismo: el atributo queda en null
}
```

Es un error silencioso y muy común. Si un atributo está en `null` y juras que lo llenaste, revisa si te faltó el `this`.

## Varios constructores

Puedes ofrecer varias formas de crear el objeto. Para no repetir código, uno llama al otro con `this(...)`:

```java
class Producto {
    String nombre;
    int precio;
    int unidades;

    Producto(String nombre, int precio, int unidades) {
        this.nombre = nombre;
        this.precio = precio;
        this.unidades = unidades;
    }

    Producto(String nombre, int precio) {
        this(nombre, precio, 0);     // un producto nuevo empieza sin unidades
    }
}
```

Tener varios métodos o constructores con el mismo nombre y distintos parámetros se llama **sobrecarga**.

## `final`: lo que no debe cambiar

Un atributo `final` se asigna una sola vez, en el constructor. Si después alguien intenta cambiarlo, no compila.

```java
class Cuenta {
    final String numero;     // el número de una cuenta nunca cambia
    int saldo;               // el saldo sí

    Cuenta(String numero) {
        this.numero = numero;
    }
}
```

**Buena práctica:** empieza con `final` y quítalo solo cuando de verdad necesites cambiar el valor. Cuantas menos cosas cambian, menos cosas pueden fallar.

## `static`: de la clase, no del objeto

Un atributo normal existe **una vez por objeto**. Uno `static` existe **una sola vez**, compartido por todos.

```java
class Factura {
    static final double IVA = 0.19;     // constante: igual para todas
    private static int siguiente = 1;   // contador compartido

    final int numero;
    final int subtotal;

    Factura(int subtotal) {
        this.numero = siguiente;
        this.subtotal = subtotal;
        siguiente++;
    }

    static boolean esMontoValido(int monto) {   // no usa datos de ninguna factura
        return monto > 0;
    }
}

Factura.esMontoValido(5000);    // se llama con el nombre de la clase
```

```mermaid
flowchart TD
    C["Clase Factura<br/>IVA = 0.19<br/>siguiente = 3"]
    C --- F1["factura 1<br/>numero = 1<br/>subtotal = 50000"]
    C --- F2["factura 2<br/>numero = 2<br/>subtotal = 82000"]
```

| Úsalo para | Evítalo para |
|---|---|
| Constantes: `static final` | Datos que son de cada objeto |
| Utilidades sin estado: `Math.max(a, b)` | "Que me deje compilar el `main`" |

Dentro de un método `static` **no existe `this`**, porque no hay objeto. Por eso `main` no puede usar atributos normales. Cuando el compilador diga *non-static ... cannot be referenced from a static context*, la solución casi nunca es agregar `static` por todas partes: es **crear un objeto** y llamarlo.

> ⚠️ Un atributo `static` que cambia es un dato global: cualquiera lo modifica y las pruebas se afectan entre sí. Aquí lo usamos para entender la idea. En una aplicación real, los números de factura los genera la base de datos.

```quiz
id: quiz-constructores
title: "Constructores y static"
questions:
  - prompt: "Escribes un constructor Producto(String nombre). ¿Qué pasa con new Producto()?"
    options: ["Crea un producto con nombre null", "Usa el nombre de la clase como valor", "Compila, pero falla al ejecutar", "Deja de compilar"]
    answer: 3
    explanation: "El constructor vacío automático solo existe si no escribes ninguno."
  - prompt: "En el constructor pusiste nombre = nombre; ¿cuál es el resultado?"
    options: ["El atributo queda bien asignado", "El atributo se queda en null", "El compilador lo rechaza", "Se crean dos atributos"]
    answer: 1
    explanation: "Los dos nombres se refieren al parámetro. Para llegar al atributo necesitas this.nombre."
  - prompt: "¿Cuál de estos datos tiene sentido como static final?"
    options: ["El saldo de una cuenta bancaria", "El nombre del cliente que hace un pedido", "El máximo de intentos de ingreso permitido", "La fecha en que se creó cada factura"]
    answer: 2
    explanation: "Es una regla única para todo el sistema y no cambia. Los demás son datos de cada objeto."
  - prompt: "Desde main intentas usar un atributo sin static y no compila. ¿Cuál es la mejor solución?"
    options: ["Crear un objeto y usar el atributo a través de él", "Marcar como static todos los atributos de la clase", "Quitarle el static al método main del programa", "Declarar el atributo como final para fijar su valor"]
    answer: 0
    explanation: "El atributo pertenece a un objeto, así que hace falta un objeto. Volver todo static destruye la idea de tener varios."
```

```codigo
id: codigo-tiquetes
title: "Tiquetes de parqueadero"
points: 20
language: java
prompt: |
  Un parqueadero cobra por minuto y numera sus tiquetes en orden. Crea la clase `Tiquete` con:

  - Una constante `TARIFA_MINUTO` de `120`.
  - Un `numero` consecutivo que empieza en 1 y se asigna solo.
  - Una `placa` que no puede cambiar y unos `minutos`.
  - Un constructor `Tiquete(String placa, int minutos)` y otro `Tiquete(String placa)` que empieza con 0 minutos.
  - `agregarMinutos(int cantidad)`, `total()` y `resumen()`.

  No cambies el `main`.
starter: |
  class Tiquete {
      // Tu código aquí
  }

  public class Main {
      public static void main(String[] args) {
          Tiquete carro = new Tiquete("ABC123", 90);
          Tiquete moto = new Tiquete("XYZ98F");
          moto.agregarMinutos(30);

          System.out.println(carro.resumen());
          System.out.println(moto.resumen());
          System.out.println("Tarifa: $" + Tiquete.TARIFA_MINUTO);
      }
  }
expectedOutput: |
  Tiquete 1 - ABC123: 90 min, $10800
  Tiquete 2 - XYZ98F: 30 min, $3600
  Tarifa: $120
hints:
  - "Necesitas dos cosas distintas: un contador static compartido y un número propio de cada tiquete."
  - "El segundo constructor puede ser una sola línea: this(placa, 0);"
rubric: |
  La salida debe coincidir. Verifica: TARIFA_MINUTO static final; contador static separado del numero de cada objeto (si numero es
  static, los dos tiquetes mostrarían el mismo número); placa y numero final; el constructor corto reutiliza el largo con this(...);
  resumen usa total() en vez de repetir la fórmula. Penaliza duplicar la asignación en ambos constructores.
```
