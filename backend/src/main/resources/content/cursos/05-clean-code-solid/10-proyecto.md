---
slug: proyecto-parqueadero-tdd
title: "Mini proyecto: parqueadero con TDD"
summary: "Construye un sistema de cobro desde las pruebas, con diseño SOLID y un historial de Git que cuenta la historia."
minutes: 180
---
# Mini proyecto: el parqueadero 🅿️

Los cobros son un gran ejercicio: parecen fáciles y están llenos de bordes. Vas a construir uno **empezando por las pruebas**.

## Las reglas

1. Una estadía de **15 minutos o menos** es gratis.
2. Después se cobra por **hora o fracción**, contando desde el ingreso: carro 5.000, moto 2.500.
3. Por cada **24 horas** se cobra máximo la tarifa plena: carro 35.000, moto 15.000. Lo que pase de un día completo se cobra con las mismas reglas de hora y tope, pero **sin** minutos gratis.
4. Un vehículo no puede salir antes de entrar, ni entrar dos veces sin haber salido.
5. Al salir se genera un recibo y se envía al correo, si el cliente lo dejó. **Si el correo falla, la salida se registra igual.**

## Tu tabla de verdad

Empieza la prueba parametrizada con estos casos:

| Vehículo | Tiempo | Cobro |
|---|---|---|
| Carro | 15 min | 0 |
| Carro | 16 min | 5.000 |
| Carro | 60 min | 5.000 |
| Carro | 61 min | 10.000 |
| Carro | 7 h | 35.000 |
| Carro | 8 h | 35.000 |
| Carro | 24 h | 35.000 |
| Carro | 24 h 5 min | 40.000 |
| Moto | 90 min | 5.000 |
| Moto | 50 h | 35.000 |

> 🧮 Antes de programar, haz a mano las dos últimas filas. Si no te dan, vuelve a leer la regla 3. **Entender las reglas es la mitad del trabajo.**

## Un diseño posible

```mermaid
flowchart LR
    P[Parqueadero] --> T["Tarifa<br/>función pura"]
    P --> E["«interface»<br/>Estadias"]
    P --> R["«interface»<br/>Recibos"]
    E -.- EM[EstadiasEnMemoria]
    R -.- RC[RecibosPorConsola]
```

- `Tarifa` solo recibe minutos y tipo de vehículo. Es pura, y aquí van casi todas tus pruebas.
- `Parqueadero` coordina: `ingresar(placa, tipo, correo, hora)` y `salir(placa, hora)`. La hora **se recibe**.
- `Estadias` y `Recibos` son interfaces. Para la primera, un *fake* en memoria. Para la segunda, un mock.
- El "correo" puede ser una implementación que imprime en consola. No necesitas enviar de verdad.

## Trabaja con TDD, y que se note

Haz un commit por cada paso pequeño, y deja que la historia muestre el ciclo:

```text
test: los primeros 15 minutos son gratis
feat: cobrar cero hasta 15 minutos
test: cobrar por hora o fracción
feat: cobro por hora
refactor: extraer tarifa por tipo de vehículo
```

Un reclutador que abra tu repositorio y vea esa secuencia aprende más de ti que con tu hoja de vida.

## La prueba de fuego

Al terminar, agrega un **tercer tipo de vehículo**: bicicleta, con 1.000 por hora y tope de 5.000. Si tuviste que tocar más de un archivo de `src/main`, ¿qué mejorarías?

## Revisa antes de entregar

- Todas las pruebas corren en segundos y sin internet.
- Ninguna usa `LocalDateTime.now()`.
- Los nombres de las pruebas, leídos en orden, describen las reglas del parqueadero.
- El README explica las reglas y cómo ejecutar las pruebas.

```salida
id: salida-parqueadero
title: "Entrega tu parqueadero"
points: 60
prompt: |
  Pega en la salida:

  1. El resultado de ejecutar todas tus pruebas, con los nombres visibles.
  2. `git log --oneline`.
  3. Una demostración en consola: entra un carro, sale a las 24 h 5 min, y se ve el recibo.
  4. Qué archivos cambiaron al agregar la bicicleta (`git show --stat` del commit).
  5. El enlace al repositorio.

  En el código, pega `Tarifa`, `Parqueadero` y sus clases de prueba.
steps:
  - "Escribe la tabla como prueba parametrizada, fila por fila"
  - "Construye Tarifa con el ciclo rojo, verde, refactor"
  - "Construye Parqueadero con un fake y un mock"
  - "Agrega la bicicleta y publica el repositorio"
rubric: |
  Pruebas: los diez casos de la tabla en verde; salida antes de entrar; doble ingreso; el fallo del recibo no impide la salida; sin correo
  no se envía. Tarifa: pura, sin reloj ni impresión; constantes o enum por tipo; correcta con 24 h 5 min = 40000 y moto 50 h = 35000 (dos
  topes de 15000 más 2 horas). Parqueadero: dependencias por constructor, hora recibida. Bicicleta: un solo archivo de main cambiado, por
  ejemplo el enum. Git: commits test, feat y refactor alternados. 70+ si Tarifa cumple la tabla con pruebas y Parqueadero usa interfaces.
  90+ exige el fallo del recibo probado y la bicicleta en un solo archivo. Sin código, máximo 60. No puedes abrir enlaces.
```

```caso
id: caso-retro-calidad
title: "Convence a un equipo escéptico"
points: 20
minWords: 100
prompt: |
  Entras a un equipo que no escribe pruebas. Te dicen: *"Aquí no hay tiempo para eso, y además cuando las tuvimos se rompían a cada rato"*.

  1. ¿Por qué se romperían a cada rato? Da **dos** causas posibles, con lo que aprendiste.
  2. ¿Por dónde empezarías, sin pedirle al equipo que pare todo?
  3. Cuenta algo **de tu parqueadero**: un error que una prueba te mostró o un diseño que cambiaste por hacerlo fácil de probar.
rubric: |
  Evalúa: (1) dos causas reales, como pruebas atadas a detalles internos, exceso de mocks, dependencia del reloj, del orden o de
  servicios externos; (2) un plan gradual: una prueba por cada error que aparezca, empezar por lo más crítico o por el código nuevo,
  ejecutarlas automáticamente; (3) experiencia propia y concreta del proyecto. Valora un tono empático y sin dogmas. 70+ si cumple las
  tres.
```
