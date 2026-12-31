---
slug: buenas-pruebas
title: "Pruebas que sí encuentran errores"
summary: "Escoger casos con criterio, probar comportamiento y no detalles, y el ciclo de TDD."
minutes: 40
---
# No es cuántas, es cuáles

Mil pruebas del caso fácil valen menos que tres en los lugares donde se rompen las cosas. ¿Dónde se rompen? Casi siempre en los **bordes**.

> "Envío gratis para compras desde 80.000. Máximo 20 kg por paquete."

| Grupo | Casos que vale la pena probar |
|---|---|
| Justo en el borde | 80.000, 79.999, 20 kg, 21 kg |
| Lo normal | Uno de cada lado: 50.000 y 120.000 |
| Lo vacío | Un carrito sin productos |
| Lo inválido | Peso negativo |

No hace falta probar 81.000, 82.000 y 83.000: son el mismo caso. A esto se le llama **partición en clases equivalentes** con **valores límite**, y es la técnica más rentable que existe.

## Muchos casos, una sola prueba

JUnit tiene pruebas **parametrizadas** para no copiar y pegar:

```java
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ParameterizedTest
@CsvSource({
        "79999, 9000",
        "80000, 0",
        "120000, 0"
})
void calculaElEnvioSegunElTotal(int total, int esperado) {
    assertEquals(esperado, Envio.costo(total));
}
```

Cada fila es una prueba independiente, y la tabla sirve como documentación de la regla.

## Prueba lo que hace, no cómo lo hace

```java
// ❌ Atada a los detalles: si cambias la lista por un mapa, falla sin que nada esté mal
assertEquals(ArrayList.class, carrito.getLineasInternas().getClass());

// ✅ Comportamiento visible
assertEquals(58_000, carrito.total());
```

Una buena prueba **sobrevive a una refactorización**. Si al reorganizar el código por dentro se rompen 40 pruebas, estaban mirando donde no debían. Por lo mismo, no se prueban los métodos `private`: se prueban a través de los públicos.

## Qué hace buena a una prueba

- **Rápida.** Si tardan minutos, nadie las ejecuta.
- **Independiente.** Pasa sola, acompañada y en cualquier orden.
- **Repetible.** Nada de `LocalDate.now()`, números al azar ni internet.
- **Clara.** Se entiende qué regla cuida sin leer otra cosa.

Una prueba que a veces pasa y a veces no es peor que ninguna, porque enseña al equipo a ignorar los fallos.

## La pirámide

```mermaid
flowchart TD
    E["Pocas: de punta a punta<br/>como un usuario, lentas"] --> I["Algunas: de integración<br/>con base de datos real"]
    I --> U["Muchas: unitarias<br/>reglas del negocio, milisegundos"]
```

## La cobertura engaña

La **cobertura** dice qué porcentaje del código se ejecutó durante las pruebas. Un 30 % indica que falta mucho. Pero un 100 % **no** indica que esté bien: una prueba sin `assert` da cobertura y no comprueba nada.

## TDD: la prueba primero

En el **desarrollo guiado por pruebas** el orden se invierte:

1. 🔴 **Rojo:** escribe una prueba que falle, porque el código aún no existe.
2. 🟢 **Verde:** escribe lo **mínimo** para que pase.
3. 🔵 **Refactoriza:** mejora el código con la prueba cuidándote la espalda.

Y repites, con la siguiente regla. Te obliga a pensar **qué** quieres antes del cómo, y nunca escribes de más. No todo el mundo trabaja así siempre, pero practicarlo te cambia la forma de diseñar.

También sirve para corregir errores: **primero escribe la prueba que lo reproduce**, mírala fallar y luego arregla. Ese error no vuelve.

