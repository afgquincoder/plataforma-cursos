---
slug: relaciones-y-composicion
title: "Objetos que trabajan juntos"
summary: "Composición, listas de objetos y diagramas de clases para comunicar un diseño."
minutes: 40
---
# Un objeto dentro de otro

Un sistema real son muchos objetos pequeños que colaboran. Un pedido **tiene** un cliente y **tiene** productos. A construir objetos a partir de otros se le llama **composición**, y es la herramienta que más vas a usar.

```java
record Cliente(String nombre, String ciudad) {}

class Pedido {
    private final Cliente cliente;       // un objeto como atributo

    Pedido(Cliente cliente) {
        this.cliente = cliente;
    }
}
```

## Muchos objetos: `ArrayList`

Los arreglos tienen tamaño fijo, y un pedido puede tener 1 o 40 productos. `ArrayList` es una lista que crece sola:

```java
import java.util.ArrayList;
import java.util.List;

List<String> ciudades = new ArrayList<>();
ciudades.add("Cali");
ciudades.add("Pasto");
ciudades.get(0);          // "Cali"
ciudades.size();          // 2
ciudades.remove("Cali");

for (String ciudad : ciudades) {
    System.out.println(ciudad);
}
```

Entre `< >` va el tipo de lo que guarda. `List<int>` no existe: para números se usa `List<Integer>`. En el siguiente curso verás las colecciones a fondo; con esto te alcanza por ahora.

## Cada quien con su responsabilidad

```java
record Linea(String producto, int precio, int cantidad) {
    int subtotal() {
        return precio * cantidad;          // la línea sabe cuánto vale
    }
}

class Pedido {
    private final Cliente cliente;
    private final List<Linea> lineas = new ArrayList<>();

    Pedido(Cliente cliente) {
        this.cliente = cliente;
    }

    void agregar(String producto, int precio, int cantidad) {
        lineas.add(new Linea(producto, precio, cantidad));
    }

    int total() {
        int total = 0;
        for (Linea linea : lineas) {
            total += linea.subtotal();      // el pedido solo suma
        }
        return total;
    }

    List<Linea> getLineas() {
        return List.copyOf(lineas);         // una copia que no se puede modificar
    }
}
```

Dos decisiones para copiar en tus proyectos:

1. **Cada objeto calcula lo suyo.** `Pedido` no multiplica precios: se lo pide a cada `Linea`.
2. **No regales tu lista interna.** Si `getLineas` devolviera `lineas` directamente, cualquiera podría hacer `pedido.getLineas().clear()` y saltarse tus reglas. `List.copyOf` lo evita.

> 🚧 **Ojo con las cadenas largas.** `pedido.getCliente().getDireccion().getCiudad().getNombre()` obliga a esa línea a conocer cuatro clases. Si cambia una, se rompe. Mejor `pedido.ciudadDeEntrega()`. A esto se le conoce como la **ley de Demeter**: habla solo con tus amigos cercanos.

## Diagramas de clases

Antes de escribir código, un dibujo de dos minutos ahorra horas. **UML** es la notación estándar:

```mermaid
classDiagram
    class Pedido {
        -Cliente cliente
        -List~Linea~ lineas
        +agregar(producto, precio, cantidad)
        +total() int
    }
    class Linea {
        +String producto
        +int precio
        +int cantidad
        +subtotal() int
    }
    class Cliente {
        +String nombre
        +String ciudad
    }
    Pedido "1" *-- "*" Linea : contiene
    Pedido "*" --> "1" Cliente : pertenece a
```

- Cada caja tiene nombre, atributos y métodos. `-` es privado y `+` es público.
- `*--` es **composición fuerte**: las líneas no existen sin su pedido.
- `-->` es **asociación**: el cliente existe aunque borres el pedido.
- Los números son la **multiplicidad**: un pedido tiene muchas (`*`) líneas, y cada pedido es de un solo (`1`) cliente.

En Mermaid se escribe así:

```text
classDiagram
    class Pedido {
        -Cliente cliente
        +total() int
    }
    Pedido "1" *-- "*" Linea : contiene
    Pedido "*" --> "1" Cliente : pertenece a
```

No dibujes todos los getters. Un buen diagrama muestra **lo que ayuda a entender o a discutir** el diseño.

