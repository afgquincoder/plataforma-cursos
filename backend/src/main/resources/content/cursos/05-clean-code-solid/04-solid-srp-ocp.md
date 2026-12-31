---
slug: solid-responsabilidad-y-extension
title: "SOLID: responsabilidad única y abierto/cerrado"
summary: "Los dos principios que más vas a usar: separar razones de cambio y agregar sin modificar."
minutes: 40
---
# Cinco principios con nombre propio

**SOLID** es una sigla que reúne cinco ideas de diseño. Las vas a oír en entrevistas y revisiones de código. Ya usaste varias sin saberlo.

| Letra | Principio | En una frase |
|---|---|---|
| **S** | *Single Responsibility* | Una clase, una razón para cambiar |
| **O** | *Open/Closed* | Agrega comportamiento sin modificar lo que ya funciona |
| **L** | *Liskov Substitution* | Un hijo debe poder reemplazar al padre sin sorpresas |
| **I** | *Interface Segregation* | Interfaces pequeñas y específicas |
| **D** | *Dependency Inversion* | Depende de contratos, no de detalles |

Son **guías, no leyes**. Su objetivo es que un cambio en el negocio toque pocas partes del código. Si aplicarlos lo hace más difícil de entender, los estás usando mal.

## S: una razón para cambiar

```java
class Factura {
    int calcularTotal() { ... }          // cambia si cambian los impuestos
    String generarHtml() { ... }         // cambia si cambia el diseño
    void guardarEnBaseDeDatos() { ... }  // cambia si cambia la base de datos
}
```

Tres personas distintas pueden pedir cambios en esta clase: contabilidad, diseño e infraestructura. Un ajuste de color podría dañar los impuestos.

```mermaid
flowchart LR
    F[Factura<br/>reglas y totales]
    V[FacturaHtml<br/>presentación] --> F
    R[RepositorioFacturas<br/>guardar y buscar] --> F
```

La pregunta útil no es "¿cuántas cosas hace?", sino "**¿quién me pediría cambiarla?**". Si la respuesta son varias personas con intereses distintos, divide.

No lo lleves al extremo: una clase por método también es difícil de seguir. `calcularSubtotal`, `calcularIva` y `calcularTotal` cambian juntos y deben vivir juntos.

## O: abierto para extender, cerrado para modificar

```java
int calcularEnvio(Pedido pedido) {
    return switch (pedido.transportadora()) {
        case "RAPIDISIMO" -> 12000 + pedido.peso() * 800;
        case "ECONOMICO" -> 7000 + pedido.peso() * 500;
        default -> throw new IllegalArgumentException("Transportadora desconocida");
    };
}
```

Cada transportadora nueva obliga a **abrir este método**, que ya funcionaba, y volver a probarlo todo. Si el mismo `switch` está también en el rastreo y en la etiqueta, son tres archivos.

Con una interfaz, agregar es **escribir una clase nueva**:

```java
interface Transportadora {
    String nombre();
    int costo(int peso);
}

class Rapidisimo implements Transportadora {
    @Override public String nombre() { return "Rapidísimo"; }
    @Override public int costo(int peso) { return 12000 + peso * 800; }
}
```

El código que las usa recibe una `List<Transportadora>` y no se entera de cuántas hay:

```java
Optional<Transportadora> masBarata(int peso) {
    return transportadoras.stream().min(Comparator.comparingInt(t -> t.costo(peso)));
}
```

En algún lugar hay que **armar** esa lista, claro. La idea es que sea un solo sitio, cerca del arranque del programa.

### ¿Cuándo aplicarlo?

No puedes estar abierto a todos los cambios posibles, porque cada punto de extensión cuesta. Hazlo donde **ya viste** que las cosas cambian. Si en dos años solo ha existido una transportadora, el método simple está bien.

> 🧭 Los principios se apoyan entre sí: separar responsabilidades (S) deja piezas pequeñas, y con piezas pequeñas es fácil extender (O).

