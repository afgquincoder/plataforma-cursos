---
slug: proyecto-billetera
title: "Mini proyecto: billetera personal en consola"
summary: "Integra todo lo del módulo en un programa de consola real, en tu IDE, con Git."
minutes: 60
---
# Mini proyecto: billetera personal 💰

Es hora de unir todo: variables, operadores, condicionales, ciclos, métodos y arreglos. Vas a construir en **tu computador** (IntelliJ) un programa de consola que maneja una billetera personal.

## Requisitos

El programa muestra un menú que se repite hasta que el usuario elige salir:

```text
=== MI BILLETERA ===
1. Registrar ingreso
2. Registrar gasto
3. Ver saldo
4. Ver movimientos
0. Salir
Elige una opción:
```

- Lee la opción con `Scanner` (abajo te explicamos cómo).
- Guarda hasta **50 movimientos** en arreglos (`double[] montos`, `String[] descripciones`).
- **No permitas gastos mayores al saldo**: muestra un mensaje claro.
- No aceptes montos negativos ni cero.
- Al ver movimientos, muestra los ingresos con `+` y los gastos con `-`, y el saldo final.

## Leer datos del teclado

```java
import java.util.Scanner;

Scanner scanner = new Scanner(System.in);
System.out.print("Monto: ");
double monto = scanner.nextDouble();
scanner.nextLine();                // consume el salto de línea pendiente
System.out.print("Descripción: ");
String descripcion = scanner.nextLine();
```

## Diseño sugerido

```mermaid
flowchart TD
    A([Inicio]) --> B[Mostrar menú]
    B --> C{Opción}
    C -- 1 --> D[registrarIngreso]
    C -- 2 --> E[registrarGasto]
    C -- 3 --> F[mostrarSaldo]
    C -- 4 --> G[mostrarMovimientos]
    C -- 0 --> Z([Fin])
    D --> B
    E --> B
    F --> B
    G --> B
```

Divide el programa en **métodos pequeños**. `main` solo debería tener el ciclo del menú y llamadas a métodos.

## Súbelo a GitHub (tu primer repositorio)

Aunque Git lo verás a fondo en el siguiente curso, empieza a crear el hábito:

```bash
git init
git add .
git commit -m "feat: billetera personal en consola"
```

Luego crea un repositorio en GitHub y sigue las instrucciones de *"push an existing repository"*.

```salida
id: salida-billetera
title: "Entrega tu billetera"
points: 40
prompt: |
  Ejecuta tu programa y realiza esta secuencia: registra un ingreso de 2.000.000 (salario), un gasto de 850.000
  (arriendo), **intenta** un gasto de 5.000.000 (debe rechazarse), registra un gasto de 120.000 (mercado), muestra los
  movimientos y el saldo, y sal.

  Pega la **salida completa de la consola** y, en el campo de código, tu archivo `Main.java` completo.
steps:
  - "Programa la billetera en IntelliJ en un proyecto nuevo"
  - "Ejecuta la secuencia de prueba indicada"
  - "Pega la salida de consola y tu código"
  - "Opcional: súbelo a GitHub y pega el enlace al final de la salida"
rubric: |
  Verifica en la salida: menú repetido, ingreso y gastos registrados, el gasto de 5.000.000 rechazado con mensaje claro,
  listado de movimientos con signos y saldo final 1.030.000. En el código: uso de Scanner, ciclo do-while o while para
  el menú, switch moderno o if para opciones, arreglos para movimientos con control del límite de 50, validación de
  montos (> 0 y saldo suficiente), métodos con responsabilidad única y nombres claros. Si no pegó el código, evalúa
  solo la salida y pide el código en las mejoras (máximo 75). Si la salida no corresponde a la secuencia pedida,
  baja el puntaje y explica qué falta. Bonus si incluye enlace a GitHub.
```

```caso
id: caso-retro-modulo
title: "Retrospectiva del módulo"
points: 15
minWords: 60
prompt: |
  Los equipos ágiles hacen *retrospectivas* para mejorar. Haz la tuya:

  1. ¿Qué concepto del módulo te costó más y cómo lo resolviste?
  2. ¿Qué error de compilación o ejecución te encontraste en el mini proyecto y qué aprendiste de él?
  3. Si tuvieras que agregar una funcionalidad nueva a la billetera, ¿cuál sería y cómo la diseñarías (qué métodos)?
rubric: |
  Evalúa la reflexión honesta y concreta: (1) identifica una dificultad real y su estrategia, (2) describe un error
  específico (no genérico) y la lección, (3) propone una funcionalidad con un diseño en métodos coherente con lo
  aprendido. 70+ si responde las tres con algo de detalle. Da recomendaciones de estudio personalizadas.
```
