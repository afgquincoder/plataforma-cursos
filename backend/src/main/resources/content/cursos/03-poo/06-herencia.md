---
slug: herencia
title: "Herencia: cuándo sí y cuándo no"
summary: "Reutilizar y especializar con extends y super, y reconocer cuándo la herencia te va a complicar la vida."
minutes: 35
---
# Una clase a partir de otra

Una empresa paga a sus empleados. Todos tienen nombre y salario base, pero los vendedores además ganan comisión. Con **herencia**, `Vendedor` parte de lo que `Empleado` ya tiene:

```java
class Empleado {
    private final String nombre;
    private final int salarioBase;

    Empleado(String nombre, int salarioBase) {
        this.nombre = nombre;
        this.salarioBase = salarioBase;
    }

    String getNombre() { return nombre; }

    int pagoMensual() { return salarioBase; }
}

class Vendedor extends Empleado {
    private final int ventas;

    Vendedor(String nombre, int salarioBase, int ventas) {
        super(nombre, salarioBase);        // primero se construye la parte de Empleado
        this.ventas = ventas;
    }

    @Override
    int pagoMensual() {
        return super.pagoMensual() + ventas * 5 / 100;   // lo del padre, más la comisión
    }
}
```

```mermaid
classDiagram
    Empleado <|-- Vendedor
    class Empleado {
        -String nombre
        -int salarioBase
        +pagoMensual() int
    }
    class Vendedor {
        -int ventas
        +pagoMensual() int
    }
```

- `extends`: `Vendedor` hereda los atributos y métodos de `Empleado`.
- `super(...)`: llama al constructor del padre.
- `super.metodo()`: usa la versión del padre de un método.
- `@Override`: esta versión **reemplaza** a la del padre.

En UML, la flecha con triángulo vacío va del hijo al padre y se lee "es un".

## ¿Qué ve la clase hija?

Lo `private` del padre existe dentro del objeto, pero la hija no puede tocarlo directamente. Eso es bueno: las reglas del padre siguen protegidas. Si la hija necesita el dato, usa `getNombre()`.

También existe `protected`, que le da acceso a las hijas. Úsalo poco, porque amarra las dos clases: ya no puedes cambiar el atributo del padre sin revisar a todos los hijos.

En Java una clase tiene **un solo padre**. Si no escribes `extends`, el padre es `Object`, y de ahí vienen `toString`, `equals` y `hashCode`.

## La prueba "es un"

La herencia tiene sentido solo si la frase "**un X es un Y**" es verdad **siempre** y en todo lo que hace Y.

- Un vendedor **es un** empleado. ✅
- Un carro **es un** motor. ❌ Un carro **tiene un** motor: eso es composición.
- Un pedido **es una** lista de productos. ❌ Si `Pedido extends ArrayList`, cualquiera puede llamar a `pedido.clear()` y tus reglas desaparecen.

Ojo, que el español también engaña. Un cuadrado *es un* rectángulo en geometría, pero si `Rectangulo` permite cambiar el ancho sin cambiar el alto, un `Cuadrado` no puede cumplir esa promesa. La regla exacta es: **la hija debe poder usarse en cualquier lugar donde se espere al padre, sin sorpresas**. Se llama **principio de sustitución de Liskov** y lo verás de nuevo en SOLID.

## El problema de heredar de más

Ahora la empresa pide supervisores con bono, vendedores que también son supervisores, y personal por horas:

```mermaid
flowchart TD
    E[Empleado] --> V[Vendedor]
    E --> S[Supervisor]
    E --> H[PorHoras]
    V --> VS[VendedorSupervisor]
    H --> VH[VendedorPorHoras]
    H --> SH[SupervisorPorHoras]
```

Cada combinación necesita otra clase, y un vendedor que asciende a supervisor tendría que **cambiar de clase**, algo que un objeto no puede hacer. Con composición, el empleado **tiene** una lista de conceptos de pago:

```java
record Concepto(String nombre, int valor) {}

class Empleado {
    private final List<Concepto> conceptos = new ArrayList<>();
    // comisión, bono, horas extra: se agregan y se quitan sin crear clases nuevas
}
```

Por eso oirás tanto la frase **"prefiere la composición sobre la herencia"**. No dice que la herencia sea mala. Dice que empieces por composición y uses herencia cuando la relación "es un" sea clara y estable.

