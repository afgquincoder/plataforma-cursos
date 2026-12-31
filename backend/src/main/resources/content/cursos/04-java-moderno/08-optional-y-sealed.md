---
slug: optional-y-sealed
title: "Optional y resultados explícitos"
summary: "Decir con los tipos que algo puede faltar, y modelar resultados que el compilador te obliga a considerar."
minutes: 35
---
# El error de los mil millones de dólares

Así llamó Tony Hoare a su invento, la referencia `null`. El problema no es que algo falte, sino que **nada te lo avisa**:

```java
Cliente buscarPorCedula(String cedula) { ... }   // ¿y si no existe?

String correo = buscarPorCedula("123").correo();  // 💥 algún martes a las 3 a. m.
```

## `Optional`: una caja que puede venir vacía

```java
Optional<Cliente> buscarPorCedula(String cedula) {
    return clientes.stream()
            .filter(cliente -> cliente.cedula().equals(cedula))
            .findFirst();
}
```

Ahora **la firma del método dice la verdad**: puede que no haya cliente. Quien lo llama no puede usarlo sin abrir la caja.

```java
// Un valor por defecto
String nombre = buscarPorCedula("123").map(Cliente::nombre).orElse("Invitado");

// No tenerlo es un error
Cliente cliente = buscarPorCedula("123")
        .orElseThrow(() -> new IllegalArgumentException("No existe la cédula 123"));

// Hacer algo solo si está
buscarPorCedula("123").ifPresent(c -> System.out.println("Hola, " + c.nombre()));
```

`map` transforma el contenido si lo hay, y si la caja está vacía la deja vacía. Así encadenas pasos sin un solo `if`.

Para crear uno: `Optional.of(valor)`, `Optional.empty()` u `Optional.ofNullable(quizasNull)`.

## Cómo no usarlo

```java
// ❌ Es el mismo NullPointerException con otro nombre
buscarPorCedula("123").get();

// ❌ Un if disfrazado: usa map, orElse o ifPresent
if (resultado.isPresent()) { return resultado.get().nombre(); } else { return "Invitado"; }
```

- Úsalo como **tipo de retorno** cuando algo puede faltar.
- **No** lo uses en atributos ni en parámetros: complica sin ganar nada.
- Para colecciones, devuelve una **lista vacía**, nunca `null` ni `Optional<List<...>>`.
- **`orElse` calcula su valor siempre**, incluso si no hace falta. Si es costoso, usa `orElseGet(() -> ...)`.

## Cuando hay más de dos finales

Un pago puede terminar aprobado, rechazado por una razón, o pendiente de confirmar. Un `boolean` se queda corto y un `Optional` no explica el motivo. Una interfaz **sellada** (`sealed`) enumera las posibilidades, y cada una lleva **sus propios datos**:

```java
sealed interface ResultadoPago permits Aprobado, Rechazado, Pendiente {}

record Aprobado(String autorizacion) implements ResultadoPago {}
record Rechazado(String motivo) implements ResultadoPago {}
record Pendiente(int minutosEspera) implements ResultadoPago {}
```

Es parecido a un enum, con la diferencia de que cada caso puede guardar información distinta. Y `switch` sabe abrirlos:

```java
String mensaje = switch (resultado) {
    case Aprobado(String codigo) -> "Listo. Autorización " + codigo;
    case Rechazado(String motivo) -> "No se pudo: " + motivo;
    case Pendiente(int minutos) -> "Te avisamos en " + minutos + " minutos";
};
```

No lleva `default`, igual que con los enums: si agregas un cuarto resultado, el compilador te señala cada `switch` que debes completar.

> 🤔 **¿Esto no contradice el polimorfismo?** En el curso de POO dijimos que un `switch` por tipo suele pedir un método. La diferencia está en **qué crece**. Si aparecen **tipos nuevos** a cada rato, usa polimorfismo. Si los tipos son fijos y lo que crece son las **operaciones** (mostrarlo, registrarlo, convertirlo), `sealed` con `switch` queda más claro.

## ¿Qué uso cuando algo falla?

