---
slug: funciones-pequenas
title: "Funciones pequeñas y claras"
summary: "Una tarea por método, salidas tempranas y parámetros que no confunden."
minutes: 35
---
# Un método, una tarea

Un método largo es como una receta sin pasos: técnicamente está todo, pero nadie la quiere seguir. La regla es sencilla: **un método debe hacer una sola cosa, y su nombre debe decir cuál**.

```java
void procesarPedido(Pedido pedido) {
    validar(pedido);
    int total = calcularTotal(pedido);
    cobrar(pedido, total);
    notificar(pedido);
}
```

Este método casi no hace nada por sí mismo: **cuenta la historia**. Quien quiera el detalle del cobro entra a `cobrar`, y los demás siguen de largo.

¿Qué tan corto? No hay un número mágico. Dos señales de que hay que dividir: necesitas comentarios para separar secciones (`// validar`, `// calcular`), o no cabe en la pantalla.

## Un solo nivel de detalle

```java
// ❌ Mezcla una idea del negocio con detalles de texto
void enviarFactura(Factura factura) {
    calcularImpuestos(factura);
    String asunto = "Factura " + "0".repeat(6 - texto.length()) + texto;
    ...
}
```

Al leer pasas de "calcular impuestos" a "rellenar con ceros". Saca el detalle a un método `asuntoDe(factura)`.

## Sal temprano

Las condiciones anidadas obligan a recordar todos los `if` abiertos. Las **cláusulas de guarda** resuelven primero los casos especiales:

```java
// ❌ La flecha de la muerte
String estado(Pedido pedido) {
    if (pedido != null) {
        if (pedido.pagado()) {
            if (pedido.hayInventario()) {
                return "Despachar";
            } else {
                return "Esperar inventario";
            }
        } else {
            return "Cobrar";
        }
    } else {
        return "Pedido inválido";
    }
}

// ✅ Cada regla en su línea
String estado(Pedido pedido) {
    if (pedido == null) return "Pedido inválido";
    if (!pedido.pagado()) return "Cobrar";
    if (!pedido.hayInventario()) return "Esperar inventario";
    return "Despachar";
}
```

## Los parámetros

- **Pocos.** Con más de tres, piensa si hay un `record` escondido, como `Direccion`.
- **Sin booleanos misteriosos.** ¿Qué significa `crearReporte(ventas, true, false)`? Mejor dos métodos con nombre, o un `enum`.
- **Sin modificar lo que recibes**, salvo que el nombre lo diga. Devuelve un valor nuevo.

## Preguntar o actuar, pero no las dos

Un método o **responde algo** o **cambia algo**:

```java
if (agregarSiNoExiste(cliente)) { ... }    // 🤔 ¿true es "lo agregué" o "ya existía"?

if (!existe(cliente)) {                    // ✅ sin ambigüedad
    agregar(cliente);
}
```

Esta separación evita sorpresas: puedes llamar a un método que pregunta las veces que quieras, sin efectos.

## Funciones puras

Una función **pura** solo depende de sus parámetros y no cambia nada afuera. Con la misma entrada da siempre la misma salida.

```java
// ❌ Depende del reloj: hoy pasa la prueba y mañana no
boolean estaVencida() { return fecha.isBefore(LocalDate.now()); }

// ✅ Pura
boolean estaVencida(LocalDate hoy) { return fecha.isBefore(hoy); }
```

Son las más fáciles de entender, probar y reutilizar. Un buen diseño pone las **reglas del negocio** en funciones puras y deja los efectos (leer, guardar, enviar) en los bordes.

```mermaid
flowchart LR
    A[Leer datos] --> B["Decidir<br/>funciones puras"] --> C[Guardar o enviar]
```

