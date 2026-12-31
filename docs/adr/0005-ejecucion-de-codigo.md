# ADR 0005: Java se evalúa con IA y se ejecuta en el IDE local (v1)

- **Estado:** reemplazada para Java por el [ADR 0007](0007-java-en-el-navegador.md) (2026-12-31); vigente para JavaScript

## Contexto
Ejecutar código Java arbitrario en el servidor es un riesgo serio (podría leer variables de entorno con secretos) y el hosting gratuito no permite *sandboxes* robustos. Ejecutar Java en el navegador (CheerpJ, TeaVM) es pesado y tiene licencias o limitaciones.

## Decisión
En la v1: los ejercicios de Java en el editor web los **revisa la IA** (como un mentor que lee tu código), y las prácticas de "salida" piden ejecutar en el IDE local y pegar la salida. JavaScript sí se ejecuta en el navegador dentro de un Web Worker aislado con límite de tiempo.

## Consecuencias
- Sin riesgo de ejecución remota de código en el servidor.
- El estudiante se acostumbra desde el principio a su IDE, como en el trabajo real.
- Pendiente para v2: evaluar un runner aislado (por ejemplo, Piston autoalojado o Java en WebAssembly).
