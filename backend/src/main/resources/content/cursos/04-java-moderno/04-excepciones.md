---
slug: excepciones
title: "Excepciones: cuando algo sale mal"
summary: "Leer un error, decidir quién lo maneja y no esconder los problemas debajo del tapete."
minutes: 40
---
# Los errores son parte del programa

El archivo no existe, el usuario escribió "doce", se cayó internet. Un programa profesional no es el que nunca falla: es el que **falla de forma clara y controlada**.

Ya sabes lanzar una excepción con `throw`. Ahora veremos el resto de la historia.

## Leer un *stack trace*

```text
Exception in thread "main" java.lang.NumberFormatException: For input string: "doce"
    at java.base/java.lang.Integer.parseInt(Integer.java:652)
    at tienda.Lector.leerCantidad(Lector.java:18)
    at tienda.Main.main(Main.java:9)
```

1. La **primera línea** dice qué pasó y con qué dato.
2. Baja hasta la primera línea que sea **de tu código**: `Lector.java:18`. Ahí empieza la investigación.
3. Si hay un `Caused by:`, mira el último: es la causa original.

Leer esto con calma antes de buscar en internet te pone por delante de mucha gente.

## Atrapar solo lo que sabes manejar

```java
static int leerCantidad(String texto) {
    try {
        return Integer.parseInt(texto.strip());
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("La cantidad debe ser un número: " + texto, e);
    }
}
```

Atrapamos **una excepción específica** y lanzamos otra que se entiende en el negocio. El segundo parámetro, `e`, conserva la causa original para quien investigue.

`finally` se ejecuta siempre, haya error o no:

```java
try {
    procesar();
} finally {
    System.out.println("Esto se imprime pase lo que pase");
}
```

## Dos familias

```mermaid
flowchart TD
    T[Throwable] --> E["Error<br/>problema de la máquina:<br/>no lo atrapes"]
    T --> X[Exception]
    X --> C["Comprobadas<br/>IOException, SQLException"]
    X --> R["RuntimeException<br/>no comprobadas"]
    R --> R1["NullPointerException<br/>IllegalArgumentException"]
```

- **Comprobadas** (*checked*): el compilador te obliga a atraparlas con `try/catch` o a declararlas con `throws`. Suelen venir del mundo exterior, como archivos y redes.
- **No comprobadas** (*unchecked*): heredan de `RuntimeException`. Casi siempre son un error de programación o un dato inválido.

```java
static String leer(Path ruta) throws IOException {   // "yo no lo manejo, que decida quien me llama"
    return Files.readString(ruta);
}
```

En aplicaciones modernas, y en Spring, casi todas las excepciones propias son **no comprobadas**.

## Tus propias excepciones

```java
class SaldoInsuficienteException extends RuntimeException {
    private final int faltante;

    SaldoInsuficienteException(int faltante) {
        super("Faltan $" + faltante);
        this.faltante = faltante;
    }

    int getFaltante() { return faltante; }
}
```

Vale la pena crear una cuando alguien va a **reaccionar distinto** a ese error, por ejemplo ofreciendo recargar el faltante. Si no, `IllegalStateException` con un buen mensaje es suficiente.

## Cerrar lo que abres: *try-with-resources*

Un archivo o una conexión que no se cierra se acumula hasta tumbar el sistema. Declara el recurso en los paréntesis del `try` y Java lo cierra solo, **incluso si hay un error**:

```java
try (BufferedReader lector = Files.newBufferedReader(ruta)) {
    System.out.println(lector.readLine());
}   // aquí se cierra, siempre
```

Funciona con todo lo que implemente `AutoCloseable`.

## Lo que no debes hacer

```java
// ❌ El pecado capital: el error desaparece y nadie se entera
try {
    guardarPedido(pedido);
} catch (Exception e) {
}

// ❌ Atrapar todo "por si acaso": también esconde tus propios errores
catch (Exception e) { System.out.println("Error"); }

// ❌ Usar excepciones para lo que es un if
try { usuario.getNombre(); } catch (NullPointerException e) { ... }
```

**¿Dónde se atrapan entonces?** Donde puedas hacer algo útil: reintentar, usar un valor alternativo o avisarle al usuario. Si no puedes, déjala subir. Normalmente hay un lugar central, cerca de la entrada del programa, que las recibe y las registra.

> 🔐 **Seguridad:** al usuario muéstrale un mensaje amable, y deja el detalle técnico en los registros internos. Un *stack trace* en pantalla le cuenta a un atacante qué librerías usas y cómo está organizado tu sistema. Y nunca registres contraseñas ni números de tarjeta.

