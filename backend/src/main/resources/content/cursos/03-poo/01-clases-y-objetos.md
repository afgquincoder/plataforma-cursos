---
slug: clases-y-objetos
title: "Clases y objetos"
summary: "Por qué existen los objetos, cómo crear tu primera clase y qué guarda realmente una variable."
minutes: 35
---
# El problema: datos que andan sueltos

En la billetera guardaste los movimientos en dos arreglos: uno para los montos y otro para las descripciones. Funcionó, pero tenía una trampa: **nada obliga a que los dos arreglos vayan sincronizados**. Si ordenas uno y olvidas el otro, el arriendo termina costando lo del mercado.

La programación orientada a objetos (**POO**) resuelve eso con una idea sencilla: **juntar los datos que van juntos con las operaciones que los usan**.

## Clase y objeto

- Una **clase** es el molde: dice qué datos tiene algo y qué sabe hacer.
- Un **objeto** es una cosa concreta hecha con ese molde. También se le dice **instancia**.

```java
class Producto {
    String nombre;      // atributos: lo que el objeto sabe
    int precio;
    int unidades;

    int valorEnBodega() {            // métodos: lo que el objeto hace
        return precio * unidades;
    }

    void vender(int cantidad) {
        unidades -= cantidad;
    }
}
```

Con el molde listo, creas todos los objetos que quieras con `new`:

```java
Producto cafe = new Producto();
cafe.nombre = "Café";
cafe.precio = 18000;
cafe.unidades = 10;

Producto panela = new Producto();
panela.nombre = "Panela";
panela.precio = 4500;
panela.unidades = 20;

cafe.vender(3);
System.out.println(cafe.unidades);           // 7
System.out.println(panela.unidades);         // 20: es otro objeto
System.out.println(cafe.valorEnBodega());    // 126000
```

Fíjate en que `vender` no lleva `static` y no recibe el producto como parámetro. Se llama **sobre** un objeto (`cafe.vender(3)`) y trabaja con los datos de ese objeto.

> 💡 **¿Y `static`?** Hasta ahora todos tus métodos lo llevaban porque no pertenecían a ningún objeto. Un método sin `static` necesita un objeto para funcionar. En la siguiente lección lo vemos con calma.

## Una variable guarda una referencia

Este es el punto que más confunde al empezar. Una variable de tipo `int` guarda el número. Una variable de tipo `Producto` **no guarda el producto, guarda la dirección donde está**. A esa dirección se le llama **referencia**.

```java
Producto a = new Producto();
a.precio = 1000;

Producto b = a;       // copia la referencia, no el producto
b.precio = 5000;

System.out.println(a.precio);   // 5000
```

```mermaid
flowchart LR
    a[variable a] --> P["Producto<br/>precio = 5000"]
    b[variable b] --> P
```

Hay **un solo** producto y dos variables que lo señalan. Es como tener el mismo contacto guardado en dos celulares: la persona es una sola.

Por la misma razón, si le pasas un objeto a un método y el método lo modifica, el cambio se ve afuera.

## `null`: una referencia que no señala nada

```java
Producto p = null;
p.vender(1);      // NullPointerException
```

`null` significa "aquí no hay objeto". Pedirle algo a `null` produce el error más famoso de Java. Cuando lo veas, no pienses "¿qué tiene de malo esta línea?", sino "**¿por qué esta variable nunca recibió un objeto?**".

Los atributos que no llenas quedan con un valor por defecto: `0` para los números, `false` para `boolean` y `null` para los objetos, incluido `String`.

## Cómo reconocer una buena clase

Toma un enunciado y busca los **sustantivos** y los **verbos**:

> "La tienda tiene **productos** con nombre y precio. Un producto se puede **vender** y **reabastecer**."

Los sustantivos importantes son candidatos a clases, sus características son atributos y los verbos son métodos. No es una regla exacta, pero es un gran punto de partida.

**Convenciones:** las clases van en singular y con mayúscula inicial (`Producto`, `CuentaBancaria`). Los atributos y métodos empiezan en minúscula. En un proyecto real, cada clase va en su propio archivo con el mismo nombre: `Producto.java`. En los ejercicios de esta página las escribimos todas en un solo archivo por comodidad, y solo `Main` lleva `public`.

```quiz
id: quiz-clases-objetos
title: "Clases, objetos y referencias"
questions:
  - prompt: "¿Cuál describe mejor la diferencia entre clase y objeto?"
    options: ["La clase es el molde y el objeto es una cosa concreta creada con él", "La clase guarda los datos de todos los objetos y el objeto solo guarda los métodos", "Son dos nombres para lo mismo, aunque en Java se prefiere decir objeto", "El objeto se escribe en el código y la clase se crea al ejecutar con new"]
    answer: 0
    explanation: "Una clase se escribe una vez; con new creas todos los objetos que necesites, cada uno con sus propios datos."
  - prompt: "Producto a = new Producto(); Producto b = a; b.precio = 900; ¿Cuánto vale a.precio?"
    options: ["0, porque a no se modificó", "null, porque a perdió su objeto", "900, porque a y b señalan el mismo objeto", "Da error de compilación"]
    answer: 2
    explanation: "La asignación copia la referencia. Solo hubo un new, así que solo hay un objeto."
  - prompt: "Creas un Producto con new y no llenas el nombre. ¿Qué vale ese atributo?"
    options: ["Un texto vacío", "null", "El nombre de la clase", "Nada: el programa no compila"]
    answer: 1
    explanation: "Los atributos que son objetos, como String, empiezan en null. Los números empiezan en 0."
  - prompt: "Te sale NullPointerException en la línea carrito.agregar(cafe). ¿Qué revisas primero?"
    options: ["Que el método agregar exista en la clase", "Que el producto cafe tenga un precio mayor que cero", "Que la clase Carrito sea pública", "Que la variable carrito haya recibido un objeto"]
    answer: 3
    explanation: "Lo que está antes del punto vale null. Si el método no existiera, ni siquiera compilaría."
```

```codigo
id: codigo-producto
title: "Tu primera clase"
points: 15
language: java
prompt: |
  Crea la clase `Producto` con los atributos `nombre`, `precio` y `unidades`, y estos métodos:

  - `vender(int cantidad)`: descuenta unidades y devuelve `true`. Si no hay suficientes, **no cambia nada** y devuelve `false`.
  - `reabastecer(int cantidad)`: suma unidades.
  - `valorEnBodega()`: devuelve precio por unidades.

  El `main` ya está escrito. No lo cambies: haz que funcione.
starter: |
  class Producto {
      // Atributos y métodos aquí
  }

  public class Main {
      public static void main(String[] args) {
          Producto cafe = new Producto();
          cafe.nombre = "Café";
          cafe.precio = 18000;
          cafe.unidades = 10;

          System.out.println("Vender 3: " + cafe.vender(3));
          System.out.println("Vender 50: " + cafe.vender(50));
          cafe.reabastecer(5);
          System.out.println(cafe.nombre + ": " + cafe.unidades + " unidades, $" + cafe.valorEnBodega());
      }
  }
expectedOutput: |
  Vender 3: true
  Vender 50: false
  Café: 12 unidades, $216000
hints:
  - "Los métodos de Producto no llevan static."
  - "En vender, revisa primero si alcanza y devuelve false antes de tocar las unidades."
rubric: |
  La salida debe coincidir. Producto debe tener los tres atributos y los tres métodos sin static. vender debe validar antes de
  modificar. Penaliza si vender imprime en vez de devolver, si repite el cálculo del valor en main o si cambió el main.
  No exijas private ni constructores: aún no se han visto. Menciónalos como lo que viene.
```
