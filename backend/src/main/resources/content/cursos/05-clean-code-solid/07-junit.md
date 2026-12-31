---
slug: primeras-pruebas-junit
title: "Tus primeras pruebas con JUnit"
summary: "Crear un proyecto con Maven, escribir pruebas automáticas y leer lo que te dicen cuando fallan."
minutes: 50
---
# De `verificar(...)` a una herramienta real

Ya escribiste pruebas: el método `verificar` de la billetera era eso. **JUnit** es la herramienta estándar en Java para lo mismo, con mejores mensajes, integración con el editor y ejecución automática.

¿Por qué automatizar? Probar a mano una vez es rápido. Probar a mano **todo**, cada vez que cambias algo, es imposible. Una buena batería de pruebas te contesta en segundos la pregunta que da miedo: *"¿dañé algo?"*.

## Un proyecto con Maven

**Maven** descarga las librerías que necesitas y organiza el proyecto. En IntelliJ: **New Project**, elige **Java**, y en *Build system* marca **Maven**.

```text
parqueadero/
├── pom.xml                      # qué librerías usa el proyecto
└── src/
    ├── main/java/               # tu código
    └── test/java/               # tus pruebas
```

En `pom.xml`, agrega JUnit antes de `</project>`:

```xml
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>6.1.3</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

`scope test` significa que la librería solo existe para las pruebas y no viaja en tu programa. Después de editar, pulsa el botón de **recargar Maven** que aparece en la esquina.

> 🔐 Cada librería que agregas es código de otras personas dentro de tu programa. Usa las conocidas, en versiones recientes, y copia bien el nombre: hay paquetes maliciosos con nombres casi iguales a los famosos.

## La primera prueba

El código, en `src/main/java/Descuento.java`:

```java
public class Descuento {
    /** 10 % para compras desde 100.000. */
    public static int aplicar(int total) {
        if (total < 0) {
            throw new IllegalArgumentException("El total no puede ser negativo");
        }
        return total >= 100_000 ? total - total / 10 : total;
    }
}
```

La prueba, en `src/test/java/DescuentoTest.java`:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DescuentoTest {

    @Test
    void noDescuentaEnComprasPequenas() {
        assertEquals(50_000, Descuento.aplicar(50_000));
    }

    @Test
    void descuentaDiezPorCientoDesdeCienMil() {
        assertEquals(90_000, Descuento.aplicar(100_000));
    }

    @Test
    void rechazaTotalesNegativos() {
        assertThrows(IllegalArgumentException.class, () -> Descuento.aplicar(-1));
    }
}
```

- `@Test` marca un método como prueba.
- `assertEquals(esperado, obtenido)`: **primero lo que esperas**. Si los inviertes, el mensaje de error te confunde.
- `assertThrows` comprueba que se lance la excepción. Recibe una lambda para poder ejecutarla dentro.
- También tienes `assertTrue`, `assertFalse` y `assertNull`.

Pulsa el triángulo verde junto a la clase para ejecutarlas. En la terminal, con Maven instalado, es `mvn test`.

## Leer un fallo

Cambia `>=` por `>` en `Descuento` y ejecuta de nuevo:

```text
org.opentest4j.AssertionFailedError: expected: <90000> but was: <100000>
    at DescuentoTest.descuentaDiezPorCientoDesdeCienMil(DescuentoTest.java:17)
```

Dice qué esperaba, qué obtuvo y dónde. El **nombre de la prueba** te cuenta la regla que se rompió. Por eso `descuentaDiezPorCientoDesdeCienMil` es mucho mejor nombre que `test2`.

## Preparar, actuar, comprobar

Las pruebas se leen mejor en tres partes, conocidas como **AAA** (*Arrange, Act, Assert*):

```java
@Test
void unRetiroBajaElSaldo() {
    Cuenta cuenta = new Cuenta(100_000);     // preparar

    cuenta.retirar(30_000);                  // actuar

    assertEquals(70_000, cuenta.saldo());    // comprobar
}
```

JUnit crea un objeto nuevo de la clase de prueba **para cada método**, así que no se afectan entre sí. Lo que se repite en todas puede ir en un método con `@BeforeEach`.

```quiz
id: quiz-junit
title: "JUnit"
questions:
  - prompt: "¿Cuál es el orden correcto en assertEquals?"
    options: ["Primero el valor obtenido y luego el esperado", "El orden no importa, porque solo compara igualdad", "Primero el esperado y luego el obtenido", "Primero el mensaje y luego los dos valores"]
    answer: 2
    explanation: "La comparación funciona igual, pero el mensaje de error diría lo contrario de lo que pasó."
  - prompt: "¿Qué significa scope test en una dependencia de Maven?"
    options: ["Que la librería solo está disponible para las pruebas", "Que la librería está en versión de prueba", "Que Maven verifica la librería antes de descargarla", "Que solo se descarga cuando una prueba falla"]
    answer: 0
    explanation: "No se incluye en el programa final, que no la necesita."
  - prompt: "¿Cuál es el mejor nombre para una prueba?"
    options: ["testRetirar2", "pruebaDeLaClaseCuentaYSuMetodoRetirar", "debeFuncionar", "rechazaRetirosMayoresAlSaldo"]
    answer: 3
    explanation: "Cuando falle, el nombre te dirá qué regla se rompió sin abrir el código."
  - prompt: "¿Por qué assertThrows recibe () -> metodo() y no metodo() directamente?"
    options: ["Porque las lambdas se ejecutan más rápido que las llamadas normales", "Para ejecutar el código adentro y atrapar la excepción", "Porque el método que se prueba debe ser static", "Para que la excepción se imprima en la consola"]
    answer: 1
    explanation: "Si lo llamaras directamente, la excepción saltaría antes de que assertThrows pudiera observarla."
```

```salida
id: salida-junit
title: "Prueba y rompe"
points: 25
prompt: |
  1. Crea el proyecto Maven con JUnit, `Descuento` y las tres pruebas de la lección. Ejecútalas.
  2. Agrega **dos pruebas más**: una para `99_999` y otra para `0`.
  3. Rompe el código cambiando `>=` por `>`, ejecuta y copia el fallo.
  4. Arréglalo y ejecuta por última vez.

  Pega las **tres salidas**: la primera ejecución, el fallo y la última, con las cinco pruebas en verde. En el código, pega `DescuentoTest`.
steps:
  - "Crea el proyecto en IntelliJ con Build system: Maven"
  - "Agrega la dependencia y recarga Maven"
  - "Escribe las pruebas y ejecútalas"
  - "Provoca el fallo, léelo y corrígelo"
rubric: |
  Debe verse: ejecución inicial en verde; un fallo real con expected: <90000> but was: <100000>; ejecución final con 5 pruebas en verde
  (acepta el árbol de IntelliJ copiado como texto o el resumen de mvn test). En DescuentoTest: 99_999 da 99999, 0 da 0, esperado de
  primero, nombres que describen la regla. 70+ si hay fallo y arreglo reales. Si no logró configurar Maven, da pistas concretas según el
  error que pegue.
```