```quiz
id: quiz-excepciones
title: "Manejo de errores"
questions:
  - prompt: "¿Qué problema tiene un catch vacío?"
    options: ["Hace que el programa sea notablemente más lento al ejecutarse", "No compila en las versiones recientes de Java", "Obliga a usar finally", "El error ocurre y nadie se entera"]
    answer: 3
    explanation: "El programa sigue como si nada, con datos incompletos. Es de los errores más difíciles de rastrear."
  - prompt: "En un stack trace largo, ¿por dónde empiezas a investigar?"
    options: ["Por la primera línea que pertenece a tu propio código", "Por la línea más larga, que tiene más información", "Por la última línea, donde siempre está el método main", "Por la clase de Java que aparece de primera en la lista"]
    answer: 0
    explanation: "Las líneas de la librería casi nunca son las culpables: les llegó un dato malo desde tu código."
  - prompt: "¿Qué garantiza try (var lector = abrir()) { ... }?"
    options: ["Que abrir() nunca lance una excepción", "Que el archivo se lea completo", "Que el recurso se cierre aunque haya un error", "Que se reintente si algo falla"]
    answer: 2
    explanation: "Llama a close() al salir del bloque, por el camino normal o por una excepción."
  - prompt: "Tu método no puede hacer nada útil con una excepción. ¿Qué haces?"
    options: ["La atrapo e imprimo un mensaje de error genérico en la consola", "La dejo subir a quien sí pueda decidir", "La atrapo y devuelvo null", "La atrapo y termino el programa"]
    answer: 1
    explanation: "Atrapar sin poder resolver solo esconde el problema o lo traslada disfrazado de null."
```

```codigo
id: codigo-importador
title: "Importar sin rendirse al primer error"
points: 25
language: java
prompt: |
  Recibes líneas con el formato `producto;cantidad` y algunas vienen mal. El programa debe procesar las buenas y reportar las malas,
  **sin detenerse**.

  1. Crea `LineaInvalidaException`, no comprobada, que guarde el **número de línea** y cuyo mensaje sea `Línea N: motivo`.
  2. `leer(String texto, int numero)` devuelve un `Pedido` o lanza la excepción con uno de estos motivos: `faltan datos` (no son
     exactamente dos partes), `la cantidad no es un número` o `la cantidad debe ser positiva`.
  3. En `main`, recorre las líneas, suma las cantidades buenas e imprime los errores.
starter: |
  import java.util.*;

  record Pedido(String producto, int cantidad) {}

  // LineaInvalidaException aquí

  public class Main {
      static Pedido leer(String texto, int numero) {
          return null;   // cámbialo
      }

      public static void main(String[] args) {
          List<String> lineas = List.of("café;3", "panela", "arroz;doce", "leche;-2", "pan; 5 ");
          // Tu código aquí
      }
  }
expectedOutput: |
  Línea 2: faltan datos
  Línea 3: la cantidad no es un número
  Línea 4: la cantidad debe ser positiva
  Unidades: 8 en 2 pedidos
hints:
  - "texto.split(\";\") devuelve un arreglo: revisa su length antes de usarlo."
  - "El try/catch va dentro del ciclo. Si lo pones por fuera, el primer error lo termina."
  - "\" 5 \" tiene espacios: usa strip() antes de convertir."
rubric: |
  La salida debe coincidir. Verifica: excepción propia que extiende RuntimeException, con el número de línea como atributo; leer valida
  la cantidad de partes antes de usar el índice; atrapa solo NumberFormatException y conserva la causa; el try/catch dentro del ciclo
  y solo de LineaInvalidaException. Penaliza catch (Exception e), devolver null o imprimir dentro de leer.
```

```caso
id: caso-error-silencioso
title: "El pedido fantasma"
points: 20
minWords: 80
prompt: |
  Una tienda recibe quejas: "Me cobraron, pero mi pedido no aparece". Encuentras esto:

  ```java
  void comprar(Pedido pedido) {
      pagos.cobrar(pedido.total());
      try {
          repositorio.guardar(pedido);
      } catch (Exception e) {
          System.out.println("error");
      }
      correo.enviar(pedido.email(), "¡Gracias por tu compra!");
  }
  ```

  1. Cuenta paso a paso qué vive un cliente cuando la base de datos falla.
  2. Señala **al menos tres** problemas del código.
  3. ¿Cómo lo cambiarías? Piensa en el orden de los pasos, en qué hacer si algo falla a mitad de camino y en qué necesita saber
     el equipo para investigar.
rubric: |
  Evalúa: (1) relato correcto: se cobra, no se guarda, el error se esconde y el cliente recibe correo de éxito; (2) tres problemas
  entre: catch genérico, error escondido, mensaje sin detalle ni causa, se cobra antes de guardar, se confirma sin verificar, sin forma
  de devolver el dinero; (3) propuesta coherente, por ejemplo guardar el pedido como PENDIENTE, cobrar, marcar PAGADO y confirmar
  después; dejar subir el error; devolver el cobro si falla; registrar con id del pedido y sin datos de tarjeta. 70+ con (1), dos
  problemas bien explicados y una propuesta sensata.
```
