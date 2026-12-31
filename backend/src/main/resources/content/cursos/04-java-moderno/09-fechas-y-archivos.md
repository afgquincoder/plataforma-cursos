---
slug: fechas-y-archivos
title: "Fechas y archivos"
summary: "Manejar tiempo con java.time y leer y escribir archivos de texto sin perder tildes ni dejar puertas abiertas."
minutes: 40
---
# El tiempo es más difícil de lo que parece

¿Un mes tiene 30 días? ¿El 31 de enero más un mes es...? No lo calcules a mano: usa `java.time`.

| Clase | Representa | Ejemplo |
|---|---|---|
| `LocalDate` | Una fecha | Un cumpleaños |
| `LocalTime` | Una hora | La apertura de una tienda |
| `LocalDateTime` | Fecha y hora, sin zona | Una cita en el consultorio |
| `Instant` | Un momento exacto, igual en todo el mundo | Cuándo se hizo un pago |
| `ZonedDateTime` | Fecha y hora en una zona | Una reunión entre países |

```java
LocalDate corte = LocalDate.of(2026, 1, 31);
corte.plusMonths(1);                     // 2026-02-28: Java conoce el calendario
corte.getDayOfWeek();                    // SATURDAY
corte.isBefore(LocalDate.of(2026, 3, 1));   // true

ChronoUnit.DAYS.between(corte, LocalDate.of(2026, 3, 1));   // 29
```

Son **inmutables**, como `String`: `corte.plusMonths(1)` devuelve otra fecha y `corte` sigue igual. Olvidar guardar el resultado es el error más común.

## De texto a fecha y viceversa

```java
LocalDate fecha = LocalDate.parse("2026-05-02");                      // formato ISO
DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
fecha.format(formato);                                               // "02/05/2026"
LocalDate.parse("15/08/2026", formato);
```

> ⚠️ En los patrones, `MM` es mes y `mm` es **minutos**. Cambiarlos no siempre da error: a veces solo da datos falsos.

Guarda y transmite siempre en **formato ISO** (`2026-05-02`), que no se presta a confusión y se ordena bien como texto. El formato bonito es solo para mostrar.

**Zonas horarias.** Un servidor en la nube casi siempre está en UTC, cinco horas adelante de Colombia. Si a las 8 p. m. en Bogotá le preguntas `LocalDate.now()`, te responde **mañana**. Dilo explícitamente:

```java
LocalDate hoy = LocalDate.now(ZoneId.of("America/Bogota"));
```

Esta plataforma hace justo eso para calcular tu racha.

## Leer y escribir archivos

Las clases `Path` y `Files` cubren casi todo:

```java
Path ruta = Path.of("datos", "gastos.csv");      // funciona en Windows, Mac y Linux

List<String> lineas = Files.readAllLines(ruta);  // archivos pequeños
Files.writeString(ruta, "hola\n");               // crea o reemplaza
Files.writeString(ruta, "otra\n", StandardOpenOption.APPEND);   // agrega al final
Files.exists(ruta);
```

Todas pueden lanzar `IOException`, que es comprobada: debes atraparla o declararla.

Para archivos grandes, `Files.lines` lee **de a una línea** sin cargar todo en memoria. Como mantiene el archivo abierto, va en un *try-with-resources*:

```java
try (Stream<String> lineas = Files.lines(ruta)) {
    long gastos = lineas.skip(1).filter(linea -> !linea.isBlank()).count();
    System.out.println(gastos + " gastos");
}
```

`Files` usa **UTF-8** por defecto, que es lo correcto para nuestras tildes y eñes. Si ves `CafÃ©`, el archivo se guardó con una codificación y se leyó con otra.

## Archivos y seguridad

Imagina un programa que muestra facturas según el nombre que pide el usuario:

```java
Files.readString(Path.of("facturas", nombre));
```

Alguien escribe `../../claves.txt` y sale de la carpeta. Se llama ***path traversal***. Verifica que la ruta final siga adentro:

```java
Path carpeta = Path.of("facturas").toAbsolutePath().normalize();
Path pedida = carpeta.resolve(nombre).normalize();
if (!pedida.startsWith(carpeta)) {
    throw new IllegalArgumentException("Ruta no permitida");
}
```

La regla de fondo: **nunca confíes en un dato que viene de afuera**, ni siquiera si es solo un nombre.

