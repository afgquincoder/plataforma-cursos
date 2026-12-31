---
slug: igualdad-records-enums
title: "Igualdad, records y enums"
summary: "Por qué == no sirve para comparar objetos, y dos herramientas modernas para modelar valores."
minutes: 35
---
# ¿Cuándo son iguales dos objetos?

```java
class Punto {
    final int x;
    final int y;
    Punto(int x, int y) { this.x = x; this.y = y; }
}

Punto a = new Punto(2, 3);
Punto b = new Punto(2, 3);
System.out.println(a == b);        // false
System.out.println(a.equals(b));   // false 😮
System.out.println(a);             // Punto@1b6d3586
```

- `==` compara **referencias**: ¿son el mismo objeto? Son dos `new`, así que no.
- `equals` debería comparar **contenido**, pero si no le dices cómo, hace lo mismo que `==`.
- Al imprimirlo sale un nombre raro porque Java tampoco sabe cómo quieres mostrarlo.

Todas las clases reciben de fábrica tres métodos que puedes redefinir: `toString`, `equals` y `hashCode`.

```java
import java.util.Objects;

class Punto {
    final int x;
    final int y;
    Punto(int x, int y) { this.x = x; this.y = y; }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Punto otro && x == otro.x && y == otro.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
```

`@Override` le pide al compilador que verifique que de verdad estás redefiniendo un método existente. Si escribes `tostring`, te avisa. **Úsalo siempre.**

> ⚠️ **`equals` y `hashCode` van en pareja.** Si dos objetos son iguales, su `hashCode` debe ser el mismo. Si redefines solo `equals`, colecciones como `HashSet` o `HashMap` no encuentran objetos que sí están. Es una pregunta clásica de entrevista.

## Records: todo eso en una línea

Para clases que solo representan **un valor**, Java tiene los `record`:

```java
record Punto(int x, int y) {}

Punto a = new Punto(2, 3);
System.out.println(a.equals(new Punto(2, 3)));   // true
System.out.println(a);                           // Punto[x=2, y=3]
System.out.println(a.x());                       // 2 (sin "get")
```

Un record te da el constructor, los métodos para leer, `equals`, `hashCode` y `toString`. Sus datos son `final`: es **inmutable**, no cambia después de creado.

También puede validar y tener métodos:

```java
record Dinero(long pesos) {
    Dinero {                                  // constructor compacto: sin repetir parámetros
        if (pesos < 0) {
            throw new IllegalArgumentException("El dinero no puede ser negativo");
        }
    }

    Dinero mas(Dinero otro) {
        return new Dinero(pesos + otro.pesos);   // no cambia: devuelve uno nuevo
    }
}
```

Es la misma idea de `String`, que también devuelve uno nuevo en cada operación.

> 💰 **Nunca uses `double` para dinero.** `0.1 + 0.2` da `0.30000000000000004`. Usa enteros (`long`) en la unidad más pequeña o `BigDecimal`.

## Entidad o valor

| | Valor | Entidad |
|---|---|---|
| ¿Qué la identifica? | Su contenido | Un identificador |
| ¿Cambia con el tiempo? | No, se reemplaza | Sí |
| Ejemplos | Dinero, fecha, dirección, color | Cliente, pedido, cuenta |
| En Java | `record` | `class` |

Un billete de 50.000 vale lo mismo que otro. En cambio, dos clientes llamados Ana Pérez son personas distintas aunque compartan el nombre.

## Enums: una lista cerrada de opciones

¿Recuerdas el `String estado` de la lección pasada? Alguien escribe `"Pagado"` en vez de `"PAGADO"` y nadie se entera. Un `enum` define los únicos valores posibles:

```java
enum Estado { NUEVO, PAGADO, ENVIADO, CANCELADO }

Estado estado = Estado.NUEVO;
estado = Estado.PAGDO;      // ❌ no compila: el error se detecta al escribirlo
```

Un enum también puede tener datos y métodos, y combina muy bien con `switch`:

```java
enum Envio {
    NORMAL(8000), EXPRESS(15000);

    final int costo;
    Envio(int costo) { this.costo = costo; }
}

String mensaje = switch (estado) {
    case NUEVO -> "Esperando pago";
    case PAGADO -> "Preparando tu pedido";
    case ENVIADO -> "Va en camino";
    case CANCELADO -> "Pedido cancelado";
};
```