> Si una clase no fue pensada para tener hijas, puedes marcarla `final` y nadie podrá extenderla. `String` y todos los records son así.

```quiz
id: quiz-herencia
title: "Herencia"
questions:
  - prompt: "¿Qué hace super(nombre, base) en el constructor de una clase hija?"
    options: ["Llama al constructor de la clase padre", "Crea un segundo objeto de tipo padre", "Copia los métodos del padre en la hija", "Convierte la clase hija en abstracta"]
    answer: 0
    explanation: "Hay un solo objeto. super inicializa la parte que viene del padre."
  - prompt: "¿En cuál caso la herencia es la mejor opción?"
    options: ["Un Carro necesita usar un Motor para poder arrancar", "Una Factura necesita guardar una lista de productos", "Un Cliente necesita tener una dirección de entrega", "Una CuentaAhorros es una Cuenta que además paga intereses"]
    answer: 3
    explanation: "Pasa la prueba es un. Los otros tres son relaciones tiene un."
  - prompt: "El padre tiene private int saldo. ¿Qué pasa si la hija escribe saldo = 0?"
    options: ["Cambia el saldo del padre", "No compila, porque no tiene acceso", "Crea un saldo nuevo que es propio de la hija", "Lanza una excepción al ejecutar"]
    answer: 1
    explanation: "private es solo para la misma clase. La hija debe usar los métodos que el padre ofrece."
  - prompt: "Cada nueva combinación de funciones te obliga a crear otra subclase. ¿Qué indica?"
    options: ["Que faltan más niveles de herencia", "Que los métodos deberían ser static", "Que conviene pasar a composición", "Que la clase padre debe ser final"]
    answer: 2
    explanation: "La explosión de subclases es la señal clásica de que esas funciones deberían ser piezas que el objeto tiene."
```

```codigo
id: codigo-cuentas-herencia
title: "Cuenta de ahorros y cuenta corriente"
points: 20
language: java
prompt: |
  La clase `Cuenta` ya está lista. Crea dos hijas:

  - `CuentaAhorros` tiene una tasa mensual en porcentaje. `pagarIntereses()` **deposita** el interés del saldo actual.
  - `CuentaCorriente` tiene un cupo de sobregiro: permite retirar hasta `saldo + cupo`. Redefine `disponible()`.

  Mira que `retirar` ya usa `disponible()`: no necesitas reescribirlo. No cambies `Cuenta` ni el `main`.
starter: |
  class Cuenta {
      private final String titular;
      private int saldo;

      Cuenta(String titular, int saldoInicial) {
          this.titular = titular;
          this.saldo = saldoInicial;
      }

      int getSaldo() { return saldo; }

      int disponible() { return saldo; }

      void depositar(int monto) { saldo += monto; }

      boolean retirar(int monto) {
          if (monto > disponible()) return false;
          saldo -= monto;
          return true;
      }

      @Override
      public String toString() { return titular + ": " + saldo; }
  }

  // CuentaAhorros y CuentaCorriente aquí

  public class Main {
      public static void main(String[] args) {
          CuentaAhorros ana = new CuentaAhorros("Ana", 1000000, 2);
          ana.pagarIntereses();
          System.out.println(ana);

          CuentaCorriente taller = new CuentaCorriente("Taller", 200000, 300000);
          System.out.println("Retirar 450000: " + taller.retirar(450000));
          System.out.println("Retirar 100000: " + taller.retirar(100000));
          System.out.println(taller);
      }
  }
expectedOutput: |
  Ana: 1020000
  Retirar 450000: true
  Retirar 100000: false
  Taller: -250000
hints:
  - "Cada constructor hijo empieza con super(titular, saldoInicial)."
  - "disponible() en la corriente puede apoyarse en super.disponible()."
rubric: |
  La salida debe coincidir. Verifica: extends y super(...) correctos; atributos nuevos private final; pagarIntereses reutiliza
  depositar y getSaldo; CuentaCorriente redefine disponible con @Override sin reescribir retirar. Penaliza cambiar saldo a protected
  o public, o copiar código de Cuenta. Explica en la retroalimentación por qué retirar funcionó sin tocarlo.
```