```quiz
id: quiz-buenas-pruebas
title: "Criterio para probar"
questions:
  - prompt: "Regla: mayores de 60 años pagan la mitad. ¿Qué edades encuentran más errores?"
    options: ["60 y 61", "25, 30, 35, 40 y 45", "70, 80 y 90", "61, 62, 63 y 64"]
    answer: 0
    explanation: "El error típico es confundir > con >=, y solo se nota en el borde."
  - prompt: "Refactorizaste sin cambiar el comportamiento y fallaron 30 pruebas. ¿Qué sugiere?"
    options: ["Que las refactorizaciones siempre cambian el comportamiento", "Que hay que borrar esas pruebas y confiar en la revisión", "Que faltaba llegar al 100 % de cobertura antes de empezar", "Que las pruebas dependían de detalles internos"]
    answer: 3
    explanation: "Si el resultado visible no cambió, no deberían enterarse."
  - prompt: "Un proyecto tiene 100 % de cobertura. ¿Qué puedes asegurar?"
    options: ["Que no tiene errores en las reglas del negocio", "Que todos los casos límite fueron comprobados", "Que cada línea se ejecutó al menos una vez", "Que las pruebas están bien escritas"]
    answer: 2
    explanation: "Ejecutar no es comprobar. La cobertura sirve para ver qué falta, no para garantizar calidad."
  - prompt: "Reportan un error en producción. Según lo visto, ¿cuál es el primer paso?"
    options: ["Corregir el código y luego escribir pruebas si hay tiempo", "Escribir una prueba que falle por ese error", "Revertir todos los cambios de la última semana", "Aumentar la cobertura general del proyecto"]
    answer: 1
    explanation: "Demuestra que entendiste el problema, confirma el arreglo y evita que regrese."
```

```codigo
id: codigo-caza-errores
title: "Caza el error con pruebas"
points: 25
language: java
prompt: |
  `tarifa` calcula el precio de una boleta de cine y tiene **dos errores**. Las reglas son:

  - Precio normal: 16000.
  - Menores de 12 años y personas **desde** 60 años pagan 9000.
  - Los miércoles hay 50 % de descuento sobre lo que corresponda pagar.
  - Una edad negativa lanza `IllegalArgumentException`.

  1. Completa las verificaciones que faltan en `main`, con los bordes de cada regla.
  2. Usa las que fallen para encontrar los errores y corrige `tarifa`.

  La salida esperada es la de la versión corregida, con las pruebas en este orden.
starter: |
  public class Main {
      static int tarifa(int edad, boolean miercoles) {
          int precio = 16000;
          if (edad <= 12 || edad >= 60) {
              precio = 9000;
          }
          if (miercoles) {
              precio = 8000;
          }
          return precio;
      }

      static void verificar(String regla, int esperado, int obtenido) {
          System.out.println((esperado == obtenido ? "PASA  " : "FALLA ") + regla
                  + (esperado == obtenido ? "" : ": esperaba " + esperado + " y obtuvo " + obtenido));
      }

      public static void main(String[] args) {
          verificar("adulto paga completo", 16000, tarifa(30, false));
          // 11 años paga reducido
          // 12 años paga completo
          // 59 años paga completo
          // 60 años paga reducido
          // adulto en miércoles
          // niño en miércoles
          // edad negativa
      }
  }
expectedOutput: |
  PASA  adulto paga completo
  PASA  11 años paga reducido
  PASA  12 años paga completo
  PASA  59 años paga completo
  PASA  60 años paga reducido
  PASA  adulto en miércoles
  PASA  niño en miércoles
  PASA  edad negativa
hints:
  - "Escribe todas las pruebas antes de arreglar nada y mira cuáles fallan."
  - "Para la excepción usa try/catch y pasa 1 o 0 a verificar según se haya lanzado o no."
rubric: |
  Todas deben pasar, con los nombres indicados. Errores a corregir: <= 12 debe ser < 12, y el miércoles debe ser la mitad del precio que
  corresponda (niño: 4500), no 8000 fijo. También faltaba validar la edad negativa. Verifica que las pruebas comparan contra valores
  escritos a mano y no recalculan la fórmula, y que la de la excepción falla de verdad si no se lanza. Valora constantes con nombre.
  Penaliza cambiar los valores esperados para que pasen.
```
