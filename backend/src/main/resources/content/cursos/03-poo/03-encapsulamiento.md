---
slug: encapsulamiento
title: "Encapsulamiento: objetos que se cuidan solos"
summary: "Usar private para proteger las reglas del negocio, y por qué generar getters y setters para todo no es encapsular."
minutes: 40
---
# Que nadie pueda dañar tu objeto

```java
class CuentaBancaria {
    int saldo;
}

cuenta.saldo = -5000000;    // compila sin problema 😱
```

La regla "el saldo nunca es negativo" existe en tu cabeza, pero no en el código. Cualquier línea del programa puede romperla, y cuando pase tendrás que revisar **todas** para encontrar la culpable.

**Encapsular** es esconder los datos y ofrecer operaciones que respetan las reglas.

```java
class CuentaBancaria {
    private int saldo;                       // nadie lo toca desde afuera

    int getSaldo() {                         // se puede leer
        return saldo;
    }

    void depositar(int monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
        saldo += monto;
    }

    void retirar(int monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
        if (monto > saldo) {
            throw new IllegalStateException("Saldo insuficiente");
        }
        saldo -= monto;
    }
}
```

Ahora `cuenta.saldo = -5000000` no compila, y si algún día el saldo sale mal, el error solo puede estar **dentro de esta clase**.

Una regla que siempre debe cumplirse se llama **invariante**. El trabajo de una clase es que sus invariantes no se puedan romper desde afuera.

## Lanzar una excepción

`throw` detiene el método y avisa que algo salió mal. Quien llamó puede atraparlo con `try/catch`:

```java
try {
    cuenta.retirar(999999);
    System.out.println("Retiro exitoso");       // no se ejecuta
} catch (IllegalStateException e) {
    System.out.println("No se pudo: " + e.getMessage());
}
```

| Excepción | Cuándo |
|---|---|
| `IllegalArgumentException` | El dato que me pasaron no es válido |
| `IllegalStateException` | El dato está bien, pero el objeto no puede hacer eso ahora |

**Falla rápido:** valida al principio, antes de cambiar nada. Un objeto a medio modificar es peor que un error. En el curso de Java moderno verás las excepciones a fondo.

## Los niveles de acceso

| Modificador | Quién puede usarlo |
|---|---|
| `private` | Solo la misma clase |
| *(nada)* | Las clases del mismo paquete (la misma carpeta) |
| `protected` | El mismo paquete y las clases hijas |
| `public` | Todo el mundo |

**Regla práctica:** los atributos siempre `private`, y los métodos `private` hasta que alguien de afuera los necesite. Abrir algo después es fácil. Cerrarlo cuando medio sistema ya lo usa, no.

## Getters y setters: ni todos ni siempre

El IDE te genera un `get` y un `set` por cada atributo con dos clics. Compara:

```java
// ❌ Es un atributo público con más pasos
cuenta.setSaldo(cuenta.getSaldo() - 50000);

// ✅ El objeto hace el trabajo y cuida la regla
cuenta.retirar(50000);
```

Con `setSaldo` la regla vuelve a quedar regada por fuera. A este consejo se le llama ***Tell, don't ask***: dile al objeto qué hacer, en vez de pedirle los datos para hacerlo tú.

- **Getter:** solo si alguien necesita leer el dato.
- **Setter:** solo si el dato cambia libremente, sin reglas. Es raro.
- **Métodos con nombre del negocio:** casi siempre. `retirar`, `cancelar` y `aplicarDescuento` dicen mucho más que `setEstado(3)`.

## Encapsular también es seguridad

Un objeto que valida sus datos es tu primera defensa. Si una cantidad negativa no puede existir dentro de `Pedido`, un atacante que mande `-3` unidades para que la tienda *le deba* plata a él se encuentra con una excepción. Ese ataque es real y se ha visto en tiendas en línea.

Cuida también lo que muestras: una clase `Usuario` **no** debería tener un `getContrasena()`. Mejor un método `verificarContrasena(intento)` que responda sí o no.