```quiz
id: quiz-funciones
title: "Funciones"
questions:
  - prompt: "¿Cuál es la señal más clara de que un método hace demasiado?"
    options: ["Tiene un ciclo for con una condición adentro", "Devuelve un valor en lugar de imprimirlo", "Necesita comentarios que separan sus secciones", "Lo llaman desde más de un lugar del programa"]
    answer: 2
    explanation: "Cada sección comentada está pidiendo ser un método con ese nombre. Que lo llamen de varios lugares es bueno."
  - prompt: "enviar(mensaje, true). ¿Cómo lo mejoras?"
    options: ["Con dos métodos: enviarUrgente y enviarNormal", "Con un comentario al lado de cada llamada", "Cambiando true por 1, que ocupa menos", "Poniendo el boolean como primer parámetro del método"]
    answer: 0
    explanation: "Quien lee la llamada entiende sin abrir la definición. Un enum Prioridad también sería buena opción."
  - prompt: "¿Qué ganas con las cláusulas de guarda?"
    options: ["Que el método se ejecute en menos tiempo que con condiciones anidadas", "Que ya no necesites validar los datos que llegan", "Que el método tenga un solo return al final", "Que el caso principal quede sin anidar"]
    answer: 3
    explanation: "Los casos especiales salen primero y el camino normal se lee de corrido."
  - prompt: "¿Cuál de estos métodos es una función pura?"
    options: ["Uno que guarda el pedido y devuelve su número", "Uno que calcula el IVA del monto que recibe", "Uno que devuelve la hora actual", "Uno que suma en un atributo static"]
    answer: 1
    explanation: "Depende solo del parámetro y no cambia nada. Los demás tocan una base, el reloj o un dato global."
```

```codigo
id: codigo-guardas
title: "Desarma la flecha"
points: 20
language: java
prompt: |
  `evaluar` decide si se aprueba un crédito. Reescríbelo con cláusulas de guarda, constantes y métodos pequeños, **sin cambiar ninguna
  respuesta**. Ojo con el orden de las reglas.
starter: |
  record Solicitud(String nombre, int edad, int ingresos, int cuota, boolean reportado) {}

  public class Main {
      static String evaluar(Solicitud s) {
          String r;
          if (s.edad() >= 18) {
              if (!s.reportado()) {
                  if (s.ingresos() > 0) {
                      if (s.cuota() * 100 / s.ingresos() <= 30) {
                          r = "Aprobado";
                      } else {
                          if (s.cuota() * 100 / s.ingresos() <= 40) {
                              r = "Requiere codeudor";
                          } else {
                              r = "Rechazado: cuota muy alta";
                          }
                      }
                  } else {
                      r = "Rechazado: sin ingresos";
                  }
              } else {
                  r = "Rechazado: reporte negativo";
              }
          } else {
              r = "Rechazado: menor de edad";
          }
          return r;
      }

      public static void main(String[] args) {
          Solicitud[] solicitudes = {
                  new Solicitud("Ana", 25, 2000000, 500000, false),
                  new Solicitud("Luis", 40, 2000000, 760000, false),
                  new Solicitud("Marta", 33, 2000000, 1200000, false),
                  new Solicitud("Pedro", 17, 0, 100000, true),
                  new Solicitud("Sara", 29, 0, 100000, false),
                  new Solicitud("Iván", 51, 3000000, 300000, true)};
          for (Solicitud s : solicitudes) {
              System.out.println(s.nombre() + ": " + evaluar(s));
          }
      }
  }
expectedOutput: |
  Ana: Aprobado
  Luis: Requiere codeudor
  Marta: Rechazado: cuota muy alta
  Pedro: Rechazado: menor de edad
  Sara: Rechazado: sin ingresos
  Iván: Rechazado: reporte negativo
hints:
  - "Empieza por el if de afuera: su else es la primera guarda."
  - "El porcentaje se calcula dos veces. Dale nombre y un solo lugar. ¿Debe ir antes o después de revisar los ingresos?"
rubric: |
  La salida debe ser idéntica. Verifica: guardas en el orden original (edad, reporte, ingresos); el porcentaje calculado una vez y
  después de validar ingresos, para no dividir entre cero; constantes para 18, 30 y 40; sin else anidados; nombres claros. Valora un
  método en Solicitud como porcentajeDeCuota(). Penaliza si cambió el orden de las reglas.
```
