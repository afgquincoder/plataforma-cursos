---
slug: metodos
title: "Métodos: divide y vencerás"
summary: "Crear métodos con parámetros y retorno, alcance de variables, sobrecarga y por qué las funciones pequeñas importan."
minutes: 30
---
# Métodos

Un **método** es un bloque de código con nombre que realiza **una tarea**. Lo defines una vez y lo usas (lo *llamas*) cuantas veces quieras.

```java
public class Main {

    public static void main(String[] args) {
        double total = calcularTotalConIva(50_000);
        System.out.println(total); // 59500.0
        saludar("Laura");
    }

    static double calcularTotalConIva(double subtotal) {
        final double IVA = 0.19;
        return subtotal * (1 + IVA);
    }

    static void saludar(String nombre) {
        System.out.println("Hola, " + nombre);
    }
}
```

## Anatomía

```text
static  double  calcularTotalConIva ( double subtotal ) { ... return valor; }
  │       │            │                    │
  │       │            │                    └─ parámetros (entradas)
  │       │            └─ nombre: verbo en camelCase
  │       └─ tipo de retorno (void = no devuelve nada)
  └─ por ahora todos nuestros métodos serán static (lo entenderás en POO)
```

- **Parámetros**: los datos que el método necesita.
- **`return`**: devuelve el resultado y termina el método.
- **`void`**: el método hace algo (imprimir, guardar) pero no devuelve valor.

## Alcance (scope)

Una variable solo existe **dentro del bloque** `{ }` donde se declaró:

```java
static void ejemplo() {
    int x = 5;
    if (x > 0) {
        int y = 10;   // y solo existe dentro del if
    }
    // System.out.println(y); ❌ no compila
}
```

## Sobrecarga

Puedes tener varios métodos con el **mismo nombre** si reciben **parámetros distintos**:

```java
static int sumar(int a, int b) { return a + b; }
static double sumar(double a, double b) { return a + b; }
static int sumar(int a, int b, int c) { return a + b + c; }
```

## Por qué importan los métodos pequeños

Este es tu primer contacto con el **código limpio** y con un principio que verás en SOLID: la **responsabilidad única**.

- Un método debe hacer **una cosa** y su nombre debe decir **cuál**. Si para nombrarlo necesitas "y" (`validarYGuardarYEnviar`), probablemente son tres métodos.
- Los métodos cortos se **prueban** más fácil (tendrás pruebas automáticas más adelante).
- Evitas **duplicar código** (principio DRY: *Don't Repeat Yourself*). Si copias y pegas el mismo bloque, conviértelo en método.

```java
// ❌ Un main que hace de todo
// ✅ Un main que "cuenta la historia" llamando métodos con buenos nombres:
public static void main(String[] args) {
    double subtotal = calcularSubtotal(3, 4_500);
    double total = aplicarIva(subtotal);
    imprimirFactura(subtotal, total);
}
```

```quiz
id: quiz-metodos
title: "Métodos"
questions:
  - prompt: "¿Qué significa void en la firma de un método?"
    options: ["Que no recibe parámetros", "Que no devuelve ningún valor", "Que es privado", "Que está vacío"]
    answer: 1
    explanation: "void indica que no hay valor de retorno. Puede recibir parámetros sin problema."
  - prompt: "¿Qué es la sobrecarga de métodos?"
    options: ["Un método que hace demasiadas cosas", "Varios métodos con el mismo nombre y distintos parámetros", "Llamar un método muchas veces", "Un error de memoria"]
    answer: 1
    explanation: "Java elige cuál ejecutar según el número y tipo de argumentos."
  - prompt: "Un método se llama procesarPedidoYEnviarCorreoYActualizarInventario. ¿Qué indica?"
    options: ["Que está muy bien documentado", "Que probablemente viola la responsabilidad única y debería dividirse", "Que es eficiente", "Nada"]
    answer: 1
    explanation: "Las 'Y' en el nombre delatan varias responsabilidades. Divídelo en métodos con una tarea cada uno."
```

```codigo
id: codigo-imc
title: "Calculadora de IMC con métodos"
points: 20
language: java
prompt: |
  Escribe un programa que calcule el **índice de masa corporal** (IMC = peso / estatura²) y su clasificación.

  Crea al menos estos métodos:

  - `double calcularImc(double pesoKg, double estaturaM)`
  - `String clasificarImc(double imc)` → "Bajo peso" (< 18.5), "Normal" (< 25), "Sobrepeso" (< 30), "Obesidad".
  - `void imprimirResultado(String nombre, double imc, String clasificacion)`

  Desde `main`, prueba con al menos **dos personas** distintas.
starter: |
  public class Main {
      public static void main(String[] args) {

      }

      // Tus métodos aquí
  }
expectedOutput: |
  Ana: IMC 22.0 (Normal)
  Luis: IMC 27.8 (Sobrepeso)
rubric: |
  Debe tener los tres métodos con firmas razonables (static), cada uno con una sola responsabilidad: calcular, clasificar,
  imprimir. calcularImc correcto (peso / (estatura*estatura)). clasificarImc con umbrales correctos usando if/else if
  y return temprano. main debe reutilizar los métodos con al menos dos personas (sin duplicar lógica). Valora nombres
  y formato del decimal. Penaliza lógica duplicada o cálculos dentro de imprimirResultado.
```

```caso
id: caso-refactor
title: "¿Un método gigante o varios pequeños?"
points: 20
minWords: 80
prompt: |
  Tu compañero de equipo escribió un método `main` de 300 líneas que lee los datos de un pedido, calcula impuestos,
  aplica descuentos, valida el inventario, imprime la factura y envía un correo. "Funciona, ¿para qué cambiarlo?", dice.

  Escríbele un mensaje (como en un *code review*) explicando **por qué** conviene dividirlo en métodos, **cómo** lo
  dividirías (nombra los métodos que crearías) y **qué riesgos** tiene dejarlo así. Sé respetuoso y concreto.
rubric: |
  Evalúa: (1) argumentos válidos: legibilidad, responsabilidad única, reutilización/DRY, facilidad para probar y para
  encontrar errores, trabajo en equipo; (2) una propuesta concreta de división con nombres de métodos descriptivos
  (ej: leerPedido, calcularImpuestos, aplicarDescuentos, validarInventario, imprimirFactura, enviarCorreo);
  (3) riesgos de no hacerlo (bugs al modificar, difícil de probar, conflictos en Git); (4) tono respetuoso de code
  review. 70+ si cubre bien al menos (1) y (2).
```
