---
slug: dobles-de-prueba-mockito
title: "Dobles de prueba con Mockito"
summary: "Reemplazar correos, pagos y bases de datos durante las pruebas, y saber cuándo un mock estorba."
minutes: 45
---
# Actores de reemplazo

En el cine, un doble hace la escena peligrosa. En las pruebas, un **doble** reemplaza lo que no quieres usar de verdad: el banco, el correo, la base de datos.

Ya hiciste dobles a mano, como `AvisosEnMemoria`. Hay varios tipos:

| Tipo | Qué hace | Ejemplo |
|---|---|---|
| **Stub** | Responde lo que le digas | "El saldo es 50.000" |
| **Mock** | Permite comprobar que lo llamaron | ¿Se envió el correo? |
| **Fake** | Versión simple que sí funciona | Un repositorio con un `Map` |

**Mockito** crea stubs y mocks sin que escribas la clase.

## Prepararlo

En el `pom.xml`, junto a JUnit:

```xml
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <version>5.25.0</version>
    <scope>test</scope>
</dependency>
```

> Al ejecutar puede aparecer un aviso como *Mockito is currently self-attaching*. Es informativo y no afecta tus pruebas.

## Un caso completo

```java
interface Pasarela { boolean cobrar(String cliente, int monto); }
interface Avisos { void avisar(String cliente, String mensaje); }

class ServicioCompras {
    private final Pasarela pasarela;
    private final Avisos avisos;

    ServicioCompras(Pasarela pasarela, Avisos avisos) {
        this.pasarela = pasarela;
        this.avisos = avisos;
    }

    boolean comprar(String cliente, int monto) {
        if (!pasarela.cobrar(cliente, monto)) {
            return false;
        }
        avisos.avisar(cliente, "Compra por $" + monto);
        return true;
    }
}
```

```java
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServicioComprasTest {

    @Mock Pasarela pasarela;
    @Mock Avisos avisos;
    @InjectMocks ServicioCompras servicio;      // recibe los dos de arriba

    @Test
    void avisaCuandoElCobroFunciona() {
        when(pasarela.cobrar("Ana", 50_000)).thenReturn(true);

        assertTrue(servicio.comprar("Ana", 50_000));

        verify(avisos).avisar("Ana", "Compra por $50000");
    }

    @Test
    void noAvisaSiElCobroFalla() {
        when(pasarela.cobrar("Ana", 50_000)).thenReturn(false);

        assertFalse(servicio.comprar("Ana", 50_000));

        verify(avisos, never()).avisar(any(), any());
    }
}
```

- `when(...).thenReturn(...)`: define qué responde. También existe `thenThrow` para simular una caída, algo muy difícil de provocar con el servicio real.
- `verify(...)`: falla si esa llamada no ocurrió.
- `never()` y `times(2)`: cuántas veces.
- `any()`: cualquier valor. Si usas `any()` en un parámetro, los demás también deben ser comparadores: `avisar(eq("Ana"), any())`.

Un mock sin instrucciones devuelve `false`, `0`, `null` o una lista vacía, según el tipo.

## Cuándo un mock estorba

```java
// ❌ Todo es falso: esta prueba solo comprueba a Mockito
when(calculadora.sumar(2, 3)).thenReturn(5);
assertEquals(5, calculadora.sumar(2, 3));
```

- **No uses mocks para tus records ni tus cálculos.** Usa los de verdad.
- **No compruebes cada llamada.** Verifica solo los efectos que le importan al negocio: que se cobró una vez o que no se envió el correo.
- **Si necesitas seis mocks**, el problema es la clase: tiene demasiadas responsabilidades.
- **Un fake suele ser más claro** cuando hay que guardar y luego consultar.

La regla práctica: reemplaza lo que cruza la **frontera** de tu programa, y deja todo lo demás real.

```quiz
id: quiz-mockito
title: "Dobles de prueba"
questions:
  - prompt: "Quieres comprobar que no se envía correo cuando el pago falla. ¿Qué usas?"
    options: ["when(correo.enviar(any())).thenReturn(false)", "verify(correo, never()).enviar(any())", "assertNull(correo)", "Una espera de unos segundos y luego revisar la bandeja de entrada"]
    answer: 1
    explanation: "never() falla si la llamada ocurrió. when solo define respuestas y no comprueba nada."
  - prompt: "¿Cuál de estas piezas NO deberías reemplazar con un mock?"
    options: ["La pasarela de pagos", "El servicio de mensajes de texto", "El reloj del sistema", "Un record Dinero con sus operaciones"]
    answer: 3
    explanation: "Es rápido, predecible y sin efectos. Usar el real hace la prueba más simple y más confiable."
  - prompt: "Una prueba necesita siete mocks para crear el objeto. ¿Qué te está diciendo?"
    options: ["Que la clase tiene demasiadas dependencias", "Que hace falta una versión más nueva de Mockito", "Que conviene probarla a mano en vez de automatizar", "Que las dependencias deberían ser static"]
    answer: 0
    explanation: "Las pruebas difíciles son un detector de mal diseño. Probablemente hace varias cosas."
  - prompt: "¿Qué devuelve un método int de un mock al que no le diste instrucciones?"
    options: ["Lanza una excepción", "Un número al azar", "0", "null"]
    answer: 2
    explanation: "Mockito devuelve el valor por defecto del tipo. Conviene saberlo, porque puede ocultar un when olvidado."
```

```salida
id: salida-mockito
title: "Recordatorios sin molestar a nadie"
points: 30
prompt: |
  ¿Recuerdas la app de citas que les escribía a pacientes reales al probarla? Constrúyela bien, con Maven, JUnit y Mockito:

  - `record Cita(String telefono, LocalDateTime hora)`.
  - `interface Agenda { List<Cita> entre(LocalDateTime desde, LocalDateTime hasta); }`
  - `interface Mensajero { void enviar(String telefono, String texto); }`
  - `Recordatorios` recibe ambas y tiene `int enviarPendientes(LocalDateTime ahora)`: busca las citas de las próximas 24 horas, envía un
    mensaje a cada una y devuelve cuántos **logró** enviar. Si un envío lanza una excepción, **sigue con los demás**.

  Escribe al menos **cuatro pruebas**: con dos citas, sin citas, que consulta exactamente las 24 horas siguientes, y que un envío fallido
  no detiene a los otros.

  Pega la salida de las pruebas y, en el código, `Recordatorios` y `RecordatoriosTest`.
steps:
  - "Agrega Mockito al pom.xml y recarga Maven"
  - "Escribe la primera prueba antes del código, al estilo TDD"
  - "Usa doThrow(...).when(mensajero).enviar(...) para simular el fallo"
  - "Ejecuta todas las pruebas y copia la salida"
rubric: |
  Salida con cuatro o más pruebas en verde. Código: dependencias por constructor; ahora llega como parámetro; try/catch dentro del ciclo
  que cuenta solo los exitosos. Pruebas: when sobre Agenda; verify de los envíos; verify(agenda).entre(ahora, ahora.plusHours(24)) o
  equivalente; doThrow para una cita y verificación de que la otra sí recibió. Cita debe ser real, no un mock. 70+ si tres pruebas están
  bien, incluida la del fallo. Comenta si atrapar RuntimeException sin registrarla esconde el problema.
```
