---
slug: proyecto-billetera-objetos
title: "Mini proyecto: tu billetera con objetos"
summary: "Rediseña la billetera con clases, interfaces y enums, y entrégala con una rama y un Pull Request."
minutes: 120
---
# Mini proyecto: billetera 2.0

La billetera que publicaste en GitHub funciona, pero tiene arreglos paralelos, un límite de 50 movimientos y todo en una sola clase. Ahora sabes hacerlo mejor. Vas a **refactorizar código que ya existe**, que es lo que harás la mayor parte del tiempo en un trabajo real.

> ¿No la tienes? Haz primero la [versión en consola](/cursos/fundamentos-java/proyecto-billetera). Sin un "antes" no se aprecia el "después".

## Requisitos

1. **Los movimientos son objetos**, con tipo (`INGRESO` o `GASTO`), monto, descripción, categoría y fecha. Sin límite de cantidad.
2. **`Billetera` protege sus reglas.** Montos mayores que cero y gastos que no superen el saldo. El saldo no se puede asignar desde afuera.
3. **Categorías** como `enum`, por ejemplo mercado, transporte, arriendo, ocio y otros.
4. **Reportes intercambiables.** Una interfaz `Reporte` con al menos dos implementaciones: un resumen de todos los movimientos y los gastos por categoría.
5. **La consola separada del negocio.** `Billetera` no imprime ni usa `Scanner`.
6. **Pruebas sencillas** en una clase `Pruebas` con su propio `main`, que verifique al menos cuatro reglas sin usar el teclado.

## Un diseño posible

```mermaid
classDiagram
    class Consola {
        -Billetera billetera
        +iniciar()
    }
    class Billetera {
        -List~Movimiento~ movimientos
        +registrarIngreso(monto, descripcion)
        +registrarGasto(monto, descripcion, categoria)
        +saldo() int
    }
    class Movimiento {
        <<record>>
    }
    class Reporte {
        <<interface>>
        +generar(movimientos) String
    }
    Consola --> Billetera
    Consola ..> Reporte
    Billetera "1" *-- "*" Movimiento
    Reporte <|.. ReporteGeneral
    Reporte <|.. ReportePorCategoria
```

Puedes cambiarlo. Si lo haces, explica por qué en el Pull Request: **las decisiones justificadas valen más que las copiadas**.

## La fecha

```java
import java.time.LocalDate;

LocalDate hoy = LocalDate.now();     // la fecha de hoy
```

Mejor si `Billetera` **recibe** la fecha como parámetro en vez de preguntarla. ¿Recuerdas por qué? Piensa en tus pruebas.

## Cómo se ve una prueba sin librerías

```java
public class Pruebas {
    static void verificar(String nombre, boolean condicion) {
        System.out.println((condicion ? "✅ " : "❌ ") + nombre);
    }

    public static void main(String[] args) {
        Billetera billetera = new Billetera();
        billetera.registrarIngreso(100000, "Salario");
        verificar("El ingreso aumenta el saldo", billetera.saldo() == 100000);
        // un gasto mayor al saldo debe lanzar excepción y no cambiar nada
    }
}
```

En el curso de código limpio y testing harás esto mismo con JUnit.

## Trabaja como en un equipo

1. Crea una rama: `git switch -c refactor/billetera-objetos`.
2. Haz **commits pequeños** que compilen: primero `Movimiento`, después `Billetera`, luego los reportes.
3. Abre un Pull Request que explique qué cambió y por qué.
4. Al unirlo, crea el tag `v2.0.0`. Es un cambio grande, y eso dice el primer número.

## Revisa antes de entregar

- Puedes describir cada clase en una frase sin usar "y".
- No hay `System.out.println` en `Billetera` ni en `Movimiento`.
- Agregar un reporte nuevo no obliga a tocar `Billetera`.
- Cada clase está en su archivo.

```salida
id: salida-billetera-objetos
title: "Entrega tu billetera 2.0"
points: 50
prompt: |
  Haz esta secuencia en tu programa: ingreso de 2.000.000 (salario), gasto de 850.000 (arriendo), **intento** de gasto de
  5.000.000, gasto de 120.000 (mercado), gasto de 30.000 (mercado), y muestra los **dos reportes**.

  En la salida, pega:

  1. La consola completa de la secuencia.
  2. La salida de `Pruebas`.
  3. `git log --oneline` y el enlace a tu Pull Request.

  En el campo de código, pega `Billetera`, `Movimiento`, `Reporte` y sus implementaciones, y `Pruebas`.
steps:
  - "Crea la rama y refactoriza por partes"
  - "Escribe y ejecuta tus pruebas"
  - "Ejecuta la secuencia indicada"
  - "Abre el PR, únelo y crea el tag v2.0.0"
rubric: |
  Salida: gasto de 5.000.000 rechazado, saldo final 1.000.000, reporte por categoría con mercado 150.000 y arriendo 850.000, pruebas
  en verde. Código: Movimiento inmutable (record o final); enums para tipo y categoría; Billetera con lista private, sin setters de
  saldo, validación antes de modificar y sin imprimir ni leer teclado; saldo calculado o bien protegido; Reporte como interfaz con dos
  implementaciones que devuelven texto; al menos cuatro pruebas, incluida una del rechazo. Git: varios commits pequeños. 70+ si la
  salida es correcta y Billetera está encapsulada. 90+ exige interfaz de reportes, consola separada y pruebas. Si no pega el
  código, máximo 60. No puedes abrir enlaces.
```

```caso
id: caso-retro-poo
title: "Defiende tu diseño en una entrevista"
points: 20
minWords: 100
prompt: |
  Estás en una entrevista para un cargo junior y te dicen: *"Veo una billetera en tu GitHub. Cuéntame cómo la diseñaste."*

  Responde como lo dirías hablando:

  1. ¿Qué problema tenía la versión 1 y qué mejoró?
  2. Escoge **una decisión** (interfaz de reportes, record, enum o composición) y explica qué **alternativa** descartaste y por qué.
  3. ¿Qué parte de tu diseño no te convence todavía?
rubric: |
  Evalúa: (1) problema concreto de la versión anterior y su mejora, no "ahora es más ordenado"; (2) una decisión con alternativa real
  y razón técnica, usando bien los términos del curso; (3) autocrítica honesta y específica; (4) tono natural y claro. 70+ si cumple
  (1) y (2). Cierra con una pregunta de seguimiento que haría un entrevistador y cómo prepararla.
```
