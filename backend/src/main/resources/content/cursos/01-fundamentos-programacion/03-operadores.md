---
slug: operadores
title: "Operadores y expresiones"
summary: "Aritmética, división entera, módulo, comparaciones y lógica booleana para tomar decisiones."
minutes: 20
---
# Operadores y expresiones

Una **expresión** combina valores y operadores para producir un nuevo valor: `precio * cantidad`, `edad >= 18`.

## Aritméticos

| Operador | Significado | Ejemplo | Resultado |
|---|---|---|---|
| `+` | Suma | `7 + 2` | `9` |
| `-` | Resta | `7 - 2` | `5` |
| `*` | Multiplicación | `7 * 2` | `14` |
| `/` | División | `7 / 2` | `3` 😮 |
| `%` | Módulo (residuo) | `7 % 2` | `1` |

### La trampa de la división entera

Si **ambos** operandos son enteros, Java hace división entera y **descarta los decimales**:

```java
int a = 7, b = 2;
System.out.println(a / b);          // 3
System.out.println(a / 2.0);        // 3.5 (uno es double)
System.out.println((double) a / b); // 3.5
```

### El módulo `%` es más útil de lo que parece

```java
boolean esPar = numero % 2 == 0;     // par si el residuo es 0
int minutos = 135;
int horas = minutos / 60;            // 2
int resto = minutos % 60;            // 15 → "2 h 15 min"
```

## Asignación compuesta e incremento

```java
int puntos = 10;
puntos += 5;   // puntos = puntos + 5 → 15
puntos *= 2;   // 30
puntos++;      // 31 (suma 1)
puntos--;      // 30 (resta 1)
```

## Comparación (devuelven `boolean`)

`==` igual, `!=` distinto, `>`, `<`, `>=`, `<=`.

```java
int edad = 17;
boolean esMayorDeEdad = edad >= 18; // false
```

> ⚠️ Para comparar **textos** usa `.equals()`, no `==`: `nombre.equals("Ana")`. El `==` compara si son *el mismo objeto* en memoria, no si tienen el mismo contenido. Este es uno de los errores más comunes en entrevistas y en código real.

## Lógicos

| Operador | Nombre | Es `true` cuando… |
|---|---|---|
| `&&` | Y (AND) | **ambas** condiciones son verdaderas |
| `\|\|` | O (OR) | **al menos una** es verdadera |
| `!` | NO (NOT) | invierte el valor |

```java
boolean tieneCuenta = true;
boolean saldoSuficiente = false;
boolean puedePagar = tieneCuenta && saldoSuficiente; // false
boolean puedeIngresar = esAdmin || esDueno;
boolean bloqueado = !activo;
```

Java usa **cortocircuito**: en `a && b`, si `a` es `false` ni siquiera evalúa `b`. Esto evita errores como `texto != null && texto.length() > 0`.

## Precedencia

Como en matemáticas: primero `*`, `/`, `%`; luego `+`, `-`; luego comparaciones; luego `&&`; al final `||`. **Si dudas, usa paréntesis**: el código claro vale más que el código "ingenioso".

```quiz
id: quiz-operadores
title: "Operadores"
questions:
  - prompt: "¿Cuánto vale 17 / 5 en Java si ambos son int?"
    options: ["3.4", "3", "4", "2"]
    answer: 1
    explanation: "División entera: se descarta la parte decimal."
  - prompt: "¿Cuánto vale 17 % 5?"
    options: ["3", "2", "3.4", "0"]
    answer: 1
    explanation: "17 = 5*3 + 2. El módulo devuelve el residuo: 2."
  - prompt: "¿Cómo se comparan correctamente dos String?"
    options: ["a == b", "a.equals(b)", "a = b", "a.compare(b) == true"]
    answer: 1
    explanation: "equals compara el contenido. == compara referencias (si es el mismo objeto)."
  - prompt: "Si edad = 20 y tienePermiso = false, ¿qué da (edad >= 18 || tienePermiso)?"
    options: ["true", "false", "Error", "null"]
    answer: 0
    explanation: "Con OR basta que una condición sea verdadera: edad >= 18 es true."
```

```codigo
id: codigo-tiempo
title: "Convertidor de tiempo"
points: 15
language: java
prompt: |
  Una plataforma de videos registra la duración en **segundos**. Dado `int totalSegundos = 7384;`,
  calcula y muestra la duración en **horas, minutos y segundos** usando solo `/` y `%`.

  Luego agrega una variable `boolean esLargo` que sea `true` si el video dura más de 2 horas, e imprímela.
starter: |
  public class Main {
      public static void main(String[] args) {
          int totalSegundos = 7384;

      }
  }
expectedOutput: |
  2 h 3 min 4 s
  ¿Es largo?: true
hints:
  - "Una hora tiene 3600 segundos: horas = totalSegundos / 3600."
  - "Lo que sobra después de quitar las horas es totalSegundos % 3600."
rubric: |
  Debe calcular horas=2, minutos=3, segundos=4 usando división entera y módulo (no valores escritos a mano).
  Debe usar constantes o nombres claros (idealmente SEGUNDOS_POR_HORA). esLargo debe calcularse con una comparación
  (totalSegundos > 7200 o horas >= 2 con cuidado del caso exacto). Penaliza resultados hardcodeados.
```
