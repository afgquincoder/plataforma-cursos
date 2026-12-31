---
slug: solid-sustitucion-e-interfaces
title: "SOLID: sustitución e interfaces pequeñas"
summary: "Herencias que cumplen lo que prometen e interfaces que no obligan a mentir."
minutes: 35
---
# L: cumplir la promesa del padre

En el curso de POO viste la prueba "es un" y te adelanté el nombre de **Liskov**. La idea es que, si un código funciona con el padre, debe funcionar con **cualquier** hijo, sin enterarse.

```java
class Cuenta {
    protected int saldo;

    /** Retira el monto. El saldo baja exactamente en esa cantidad. */
    void retirar(int monto) { saldo -= monto; }
}

class CuentaAPlazoFijo extends Cuenta {
    @Override
    void retirar(int monto) {
        throw new UnsupportedOperationException("No se puede retirar antes de la fecha");
    }
}
```

Esto compila y la frase "una cuenta a plazo fijo es una cuenta" suena bien. Pero este método, que nadie tocó, ahora explota:

```java
void cobrarCuotaDeManejo(List<Cuenta> cuentas) {
    for (Cuenta cuenta : cuentas) {
        cuenta.retirar(12000);        // 💥 cuando aparece una de plazo fijo
    }
}
```

La hija rompió la promesa. El arreglo típico, que es un parche, es `if (cuenta instanceof CuentaAPlazoFijo)` por todas partes.

### Cómo reconocerlo

Un hijo rompe el contrato cuando:

- Lanza una excepción donde el padre no lo hacía.
- **Pide más** que el padre: el padre acepta cualquier monto y el hijo solo múltiplos de 10.000.
- **Entrega menos**: el padre promete una lista y el hijo devuelve `null`.
- Deja un método vacío porque "no aplica".

### Cómo arreglarlo

Pon en el padre solo lo que **todos** cumplen, y lo demás en un tipo aparte:

```mermaid
classDiagram
    class Cuenta {
        +saldo() int
    }
    class CuentaRetirable {
        <<interface>>
        +retirar(monto)
    }
    Cuenta <|-- CuentaAhorros
    Cuenta <|-- CuentaAPlazoFijo
    CuentaRetirable <|.. CuentaAhorros
```

`cobrarCuotaDeManejo` ahora pide una `List<CuentaRetirable>`. Pasarle una cuenta a plazo fijo **ni siquiera compila**. El error pasó de la madrugada en producción a tu pantalla.

# I: interfaces pequeñas

Un método que "no aplica" suele ser culpa de una interfaz demasiado grande:

```java
interface Impresora {
    void imprimir(String documento);
    void escanear(String destino);
    void enviarFax(String numero);
}

class ImpresoraSencilla implements Impresora {
    @Override public void imprimir(String documento) { ... }
    @Override public void escanear(String destino) { throw new UnsupportedOperationException(); }  // 😬
    @Override public void enviarFax(String numero) { throw new UnsupportedOperationException(); }  // 😬
}
```

La **segregación de interfaces** dice: nadie debería depender de métodos que no usa. Divide por **rol**:

```java
interface Impresora { void imprimir(String documento); }
interface Escaner { void escanear(String destino); }

class ImpresoraSencilla implements Impresora { ... }
class Multifuncional implements Impresora, Escaner { ... }
```

Cada método que recibe una de estas pide **solo lo que necesita**:

```java
void imprimirRecibo(Impresora impresora, Recibo recibo) { ... }
```

Esa firma dice la verdad: aquí solo se imprime. Y para probarla, tu objeto falso tiene un método y no tres.

Java ya trabaja así. `Comparable`, `Iterable` y `AutoCloseable` tienen un solo método abstracto cada una, y una clase implementa las que le correspondan.

> 🔐 **También es seguridad.** Si al módulo de reportes le entregas una interfaz `LectorDeClientes` sin métodos para borrar, un error en los reportes no puede borrar clientes. Se llama **principio de mínimo privilegio**: dale a cada quien solo lo que necesita. Lo verás de nuevo con los permisos de bases de datos.