```quiz
id: quiz-composicion
title: "Relaciones entre objetos"
questions:
  - prompt: "Un método devuelve directamente su lista privada. ¿Cuál es el riesgo?"
    options: ["La lista se copia completa en cada llamada y gasta el doble de memoria", "Quien la recibe puede modificarla sin pasar por tus reglas", "El compilador lo impide porque la lista es private", "La lista queda vacía después de devolverla"]
    answer: 1
    explanation: "Se entrega la referencia a la misma lista. private protege la variable, no el objeto al que apunta."
  - prompt: "¿Dónde pondrías el cálculo precio por cantidad de cada producto del pedido?"
    options: ["En Main, que es quien imprime los resultados", "En Cliente, que es quien paga", "En Linea, que tiene los dos datos", "En Pedido, que tiene la lista"]
    answer: 2
    explanation: "El comportamiento va junto a los datos que usa. Pedido solo suma los subtotales."
  - prompt: "¿Qué significa Curso \"1\" *-- \"*\" Leccion en un diagrama de clases?"
    options: ["Una lección pertenece a muchos cursos", "Un curso tiene máximo una lección", "Curso es un tipo especial de Leccion", "Un curso se compone de muchas lecciones"]
    answer: 3
    explanation: "El 1 está del lado de Curso y el * del lado de Leccion. El rombo indica composición."
```

```codigo
id: codigo-pedido
title: "Pedido de una panadería"
points: 20
language: java
prompt: |
  Construye `Linea` (record) y `Pedido`:

  - `agregar(producto, precio, cantidad)` agrega una línea. Si la cantidad es menor que 1, lanza `IllegalArgumentException` con el
    mensaje `La cantidad debe ser al menos 1`.
  - `total()` suma los subtotales. Si pasan de 50000 aplica un **10 % de descuento**.
  - `imprimir()` muestra cada línea y el total.
  - `getLineas()` devuelve una copia que no permite modificar el pedido.

  No cambies el `main`.
starter: |
  import java.util.ArrayList;
  import java.util.List;

  // Linea y Pedido aquí

  public class Main {
      public static void main(String[] args) {
          Pedido pedido = new Pedido("Marta");
          pedido.agregar("Pandebono", 2500, 4);
          pedido.agregar("Torta", 48000, 1);
          try {
              pedido.agregar("Buñuelo", 2000, 0);
          } catch (IllegalArgumentException e) {
              System.out.println("Error: " + e.getMessage());
          }
          pedido.imprimir();
          System.out.println("Líneas: " + pedido.getLineas().size());
      }
  }
expectedOutput: |
  Error: La cantidad debe ser al menos 1
  Pedido de Marta
  4 x Pandebono = $10000
  1 x Torta = $48000
  Total: $52200
  Líneas: 2
hints:
  - "Pon la validación en el constructor compacto del record: así ninguna Linea inválida puede existir."
  - "Para el 10 % con enteros: subtotal - subtotal / 10."
rubric: |
  La salida debe coincidir (58000 menos 10 % = 52200). Verifica: Linea calcula su subtotal; Pedido guarda List<Linea> private final;
  getLineas con List.copyOf o equivalente; constantes para el umbral de 50000 y el descuento; total no imprime. Penaliza calcular
  precio por cantidad en varios lugares o tener listas paralelas.
```

```diagrama
id: diagrama-biblioteca
title: "Diseña una biblioteca"
points: 15
prompt: |
  Dibuja el diagrama de clases de una biblioteca de barrio:

  - Un **libro** tiene título y autor, y la biblioteca puede tener **varios ejemplares** del mismo libro.
  - Un **socio** puede tener hasta 3 **préstamos** activos.
  - Un préstamo es de un ejemplar a un socio, con fecha de entrega.

  Incluye atributos, al menos un método importante por clase y la multiplicidad de cada relación.
starter: |
  classDiagram
      class Libro {
          +String titulo
          +String autor
      }
      class Ejemplar {
          -String codigo
      }
      Libro "1" *-- "*" Ejemplar : tiene
rubric: |
  Debe incluir Libro, Ejemplar, Socio y Prestamo. Relaciones: Libro 1 a muchos Ejemplar; Socio 1 a 0..3 Prestamo; Prestamo a 1
  Ejemplar. Libro y Ejemplar separados es la clave: si guarda el título en cada ejemplar, explica la repetición. Métodos con sentido
  del negocio en al menos dos clases (prestar, devolver, estaVencido, puedePedirPrestado). Acepta variaciones razonables, como una
  clase Biblioteca. 70+ si las cuatro clases y las multiplicidades son coherentes.
```
