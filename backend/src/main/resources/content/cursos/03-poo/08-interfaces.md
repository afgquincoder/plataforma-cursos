---
slug: interfaces
title: "Interfaces: programar contra un contrato"
summary: "Separar el qué del cómo para poder cambiar piezas y probar tu código sin depender del mundo exterior."
minutes: 40
---
# El tomacorriente de tu código

Un tomacorriente no sabe si vas a conectar una licuadora o un cargador. Solo define **la forma del enchufe**. Una **interfaz** es eso: un contrato que dice **qué** se puede hacer, sin decir **cómo**.

```java
interface MedioPago {
    boolean cobrar(int monto);
}

class Efectivo implements MedioPago {
    @Override
    public boolean cobrar(int monto) {
        System.out.println("Recibido en efectivo: $" + monto);
        return true;
    }
}

class Tarjeta implements MedioPago {
    private int cupo;

    Tarjeta(int cupo) { this.cupo = cupo; }

    @Override
    public boolean cobrar(int monto) {
        if (monto > cupo) return false;
        cupo -= monto;
        return true;
    }
}
```

Los métodos de una interfaz son `public` aunque no lo escribas, por eso la clase que la implementa sí debe ponerlo.

Ahora la caja registradora trabaja con el contrato:

```java
class Caja {
    void pagar(int total, MedioPago medio) {
        System.out.println(medio.cobrar(total) ? "Pago exitoso" : "Pago rechazado");
    }
}
```

`Caja` no conoce ni a `Tarjeta` ni a `Efectivo`. Cuando la tienda acepte Nequi o Daviplata, `Caja` no se toca.

```mermaid
classDiagram
    class MedioPago {
        <<interface>>
        +cobrar(monto) boolean
    }
    Caja ..> MedioPago : usa
    MedioPago <|.. Efectivo
    MedioPago <|.. Tarjeta
    MedioPago <|.. Nequi
```

En UML, `<|..` con línea punteada significa "implementa".

## ¿Interfaz o clase abstracta?

| | Interfaz | Clase abstracta |
|---|---|---|
| Expresa | Lo que algo **puede hacer** | Lo que algo **es** |
| Atributos de cada objeto | No tiene | Sí |
| Cuántas por clase | Todas las que quieras | Una sola |
| Úsala cuando | Cosas distintas cumplen un mismo rol | Las hijas comparten datos y código |

En la duda, **empieza con una interfaz**: te compromete menos.

```java
class Celular implements Reproductor, Camara, Telefono { }   // varios roles
```

Las interfaces pueden traer métodos con cuerpo, marcados con `default`:

```java
interface MedioPago {
    boolean cobrar(int monto);

    default int comision(int monto) { return 0; }   // quien quiera, lo redefine
}
```

## Recibe tus piezas, no las fabriques

Compara estas dos versiones:

```java
// ❌ Amarrada: siempre manda correos de verdad
class RegistroUsuarios {
    private final CorreoGmail correo = new CorreoGmail();
}

// ✅ Flexible: alguien le entrega la pieza
class RegistroUsuarios {
    private final Mensajero mensajero;

    RegistroUsuarios(Mensajero mensajero) {
        this.mensajero = mensajero;
    }

    void registrar(String email) {
        mensajero.enviar(email, "¡Te damos la bienvenida!");
    }
}
```

Recibir las dependencias por el constructor se llama **inyección de dependencias**. Suena elegante, pero es solo eso: **que te las pasen**. Todo Spring Boot gira alrededor de esta idea, así que cuando llegues allá ya lo vas a entender.

## La gran ventaja: probar sin efectos secundarios

¿Cómo pruebas `RegistroUsuarios` sin mandar correos reales? Le entregas una pieza falsa:

```java
class MensajeroFalso implements Mensajero {
    int enviados = 0;

    @Override
    public void enviar(String para, String texto) {
        enviados++;
    }
}

MensajeroFalso falso = new MensajeroFalso();
new RegistroUsuarios(falso).registrar("ana@correo.com");
System.out.println(falso.enviados == 1 ? "✅ Pasa" : "❌ Falla");
```

Con la versión amarrada esto es imposible. **Si algo es difícil de probar, casi siempre está mal separado.**

> ⚖️ **No le pongas interfaz a todo.** Una interfaz con una sola implementación, creada "por si acaso", solo agrega archivos. Vale la pena cuando hay varias implementaciones o cuando la pieza toca el mundo exterior: correos, pagos, base de datos, la hora.

