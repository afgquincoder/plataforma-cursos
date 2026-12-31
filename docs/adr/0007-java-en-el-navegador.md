# ADR 0007: Java se compila y ejecuta en el navegador

- **Estado:** aceptada (2026-12-31). Reemplaza la parte de Java del [ADR 0005](0005-ejecucion-de-codigo.md).

## Contexto
La IA leía el código Java sin compilarlo, así que podía equivocarse sobre si funciona. Ejecutar código ajeno en el servidor sigue siendo un riesgo y no cabe en el plan gratuito.

## Decisión
Usar [`@live-codes/java-wasm`](https://github.com/live-codes/java) (javac de OpenJDK + TeaVM en WebAssembly) dentro de un Web Worker con límite de 20 s. Los archivos se sirven desde nuestro dominio, con versión exacta fijada, y se descargan (unos 8 MB) solo al ejecutar por primera vez.

Al evaluar un ejercicio, el código se ejecuta antes y la IA recibe la salida real. Esa salida la envía el navegador, así que alguien podría falsificarla; se acepta porque la plataforma es para autoaprendizaje y no emite certificados.

Alternativas descartadas: CheerpJ (se carga desde el CDN del proveedor), TraceJVM (51 MB y licencia AGPL) y un servidor de ejecución propio (costo y riesgo).

## Consecuencias
- No es una JVM completa. Diferencias que comprobamos:
  - Un índice fuera de un arreglo, un `null` o una recursión infinita detienen el programa y **no se pueden atrapar** con `try/catch`. Mostramos la excepción equivalente.
  - Un *cast* inválido no lanza `ClassCastException`.
  - Los mensajes de las excepciones de Java cambian (por ejemplo, el de `NumberFormatException`), `Optional` se imprime `Optional.of(x)` y recorrer dos veces un stream no falla. Ningún ejercicio debe imprimir eso.
  - `%%` seguido de otro especificador en `printf` fallaba; `java-runner.ts` lo corrige antes de compilar.
- Los ejercicios sobre esos temas deben ser de tipo `salida` (en el IDE).
- La clase debe llamarse `Main`. `Scanner` funciona con los datos que se escriben antes de ejecutar.
- Requiere un navegador con WebAssembly GC. Si no lo tiene, la IA evalúa solo leyendo el código, como antes.
- Licencias: Apache 2.0, y GPLv2 con *Classpath Exception* para javac. Se publican junto a los archivos en `/java/0.1.0/`.