```quiz
id: quiz-fechas-archivos
title: "Fechas y archivos"
questions:
  - prompt: "LocalDate f = LocalDate.of(2026, 1, 10); f.plusDays(5); System.out.println(f);"
    options: ["2026-01-15", "2026-01-10", "2026-10-06", "No compila"]
    answer: 1
    explanation: "Es inmutable: plusDays devuelve una fecha nueva que aquí nadie guardó."
  - prompt: "¿Qué tipo usas para la fecha de nacimiento de un paciente?"
    options: ["LocalDate", "Instant", "ZonedDateTime", "String"]
    answer: 0
    explanation: "Es una fecha sin hora ni zona. Con Instant podría correrse un día según el país."
  - prompt: "Tu servidor en la nube registra pedidos de la noche con la fecha del día siguiente. ¿Cuál es la causa?"
    options: ["LocalDate solo guarda fechas de la mañana", "El servidor tiene el reloj dañado", "El servidor usa UTC y no la hora de Colombia", "Se usó plusDays en lugar de minusDays al registrar"]
    answer: 2
    explanation: "Entre las 7 p. m. y la medianoche de Bogotá, en UTC ya es mañana. Hay que indicar la zona."
  - prompt: "¿Por qué Files.lines va en un try-with-resources y readAllLines no?"
    options: ["Porque readAllLines no puede lanzar excepciones al leer", "Porque Files.lines solo funciona con archivos de texto grandes", "Porque readAllLines borra el archivo cuando termina de leerlo", "Porque Files.lines deja el archivo abierto mientras se recorre"]
    answer: 3
    explanation: "Lee de a poco, así que necesita el archivo abierto. readAllLines lee todo y lo cierra ella misma."
```

```codigo
id: codigo-vencimientos
title: "Facturas por vencer"
points: 20
language: java
prompt: |
  Tienes facturas con su fecha de vencimiento en formato ISO. Para la fecha `hoy`, imprime cada una, **de la más urgente a la menos
  urgente**, con su fecha en formato `dd/MM/yyyy` y su estado:

  - `vencida hace N días` si ya pasó.
  - `vence hoy`.
  - `faltan N días` en los demás casos.

  Usa `ChronoUnit` para los días. No los calcules a mano.
starter: |
  import java.time.*;
  import java.time.format.*;
  import java.time.temporal.ChronoUnit;
  import java.util.*;

  record Factura(String servicio, LocalDate vence) {}

  public class Main {
      static String estado(Factura factura, LocalDate hoy) {
          return "";   // cámbialo
      }

      public static void main(String[] args) {
          LocalDate hoy = LocalDate.of(2026, 2, 27);
          List<Factura> facturas = List.of(
                  new Factura("Internet", LocalDate.parse("2026-03-02")),
                  new Factura("Energía", LocalDate.parse("2026-02-20")),
                  new Factura("Agua", LocalDate.parse("2026-02-27")));

          // Tu código aquí
      }
  }
expectedOutput: |
  Energía (20/02/2026): vencida hace 7 días
  Agua (27/02/2026): vence hoy
  Internet (02/03/2026): faltan 3 días
hints:
  - "ChronoUnit.DAYS.between(hoy, vence) es negativo si ya venció."
  - "Las fechas son Comparable: Comparator.comparing(Factura::vence)."
rubric: |
  La salida debe coincidir. Verifica: ChronoUnit.DAYS.between en estado, que recibe hoy como parámetro en lugar de usar now();
  DateTimeFormatter creado una sola vez; ordenamiento con Comparator.comparing. Penaliza cálculos manuales con días del mes o
  comparar fechas como texto. Menciona como detalle que "1 días" debería decir "1 día".
```

```salida
id: salida-archivos
title: "Lee y escribe un archivo de verdad"
points: 20
prompt: |
  En **IntelliJ**, crea `gastos.csv` en la raíz del proyecto:

  ```text
  fecha,categoria,valor
  2026-01-05,mercado,120000
  2026-01-07,transporte,15000
  2026-01-12,mercado,80000
  ```

  Escribe un programa que lo lea, sume por categoría y guarde el resultado en `resumen.txt`, con una línea por categoría en orden
  alfabético. Si el archivo no existe, debe mostrar un mensaje claro, **sin stack trace**.

  Pega la consola de las dos ejecuciones (con el archivo y sin él), el contenido de `resumen.txt` y tu código.
steps:
  - "Crea el archivo CSV y ejecuta el programa"
  - "Abre resumen.txt y copia su contenido"
  - "Cambia el nombre de gastos.csv y ejecuta de nuevo"
rubric: |
  resumen.txt debe tener mercado 200000 y transporte 15000, en ese orden. La segunda ejecución debe mostrar un mensaje entendible, sin
  stack trace. Código: Path y Files; salta el encabezado; agrupa con un mapa o Collectors; si usa Files.lines o un lector, lo cierra
  con try-with-resources; atrapa NoSuchFileException o IOException, no Exception. 70+ si ambas ejecuciones son correctas. Si falta el
  código, máximo 65.
```