```quiz
id: quiz-srp-ocp
title: "S y O"
questions:
  - prompt: "¿Qué pregunta ayuda más a detectar una violación de responsabilidad única?"
    options: ["¿Cuántas líneas tiene la clase en total?", "¿Cuántos atributos privados declara?", "¿La clase tiene más de un constructor?", "¿Quiénes pedirían cambios en esta clase?"]
    answer: 3
    explanation: "Si son áreas con intereses distintos, sus cambios chocarán en el mismo archivo. El tamaño es solo una pista."
  - prompt: "Una clase Factura tiene subtotal(), iva() y total(). ¿Hay que dividirla en tres?"
    options: ["Sí: cada método es una responsabilidad distinta", "No: cambian juntos y por la misma razón", "Sí: así cada clase queda con menos líneas", "No: una clase nunca se debe dividir después de publicada"]
    answer: 1
    explanation: "Los tres dependen de la misma regla de negocio. Separarlos solo obligaría a saltar entre archivos."
  - prompt: "¿Cómo se ve el principio abierto/cerrado cuando llega un nuevo medio de pago?"
    options: ["Se escribe una clase nueva que cumple la interfaz", "Se agrega un case en cada switch que pregunta por el medio", "Se copia la clase de tarjeta y se le cambia el nombre", "Se agrega un boolean al método de cobro"]
    answer: 0
    explanation: "Lo existente no se toca, así que no se puede dañar."
  - prompt: "Un método tiene un switch que solo aparece ahí y no ha cambiado en dos años. ¿Lo conviertes en interfaz?"
    options: ["Sí: un switch siempre viola el principio abierto/cerrado", "Sí: así queda listo para lo que pueda pasar", "No: funciona, es claro y no hay señal de cambio", "No: las interfaces no pueden reemplazar un switch"]
    answer: 2
    explanation: "La flexibilidad tiene costo. Conviene pagarla donde los cambios ocurren de verdad."
```

```codigo
id: codigo-comisiones
title: "Comisiones que cambian cada mes"
points: 25
language: java
prompt: |
  La clase `Liquidador` calcula comisiones, arma el texto e imprime, y cada nuevo tipo de vendedor obliga a modificarla.

  1. Separa el **cálculo** de la **presentación**.
  2. Convierte cada tipo de comisión en una clase que cumple una interfaz.
  3. Agrega el tipo `aliado`: 3 % de las ventas, **con un máximo de 100000**. No debes tocar las clases de los otros tipos.

  Puedes reescribir todo, incluido el `main`. La salida debe ser la esperada.
starter: |
  class Liquidador {
      void liquidar(String nombre, String tipo, int ventas) {
          int comision = 0;
          if (tipo.equals("interno")) {
              comision = ventas * 5 / 100;
          } else if (tipo.equals("externo")) {
              comision = 50000 + ventas * 8 / 100;
          }
          System.out.println(nombre + " (" + tipo + "): $" + comision);
      }
  }

  public class Main {
      public static void main(String[] args) {
          Liquidador liquidador = new Liquidador();
          liquidador.liquidar("Ana", "interno", 2000000);
          liquidador.liquidar("Luis", "externo", 1000000);
          // Falta: Sara, aliado, con ventas de 5000000
      }
  }
expectedOutput: |
  Ana (interno): $100000
  Luis (externo): $130000
  Sara (aliado): $100000
hints:
  - "La interfaz puede tener dos métodos: nombre() y calcular(int ventas)."
  - "¿Quién debería saber su tipo de comisión? Un record Vendedor puede llevarla como atributo."
rubric: |
  La salida debe coincidir. Verifica: interfaz con una implementación por tipo; cálculo sin System.out; presentación en un método o
  clase aparte; agregar aliado fue una clase nueva y una línea en main; el máximo con Math.min y constante. Penaliza que quede un
  if/switch por tipo o Strings para elegir el cálculo. Acepta lambdas como implementación si quedan legibles.
```