```quiz
id: quiz-interfaces
title: "Interfaces"
questions:
  - prompt: "¿Qué gana Caja al recibir un MedioPago en vez de una Tarjeta?"
    options: ["Que los cobros se hagan más rápido, sin esperar al banco", "Que ningún pago pueda ser rechazado", "Que ya no necesite crear objetos", "Que acepte nuevos medios de pago sin cambiar"]
    answer: 3
    explanation: "Depende del contrato y no de una implementación, así que las nuevas encajan sin tocarla."
  - prompt: "Tres clases comparten atributos y buena parte del código, y las tres son un Vehiculo. ¿Qué usas?"
    options: ["Una clase abstracta", "Una interfaz sin métodos", "Un record con herencia", "Un enum con tres valores"]
    answer: 0
    explanation: "Hay relación es un, con datos y código compartidos. Una interfaz no guarda atributos por objeto."
  - prompt: "¿Qué es la inyección de dependencias?"
    options: ["Que cada clase cree con new los objetos que necesita usar", "Que un objeto reciba desde afuera las piezas que necesita", "Que todas las clases del proyecto hereden de una clase base", "Que los objetos se guarden en atributos static compartidos"]
    answer: 1
    explanation: "Normalmente por el constructor. Así puedes entregar la pieza real o una falsa para probar."
  - prompt: "¿En qué caso una interfaz sobra?"
    options: ["Para enviar correos, porque hay varios proveedores", "Para cobrar, porque hay varios medios de pago", "Para una clase de cálculo simple con una sola versión", "Para leer la hora, porque las pruebas necesitan fijarla"]
    answer: 2
    explanation: "Un cálculo puro se prueba directamente y no tiene variantes. La interfaz solo añadiría un archivo."
```

```codigo
id: codigo-descuentos
title: "Descuentos intercambiables"
points: 25
language: java
prompt: |
  Una tienda cambia sus promociones cada semana. Crea la interfaz `Descuento` con `int aplicar(int total)` y tres implementaciones:

  - `SinDescuento`: devuelve el mismo total.
  - `Porcentaje(int valor)`: descuenta ese porcentaje.
  - `MontoFijo(int valor)`: resta ese valor, pero el total **nunca baja de 0**.

  Crea también `Carrito`, que **recibe el descuento por el constructor**, con `agregar(int precio)` y `total()`.

  No cambies el `main`.
starter: |
  // Tu código aquí

  public class Main {
      static void probar(String nombre, Descuento descuento) {
          Carrito carrito = new Carrito(descuento);
          carrito.agregar(30000);
          carrito.agregar(20000);
          System.out.println(nombre + ": $" + carrito.total());
      }

      public static void main(String[] args) {
          probar("Normal", new SinDescuento());
          probar("20 %", new Porcentaje(20));
          probar("Bono de 15000", new MontoFijo(15000));
          probar("Bono de 80000", new MontoFijo(80000));
      }
  }
expectedOutput: |
  Normal: $50000
  20 %: $40000
  Bono de 15000: $35000
  Bono de 80000: $0
hints:
  - "Carrito guarda un Descuento private final y lo usa solo en total()."
  - "Math.max(0, ...) evita totales negativos."
  - "Un record también puede implementar una interfaz: record Porcentaje(int valor) implements Descuento { ... }"
rubric: |
  La salida debe coincidir. Verifica: interfaz con un método; tres implementaciones independientes con public y @Override; Carrito
  recibe Descuento por el constructor y no menciona ninguna implementación concreta; sin if ni switch por tipo. Valora validar que
  el porcentaje esté entre 0 y 100. Cuéntale que esto es el patrón Strategy, que verá más adelante.
```

```caso
id: caso-dependencias
title: "El código que no se puede probar"
points: 20
minWords: 80
prompt: |
  Una app de citas médicas tiene esta clase:

  ```java
  class Recordatorios {
      void enviarPendientes() {
          BaseDatosHospital bd = new BaseDatosHospital("servidor-real", "clave123");
          LocalDateTime ahora = LocalDateTime.now();
          for (Cita cita : bd.citasEntre(ahora, ahora.plusHours(24))) {
              new ServicioSms().enviar(cita.telefono(), "Mañana tienes cita");
          }
      }
  }
  ```

  Cada vez que alguien la prueba, **los pacientes reales reciben mensajes**.

  1. ¿Qué dependencias externas tiene la clase?
  2. ¿Cómo la rediseñarías? Nombra las interfaces, sus métodos y cómo llegan a `Recordatorios`.
  3. ¿Cómo comprobarías, sin molestar a nadie, que solo se avisa a quienes tienen cita en las próximas 24 horas?
  4. Hay un problema de **seguridad** a la vista. ¿Cuál es?
rubric: |
  Evalúa: (1) identifica base de datos, servicio de SMS y la hora actual (la hora es la más difícil de ver); (2) interfaces con
  métodos razonables, como Agenda.citasEntre, Mensajero.enviar y Reloj.ahora (o java.time.Clock), recibidas por el constructor;
  (3) implementaciones falsas con citas de ejemplo dentro y fuera del rango, una hora fija y verificación de a quién se envió;
  (4) la contraseña está escrita en el código: debe ir en variables de entorno y hay que cambiarla. 70+ si resuelve (2) y (3) y
  detecta (4). No exijas la hora para el 70, pero sí para el 90.
```