```quiz
id: quiz-lsp-isp
title: "L e I"
questions:
  - prompt: "¿Cuál subclase rompe la sustitución de Liskov?"
    options: ["Una que calcula el mismo resultado con un algoritmo más rápido", "Una que lanza una excepción donde el padre prometía funcionar", "Una que agrega un método nuevo que el padre no tiene", "Una que guarda un registro de cada llamada y luego usa super"]
    answer: 1
    explanation: "Quien trabajaba con el padre recibe un fallo inesperado. Las otras respetan el contrato."
  - prompt: "Implementas una interfaz y dejas dos métodos vacíos porque no aplican. ¿Qué indica?"
    options: ["Que la clase debería ser abstracta para no escribirlos", "Que faltan comentarios que expliquen por qué están vacíos", "Que Java obliga a escribir más código del necesario", "Que la interfaz agrupa roles distintos"]
    answer: 3
    explanation: "Al dividirla, la clase implementa solo los roles que cumple de verdad."
  - prompt: "Un método solo necesita leer productos. ¿Qué parámetro es mejor?"
    options: ["LectorDeProductos", "RepositorioCompleto, por si después necesita más", "La conexión a la base de datos", "Object, para aceptar cualquier implementación"]
    answer: 0
    explanation: "Pide lo mínimo: se entiende mejor, se prueba fácil y no puede modificar nada por accidente."
```

```codigo
id: codigo-vehiculos
title: "La flota de domicilios"
points: 25
language: java
prompt: |
  Una empresa de domicilios tiene motos, bicicletas y carros eléctricos. Alguien creó una interfaz para todos y ahora el programa
  **falla** al tanquear la flota. Ejecútalo para ver el error.

  Rediseña las interfaces para que:

  - Cada vehículo implemente solo lo que puede hacer.
  - No quede ninguna `UnsupportedOperationException` ni preguntas con `instanceof`.
  - Sea **imposible** pasar una bicicleta a la estación de gasolina: no debe compilar.
starter: |
  import java.util.*;

  interface Vehiculo {
      String entregar(String pedido);
      String tanquear();
      String cargarBateria();
  }

  class Moto implements Vehiculo {
      public String entregar(String pedido) { return "Moto entrega " + pedido; }
      public String tanquear() { return "Moto con tanque lleno"; }
      public String cargarBateria() { throw new UnsupportedOperationException("La moto no tiene batería"); }
  }

  class Bicicleta implements Vehiculo {
      public String entregar(String pedido) { return "Bicicleta entrega " + pedido; }
      public String tanquear() { throw new UnsupportedOperationException("La bicicleta no usa gasolina"); }
      public String cargarBateria() { throw new UnsupportedOperationException("La bicicleta no tiene batería"); }
  }

  class CarroElectrico implements Vehiculo {
      public String entregar(String pedido) { return "Carro entrega " + pedido; }
      public String tanquear() { throw new UnsupportedOperationException("El carro no usa gasolina"); }
      public String cargarBateria() { return "Carro con batería al 100 %"; }
  }

  public class Main {
      public static void main(String[] args) {
          List<Vehiculo> flota = List.of(new Moto(), new Bicicleta(), new CarroElectrico());
          for (Vehiculo v : flota) {
              System.out.println(v.entregar("arepas"));
          }
          for (Vehiculo v : flota) {
              System.out.println(v.tanquear());
          }
      }
  }
expectedOutput: |
  Moto entrega arepas
  Bicicleta entrega arepas
  Carro entrega arepas
  Moto con tanque lleno
  Carro con batería al 100 %
hints:
  - "Piensa en roles: ¿quién reparte?, ¿quién usa gasolina?, ¿quién usa batería?"
  - "En main puedes tener una lista por rol. El mismo objeto puede estar en dos listas."
rubric: |
  La salida debe coincidir. Verifica: tres interfaces pequeñas con nombres por rol; cada clase implementa solo las suyas; sin
  UnsupportedOperationException, instanceof ni métodos vacíos; listas tipadas por rol. Penaliza dejar una interfaz grande con métodos
  default que no hacen nada, porque sigue mintiendo.
```
