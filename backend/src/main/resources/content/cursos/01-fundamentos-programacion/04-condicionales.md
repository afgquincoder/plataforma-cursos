---
slug: condicionales
title: "Condicionales: tomar decisiones"
summary: "if, else if, else, el switch moderno y el operador ternario, con diagramas de flujo."
minutes: 25
---
# Condicionales

Los programas necesitan **decidir**: aprobar o rechazar un crédito, mostrar un mensaje de error, aplicar un descuento.

## if / else if / else

```java
int puntaje = 82;

if (puntaje >= 90) {
    System.out.println("Excelente");
} else if (puntaje >= 70) {
    System.out.println("Aprobado");
} else {
    System.out.println("Debes reforzar");
}
```

Java evalúa las condiciones **de arriba hacia abajo** y ejecuta solo el **primer** bloque cuya condición sea verdadera.

Así se ve como **diagrama de flujo** (los rombos son decisiones):

```mermaid
flowchart TD
    A([Inicio]) --> B{puntaje >= 90?}
    B -- Sí --> C[Excelente]
    B -- No --> D{puntaje >= 70?}
    D -- Sí --> E[Aprobado]
    D -- No --> F[Debes reforzar]
    C --> G([Fin])
    E --> G
    F --> G
```

> 💡 Dibujar el flujo antes de programar es una práctica profesional real: ayuda a encontrar casos que olvidaste.

## Buenas prácticas

- **Siempre usa llaves**, aunque el bloque tenga una sola línea. Evita errores sutiles cuando alguien agrega otra línea después.
- **Retorno temprano** (*guard clauses*): valida los casos inválidos primero y evita anidar `if` dentro de `if` dentro de `if`.

```java
// ❌ Difícil de leer
if (usuario != null) {
    if (usuario.activo()) {
        if (saldo >= monto) {
            pagar();
        }
    }
}

// ✅ Cláusulas de guarda
if (usuario == null || !usuario.activo()) return;
if (saldo < monto) return;
pagar();
```

## switch moderno (Java 14+)

Cuando comparas una variable contra varios valores fijos, el `switch` con flechas es más claro:

```java
String dia = "SABADO";
String tipo = switch (dia) {
    case "SABADO", "DOMINGO" -> "Fin de semana";
    case "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES" -> "Día hábil";
    default -> "Día inválido";
};
```

Ventajas sobre el `switch` clásico: es una **expresión** (devuelve un valor), no necesita `break` y el compilador te avisa si olvidas casos cuando usas *enums*.

## Operador ternario

Para decisiones muy simples que producen un valor:

```java
String estado = saldo >= 0 ? "Al día" : "En mora";
```

Úsalo solo si se lee fácil. Si tienes que pensarlo dos veces, usa `if`.

```quiz
id: quiz-condicionales
title: "Condicionales"
questions:
  - prompt: "Con puntaje = 95, ¿qué imprime el primer ejemplo (if / else if / else)?"
    options: ["Excelente y Aprobado", "Excelente", "Aprobado", "Debes reforzar"]
    answer: 1
    explanation: "Solo se ejecuta el primer bloque cuya condición sea verdadera."
  - prompt: "¿Qué ventaja tiene el switch con flechas (->)?"
    options: ["Es más rápido siempre", "No necesita break y puede devolver un valor", "Permite comparar con rangos >", "Ninguna"]
    answer: 1
    explanation: "El switch moderno es una expresión, evita el error clásico de olvidar break y se lee mejor."
  - prompt: "¿Qué son las cláusulas de guarda?"
    options: ["Comentarios de seguridad", "Validar casos inválidos al inicio y salir temprano para evitar anidar", "Un tipo de excepción", "Variables final"]
    answer: 1
    explanation: "Reducen la anidación y hacen visible el camino principal del código."
```

```diagrama
id: diagrama-credito
title: "Aprobación de un crédito"
points: 15
prompt: |
  Un banco aprueba microcréditos con estas reglas:

  - Si la persona es **menor de 18 años**, se rechaza.
  - Si su **puntaje crediticio es menor a 600**, se rechaza.
  - Si el **monto pedido supera 3 veces su ingreso mensual**, se aprueba **parcialmente** (hasta 3 veces el ingreso).
  - En cualquier otro caso, se **aprueba**.

  Dibuja el **diagrama de flujo** en Mermaid. Usa rombos `{ }` para las decisiones.
starter: |
  flowchart TD
      A([Inicio]) --> B{¿Edad >= 18?}
      B -- No --> R[Rechazado]
rubric: |
  Debe ser un flowchart válido con: inicio, decisión de edad, decisión de puntaje (600), decisión de monto vs 3x ingreso,
  y los tres resultados (rechazado, aprobado parcial, aprobado). Los caminos deben ser correctos y en orden lógico
  (las validaciones de rechazo primero). Debe tener fin o los resultados terminales claros. Penaliza decisiones
  faltantes o caminos incorrectos.
```

```codigo
id: codigo-envio
title: "Costo de envío"
points: 15
language: java
prompt: |
  Una tienda en línea cobra el envío así:

  - Compras de **$150.000 o más**: envío gratis.
  - Si no, depende de la ciudad: `"BOGOTA"` → $8.000, `"MEDELLIN"` o `"CALI"` → $10.000, otras → $15.000.

  Con `double totalCompra = 120000;` y `String ciudad = "CALI";` calcula el costo de envío usando `if` y un
  `switch` moderno, e imprime el total a pagar.
starter: |
  public class Main {
      public static void main(String[] args) {
          double totalCompra = 120000;
          String ciudad = "CALI";

      }
  }
expectedOutput: |
  Envío: $10,000.00
  Total a pagar: $130,000.00
rubric: |
  Debe usar if para el envío gratis (umbral 150000 como constante idealmente) y un switch moderno con flechas para las
  ciudades, con default. Resultado correcto para los datos dados (10000 de envío, 130000 total). Valora cláusula de
  guarda o estructura limpia. Penaliza comparar Strings con == y números mágicos repetidos.
```
