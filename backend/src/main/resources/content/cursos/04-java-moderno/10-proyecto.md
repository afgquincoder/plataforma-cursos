---
slug: proyecto-analizador-gastos
title: "Mini proyecto: analizador de gastos"
summary: "Un programa que lee tus gastos desde un archivo, tolera errores y responde preguntas con streams."
minutes: 150
---
# Mini proyecto: ¿en qué se va la plata?

Vas a construir un programa que lee un archivo de gastos, como el que descargas de tu banco, y responde preguntas útiles. Junta todo el curso: colecciones, excepciones, streams, `Optional`, fechas y archivos.

> 🔐 Usa datos **inventados**. Este proyecto va a tu GitHub público, y tus movimientos reales no deben estar ahí.

## El archivo

```text
fecha,descripcion,categoria,valor
2026-01-03,Arriendo,vivienda,950000
2026-01-05,Mercado semanal,mercado,185000
2026-01-06,Bus,transporte,3200
2026-01-08,Cine,ocio,doce mil
2026-01-15,Mercado semanal,mercado,142000
2026-02-03,Arriendo,vivienda,950000
2026-02-30,Restaurante,ocio,68000
2026-02-14,Restaurante,ocio,96000
2026-02-20,,transporte,45000
```

Hay **tres líneas con errores**, a propósito. Encuéntralas antes de programar.

## Requisitos

1. **Lectura tolerante.** Las líneas válidas se procesan y las malas se reportan con su número y su motivo. El programa no se detiene.
2. **Cinco respuestas**, calculadas con streams:
   - Total por mes, en orden.
   - Total por categoría, de mayor a menor.
   - El gasto más alto, que podría no existir si el archivo está vacío.
   - El promedio por gasto de cada categoría.
   - Las descripciones que se repiten en más de un mes, que son tus **gastos fijos**.
3. **Reporte en archivo.** Guarda el resultado en `reporte.txt`, además de mostrarlo.
4. **Errores claros.** Si el archivo no existe, un mensaje amable y nada de *stack trace*.
5. **Pruebas sencillas**, como en la billetera: al menos seis verificaciones, incluidas una lista vacía y una línea mala.

## Un diseño posible

```mermaid
flowchart LR
    F[(gastos.csv)] --> L[LectorGastos]
    L --> R["Lectura<br/>gastos y errores"]
    R --> A[Analizador<br/>streams]
    A --> P[Reporte]
    P --> C[Consola]
    P --> O[(reporte.txt)]
```

- `record Gasto(LocalDate fecha, String descripcion, String categoria, int valor)`, que valida sus datos al crearse.
- `record Lectura(List<Gasto> gastos, List<String> errores)`: el resultado de leer trae **las dos cosas**.
- `Analizador` recibe la lista de gastos y **no sabe** que existe un archivo. Por eso se puede probar sin él.

## Pistas

- `YearMonth.from(gasto.fecha())` da el mes, y es `Comparable`: funciona como clave de un `TreeMap`.
- `LocalDate.parse("2026-02-30")` lanza `DateTimeParseException`.
- `linea.split(",", -1)` conserva los campos vacíos del final. Sin el `-1` desaparecen.
- Para los gastos fijos, agrupa por descripción y junta los meses en un `Set`. Los que tengan más de un mes son los que buscas.

> En un trabajo real leerías CSV con una librería, porque una descripción puede traer comas. Aquí lo haces a mano para aprender. Anótalo en tu README como una limitación conocida: reconocer límites habla bien de ti.

## Git

Repositorio `analizador-gastos`, trabajo en ramas, al menos dos Pull Requests y un README con un ejemplo de la salida. Incluye `gastos.csv` de ejemplo y agrega `reporte.txt` al `.gitignore`, porque es un archivo generado.

```salida
id: salida-analizador
title: "Entrega tu analizador"
points: 60
prompt: |
  Ejecuta tu programa con el archivo de esta lección, tal como está. En la salida, pega:

  1. La consola completa: errores y cinco respuestas.
  2. La ejecución con un archivo que **no existe**.
  3. La salida de tus pruebas.
  4. El enlace al repositorio y `git log --oneline`.

  En el campo de código, pega `Gasto`, el lector, el analizador y las pruebas.
steps:
  - "Identifica a mano las tres líneas malas y calcula los totales esperados"
  - "Programa el lector y pruébalo"
  - "Programa el analizador, una pregunta a la vez"
  - "Escribe el reporte y publica el repositorio"
rubric: |
  Errores: línea 5 (valor no numérico), línea 8 (fecha 2026-02-30) y línea 10 (descripción vacía), contando el encabezado como línea 1;
  acepta otra numeración si es consistente. Resultados: enero 1280200 y febrero 1046000; vivienda 1900000, mercado 327000, ocio 96000,
  transporte 3200; gasto más alto 950000 (Arriendo); promedios vivienda 950000, mercado 163500, ocio 96000, transporte 3200; gastos
  fijos: solo Arriendo (Mercado semanal se repite, pero en el mismo mes). Código: streams con groupingBy; Optional para el máximo;
  excepciones específicas; el analizador no lee archivos; al menos seis pruebas. 70+ si los errores y cuatro respuestas son correctos.
  90+ exige todo, con diseño separado y pruebas. Sin código, máximo 60. No puedes abrir enlaces.
```

```caso
id: caso-retro-java
title: "¿Y si fueran diez millones de líneas?"
points: 20
minWords: 90
prompt: |
  Tu analizador funciona con 9 líneas. Un banco te pide usarlo con un archivo de **10 millones**.

  1. ¿Qué parte de tu programa sufriría primero y por qué?
  2. ¿Qué cambiarías? Piensa en cómo lees el archivo, qué guardas en memoria y qué podrías calcular al vuelo.
  3. Mira tu código: ¿qué parte escribirías distinto si empezaras de nuevo?
rubric: |
  Evalúa: (1) identifica la memoria al cargar todas las líneas o todos los gastos en listas; (2) leer línea a línea con Files.lines o
  BufferedReader y acumular solo los totales por clave; menciona que una base de datos también es una opción razonable; valora que note
  que los errores también se acumulan; (3) autocrítica concreta sobre su código. 70+ si (1) y (2) son coherentes. No exijas
  paralelismo. Si lo propone, comenta que primero hay que medir.
```