```quiz
id: quiz-encapsulamiento
title: "Encapsulamiento"
questions:
  - prompt: "¿Cuál es la razón principal para usar private en un atributo?"
    options: ["Que el programa corra más rápido", "Que el dato quede cifrado en la memoria", "Que las reglas sobre ese dato vivan en un solo lugar", "Que otras clases no puedan crear objetos de ese tipo"]
    answer: 2
    explanation: "Si solo la clase puede cambiar el dato, solo ella puede romper la regla. private no cifra ni acelera nada."
  - prompt: "Una clase tiene todos los atributos private, con get y set públicos sin validación. ¿Está bien encapsulada?"
    options: ["No: cualquiera puede dejar el objeto en un estado inválido", "Sí: los atributos son private y eso es lo que define el encapsulamiento", "Sí: los setters impiden que se asignen valores incorrectos", "No: en Java los getters deben ser siempre private"]
    answer: 0
    explanation: "Un setter sin reglas equivale a un atributo público. Lo que importa es que el objeto proteja sus invariantes."
  - prompt: "Llaman a retirar(50000) y el saldo es 20000. ¿Qué excepción encaja mejor?"
    options: ["NullPointerException", "IllegalStateException", "ArithmeticException", "IndexOutOfBoundsException"]
    answer: 1
    explanation: "El monto es válido, pero el objeto no puede hacer esa operación en su estado actual."
  - prompt: "¿Cuál método expresa mejor la intención del negocio?"
    options: ["pedido.setEstado(4)", "pedido.getEstado().set(4)", "pedido.actualizar(true)", "pedido.cancelar()"]
    answer: 3
    explanation: "Dice qué pasa y le permite al pedido validar si todavía se puede cancelar."
```

```codigo
id: codigo-cuenta
title: "Una cuenta que no se deja dañar"
points: 20
language: java
prompt: |
  Completa `CuentaBancaria` con estas reglas:

  - El titular es obligatorio (ni `null` ni en blanco) y no cambia.
  - El saldo empieza en 0 y solo cambia con `depositar` y `retirar`.
  - Los montos deben ser mayores que cero.
  - No se puede retirar más de lo que hay.
  - `transferir(destino, monto)` pasa dinero a otra cuenta. Si falla, **ninguna** de las dos cambia.

  Usa los mensajes que aparecen en la salida esperada. No cambies el `main`.
starter: |
  class CuentaBancaria {
      // Tu código aquí
  }

  public class Main {
      public static void main(String[] args) {
          CuentaBancaria ana = new CuentaBancaria("Ana");
          CuentaBancaria luis = new CuentaBancaria("Luis");
          ana.depositar(100000);
          ana.transferir(luis, 30000);

          try {
              ana.transferir(luis, 500000);
          } catch (IllegalStateException e) {
              System.out.println("Error: " + e.getMessage());
          }
          try {
              luis.depositar(-10);
          } catch (IllegalArgumentException e) {
              System.out.println("Error: " + e.getMessage());
          }
          try {
              new CuentaBancaria("  ");
          } catch (IllegalArgumentException e) {
              System.out.println("Error: " + e.getMessage());
          }
          System.out.println(ana.getTitular() + ": " + ana.getSaldo());
          System.out.println(luis.getTitular() + ": " + luis.getSaldo());
      }
  }
expectedOutput: |
  Error: Saldo insuficiente
  Error: El monto debe ser mayor que cero
  Error: El titular es obligatorio
  Ana: 70000
  Luis: 30000
hints:
  - "La validación del monto se repite: sácala a un método private."
  - "transferir puede reutilizar retirar y depositar. ¿En qué orden para que un fallo no cambie nada?"
rubric: |
  La salida debe coincidir. Verifica: atributos private, titular final, sin setSaldo; validación antes de modificar;
  IllegalArgumentException para datos inválidos e IllegalStateException para saldo insuficiente; transferir reutiliza retirar y
  luego depositar, en ese orden; la validación del monto no está duplicada. Como mejora puedes mencionar qué pasa si destino es
  null: se retira y luego falla. Es un detalle avanzado, no lo penalices fuerte.
```

```caso
id: caso-setters
title: "Revisa el código de un compañero"
points: 20
minWords: 70
prompt: |
  En un Pull Request encuentras esta clase para una tienda en línea:

  ```java
  class Pedido {
      private int total;
      private String estado;   // "NUEVO", "PAGADO", "ENVIADO", "CANCELADO"

      public int getTotal() { return total; }
      public void setTotal(int total) { this.total = total; }
      public String getEstado() { return estado; }
      public void setEstado(String estado) { this.estado = estado; }
  }
  ```

  Tu compañero dice: "Está encapsulada, todo es `private`". Escribe tu comentario de revisión: explica con **dos ejemplos concretos**
  qué puede salir mal y propón qué métodos tendría la clase en lugar de los setters. Recuerda el tono que viste en
  [Pull Requests](/cursos/terminal-git/pull-requests).
rubric: |
  Evalúa: (1) explica que setters sin reglas equivalen a atributos públicos; (2) dos fallas concretas, por ejemplo total negativo o
  que no corresponde a los productos, enviar un pedido sin pagar, cancelar uno ya enviado, un estado mal escrito como "pagado";
  (3) propone métodos del negocio como pagar(), enviar(), cancelar() con sus validaciones, y calcular el total en vez de asignarlo;
  (4) tono respetuoso que critica el código y no a la persona. Bonus si sugiere un enum para el estado. 70+ si cumple (1), (2) y (3).
```