| Situación | Herramienta |
|---|---|
| Puede no existir, y es normal | `Optional` |
| Varios finales esperados, con datos | `sealed` y records |
| Un dato inválido o algo que no debería pasar | Excepción |
| Una lista sin elementos | Lista vacía |

```quiz
id: quiz-optional
title: "Ausencia y resultados"
questions:
  - prompt: "¿Qué gana quien llama a un método que devuelve Optional<Cliente>?"
    options: ["La garantía de que el cliente siempre existe en el sistema", "Un acceso más rápido al cliente, porque queda guardado en memoria", "Saber por la firma que el cliente puede faltar", "Poder modificar el cliente sin afectar el original"]
    answer: 2
    explanation: "La posibilidad queda escrita en el tipo y no en un comentario que nadie lee."
  - prompt: "¿Cuál es la mejor forma de obtener el correo, o un texto vacío si no hay cliente?"
    options: ["buscar(id).map(Cliente::correo).orElse(\"\")", "buscar(id).get().correo()", "buscar(id) == null ? \"\" : buscar(id).get().correo()", "buscar(id).isPresent() ? buscar(id).get().correo() : \"\""]
    answer: 0
    explanation: "Un solo recorrido y sin riesgo. La última funciona, pero busca dos veces."
  - prompt: "Un método devuelve los pedidos de un cliente y no hay ninguno. ¿Qué devuelve?"
    options: ["null", "Optional.empty()", "Una excepción", "Una lista vacía"]
    answer: 3
    explanation: "Quien la recibe puede recorrerla sin preguntar nada: simplemente no hay vueltas."
  - prompt: "¿Qué ventaja da una interfaz sealed al usarla en un switch?"
    options: ["El switch se ejecuta en paralelo", "El compilador avisa si falta un caso", "Los casos se pueden escribir en cualquier archivo del proyecto", "Permite agregar casos nuevos mientras el programa corre"]
    answer: 1
    explanation: "Como conoce todas las posibilidades, exige que estén cubiertas."
```

```codigo
id: codigo-cupones
title: "Validar un cupón"
points: 25
language: java
prompt: |
  Una tienda valida cupones. Completa:

  1. `buscar(codigo)`: devuelve `Optional<Cupon>`, sin distinguir mayúsculas de minúsculas.
  2. Una interfaz sellada `Resultado` con tres records: `Aplicado(int nuevoTotal)`, `NoExiste(String codigo)` y
     `CompraMinima(int faltante)`.
  3. `aplicar(codigo, total)`: devuelve el resultado correspondiente.
  4. `mensaje(resultado)`: un `switch` **sin** `default`.
starter: |
  import java.util.*;

  record Cupon(String codigo, int descuento, int minimo) {}

  // Resultado y sus records aquí

  public class Main {
      static final List<Cupon> CUPONES = List.of(
              new Cupon("HOLA10", 10000, 0),
              new Cupon("FIESTA", 30000, 100000));

      // buscar, aplicar y mensaje aquí

      public static void main(String[] args) {
          System.out.println(mensaje(aplicar("hola10", 50000)));
          System.out.println(mensaje(aplicar("FIESTA", 80000)));
          System.out.println(mensaje(aplicar("GRATIS", 80000)));
          System.out.println(mensaje(aplicar("FIESTA", 100000)));
      }
  }
expectedOutput: |
  Nuevo total: $40000
  Te faltan $20000 para usar este cupón
  El cupón GRATIS no existe
  Nuevo total: $70000
hints:
  - "aplicar puede empezar guardando el Optional y tratando primero el caso vacío."
  - "En el switch puedes sacar los datos directamente: case CompraMinima(int faltante) -> ..."
rubric: |
  La salida debe coincidir. Verifica: buscar con stream, equalsIgnoreCase y findFirst; interfaz sealed con tres records; aplicar no
  imprime ni usa get() sin protección (acepta isEmpty seguido de orElseThrow o get, y también map con orElse); switch sin default que
  cubre los tres casos. Penaliza devolver null, usar Strings como resultado o excepciones para casos normales.
```