No hace falta `default`: si mañana agregas `DEVUELTO`, este `switch` **deja de compilar** hasta que decidas qué hacer con él. El compilador te muestra cada lugar que debes actualizar. Los enums sí se comparan con `==`, porque de cada valor existe un solo objeto.

```quiz
id: quiz-igualdad
title: "Igualdad y valores"
questions:
  - prompt: "record Color(String hex) {} ¿Qué da new Color(\"#fff\").equals(new Color(\"#fff\"))?"
    options: ["false, porque son dos objetos distintos creados con new", "true, porque los records comparan contenido", "No compila sin escribir equals", "Depende de la memoria disponible"]
    answer: 1
    explanation: "El record genera un equals que compara todos sus componentes."
  - prompt: "Redefiniste equals pero no hashCode. ¿Qué problema puedes tener?"
    options: ["El programa no compila hasta que lo agregues", "El operador == empieza a comparar contenido", "El método toString empieza a mostrar los datos equivocados", "Un HashSet no encuentra un objeto que sí contiene"]
    answer: 3
    explanation: "Las colecciones hash buscan primero por hashCode. Si dos objetos iguales tienen códigos distintos, buscan en el lugar equivocado."
  - prompt: "¿Cuál de estos conceptos modelarías como record?"
    options: ["Una coordenada en el mapa", "Un cliente con su historial de compras", "Una cuenta bancaria", "Un pedido en curso"]
    answer: 0
    explanation: "Una coordenada es su contenido y no cambia. Los demás tienen identidad propia y evolucionan."
  - prompt: "¿Qué ventaja tiene un enum sobre un String para el estado de un pedido?"
    options: ["Ocupa menos espacio en el código", "Permite agregar estados mientras el programa corre", "Un valor mal escrito se detecta al compilar", "Se puede traducir a otros idiomas automáticamente"]
    answer: 2
    explanation: "Solo existen los valores declarados, así que un error de escritura ni siquiera compila."
```

```codigo
id: codigo-domicilio
title: "Domicilios con valores seguros"
points: 20
language: java
prompt: |
  Modela el cobro de un domicilio:

  - Un `record Dinero(long pesos)` que **rechace negativos** con el mensaje `El dinero no puede ser negativo`, con los métodos
    `mas(Dinero otro)` y `por(int cantidad)`. Al imprimirlo debe verse como `$25000`.
  - Un `enum Zona` con `CENTRO` (costo 4000), `NORTE` (6000) y `RURAL` (12000). El costo es de tipo `Dinero`.

  No cambies el `main`.
starter: |
  // record Dinero y enum Zona aquí

  public class Main {
      static Dinero cobrar(Dinero plato, int cantidad, Zona zona) {
          return plato.por(cantidad).mas(zona.costo);
      }

      public static void main(String[] args) {
          Dinero almuerzo = new Dinero(15000);
          for (Zona zona : Zona.values()) {
              System.out.println(zona + ": " + cobrar(almuerzo, 2, zona));
          }
          System.out.println("¿Iguales? " + new Dinero(30000).equals(almuerzo.por(2)));
          System.out.println("Almuerzo sigue en " + almuerzo);
          try {
              new Dinero(-1);
          } catch (IllegalArgumentException e) {
              System.out.println("Error: " + e.getMessage());
          }
      }
  }
expectedOutput: |
  CENTRO: $34000
  NORTE: $36000
  RURAL: $42000
  ¿Iguales? true
  Almuerzo sigue en $15000
  Error: El dinero no puede ser negativo
hints:
  - "Un record puede redefinir toString igual que una clase."
  - "Los valores del enum se escriben así: CENTRO(new Dinero(4000)), ..."
rubric: |
  La salida debe coincidir. Dinero debe ser record con constructor compacto (o canónico) que valida, y mas/por deben devolver un
  Dinero nuevo. toString redefinido con @Override. Zona debe ser enum con atributo final costo de tipo Dinero. Penaliza reescribir
  equals a mano en el record, o usar if/switch para el costo en lugar de guardarlo en el enum.
```
