---
slug: variables-y-tipos
title: "Variables y tipos de datos"
summary: "Cómo guardar información en memoria, los tipos primitivos, String, var y las constantes."
minutes: 25
---
# Variables: cajas con nombre

Una **variable** es un espacio en memoria con un **nombre**, un **tipo** y un **valor**. En Java declaras el tipo para que el compilador sepa qué puede guardarse ahí.

```java
int edad = 28;              // tipo nombre = valor;
String nombre = "Laura";
double saldo = 1_250_000.50; // el _ solo ayuda a leer números grandes
boolean esEstudiante = true;
```

Puedes cambiar el valor después (por eso se llama *variable*):

```java
edad = 29;          // ya no se escribe el tipo
saldo = saldo - 50_000;
```

## Tipos primitivos más usados

| Tipo | Guarda | Ejemplo | Cuándo usarlo |
|---|---|---|---|
| `int` | Enteros (±2.100 millones) | `int unidades = 3;` | Conteos, edades, cantidades |
| `long` | Enteros muy grandes | `long poblacion = 52_000_000L;` | IDs, milisegundos, cifras enormes |
| `double` | Decimales | `double promedio = 4.35;` | Cálculos científicos y promedios |
| `boolean` | `true` o `false` | `boolean activo = false;` | Banderas, condiciones |
| `char` | Un solo carácter | `char inicial = 'L';` | Letras sueltas (comillas simples) |

Y uno que **no es primitivo** pero usarás todo el tiempo:

| Tipo | Guarda | Ejemplo |
|---|---|---|
| `String` | Texto | `String ciudad = "Cali";` |

> ⚠️ **Dinero y decimales:** `double` tiene errores de redondeo (`0.1 + 0.2` da `0.30000000000000004`). En aplicaciones reales de dinero se usa `BigDecimal` o se guardan **centavos en un `long`**. Lo verás más adelante; por ahora basta con saber que existe el problema.

## `var`: inferencia de tipos

Desde Java 10 puedes dejar que el compilador deduzca el tipo **cuando es obvio**:

```java
var mensaje = "Hola";   // el compilador sabe que es String
var total = 0;          // int
```

El tipo sigue existiendo y no puede cambiar (`total = "hola"` no compila). Úsalo cuando mejore la lectura, no para ocultar información.

## Constantes con `final`

Si un valor no debe cambiar, márcalo con `final`. Por convención las constantes van en `MAYUSCULAS_CON_GUIONES`:

```java
final double IVA = 0.19;          // IVA general en Colombia
final int MAX_INTENTOS = 3;
```

## Concatenar y formatear texto

```java
String nombre = "Laura";
int edad = 28;
System.out.println("Hola, " + nombre + ". Tienes " + edad + " años.");
System.out.printf("%s tiene %d años%n", nombre, edad);
String texto = "Saldo: %,.2f".formatted(1250000.5); // Saldo: 1,250,000.50
```

## Conversiones entre tipos

```java
int entero = 7;
double decimal = entero;          // automático: no se pierde información
double precio = 9.99;
int truncado = (int) precio;      // casting explícito: queda 9 (se pierde el decimal)
int desdeTexto = Integer.parseInt("42");
String aTexto = String.valueOf(42);
```

## Buenas prácticas de nombres

| ❌ Evita | ✅ Prefiere | Por qué |
|---|---|---|
| `int x = 5;` | `int cantidadProductos = 5;` | El nombre explica la intención |
| `String n;` | `String nombreCliente;` | Sin abreviaturas crípticas |
| `double Precio;` | `double precio;` | camelCase para variables |
| `boolean bandera;` | `boolean tieneDescuento;` | Los booleanos se leen como pregunta |

```quiz
id: quiz-variables
title: "Variables y tipos"
questions:
  - prompt: "¿Qué tipo usarías para guardar si un usuario aceptó los términos y condiciones?"
    options: ["int", "String", "boolean", "double"]
    answer: 2
    explanation: "Es un sí/no: boolean (true/false). Un buen nombre sería aceptoTerminos."
  - prompt: "¿Qué imprime: int x = (int) 7.9; System.out.println(x);"
    options: ["8", "7", "7.9", "Error de compilación"]
    answer: 1
    explanation: "El casting a int trunca (corta) la parte decimal, no redondea."
  - prompt: "¿Cuál es el problema de usar double para manejar dinero?"
    options: ["Ocupa mucha memoria", "Tiene errores de redondeo en decimales", "No permite números negativos", "No existe en Java"]
    answer: 1
    explanation: "double usa representación binaria aproximada. Para dinero se usa BigDecimal o centavos en long."
  - prompt: "¿Qué pasa con: var total = 10; total = \"diez\";"
    options: ["Funciona, var acepta cualquier cosa", "No compila: total es int", "Imprime diez", "Convierte el texto a número"]
    answer: 1
    explanation: "var infiere el tipo una sola vez (int). Después no puede cambiar de tipo."
```

```codigo
id: codigo-factura
title: "Mini factura"
points: 15
language: java
prompt: |
  Una tienda vende **3 cuadernos** a **$4.500** cada uno. Crea variables con nombres descriptivos para:
  el producto, la cantidad, el precio unitario, el subtotal, el IVA (19 %, como constante con `final`) y el total.

  Imprime una pequeña factura con todos los valores. Usa `printf` o `formatted` para que el dinero se vea con
  separador de miles.
starter: |
  public class Main {
      public static void main(String[] args) {
          // Declara tus variables aquí

      }
  }
expectedOutput: |
  Producto: Cuaderno
  Cantidad: 3
  Precio unitario: $4,500.00
  Subtotal: $13,500.00
  IVA (19%): $2,565.00
  Total: $16,065.00
hints:
  - "El subtotal es cantidad * precioUnitario."
  - "final double IVA = 0.19; y luego ivaCalculado = subtotal * IVA."
  - "System.out.printf(\"Total: $%,.2f%n\", total);"
rubric: |
  Verifica: variables con tipos adecuados (int para cantidad, double o long para dinero; acepta ambos), nombres
  descriptivos en camelCase, IVA como constante final en MAYÚSCULAS, cálculos correctos (subtotal 13500, IVA 2565,
  total 16065) y salida legible. Bonus si menciona o usa BigDecimal/centavos, pero no lo exijas. Penaliza nombres
  de una letra o números mágicos repetidos sin constante.
```
