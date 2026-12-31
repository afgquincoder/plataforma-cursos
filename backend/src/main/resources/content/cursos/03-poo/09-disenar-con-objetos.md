---
slug: disenar-con-objetos
title: "De un enunciado a un buen diseño"
summary: "Un método paso a paso para convertir requisitos en clases, y las señales de que un diseño va mal."
minutes: 40
---
# Ya sabes las piezas. ¿Cómo se arma?

Conocer `interface` y `extends` no te hace buen diseñador, igual que tener martillo no te hace carpintero. Esta lección es sobre **decidir**.

## Un método en cinco pasos

Tomemos un caso: *"Un gimnasio vende planes mensuales y trimestrales. Un socio puede entrar si su plan está vigente. Cada entrada queda registrada. Los socios nuevos tienen un día de prueba."*

**1. Subraya sustantivos y verbos.** Gimnasio, plan, socio, entrada, día de prueba. Vender, entrar, registrar.

**2. Decide qué es cada cosa.**

| Concepto | ¿Qué es? | En Java |
|---|---|---|
| Socio | Entidad: tiene identidad y cambia | `class` |
| Tipo de plan | Lista cerrada con datos | `enum` con los días |
| Entrada | Un hecho que ya pasó y no cambia | `record` |
| Día de prueba | Un plan de 1 día | Otro valor del `enum` |

Mira el último: parecía otra clase, y resultó ser **un dato**. Encontrar esas simplificaciones es diseñar.

**3. Escribe las reglas y dales dueño.** "Solo entra si el plan está vigente". ¿Quién tiene los datos para saberlo? El socio, que conoce su plan y su vencimiento. Entonces la regla va ahí: `socio.puedeEntrar(hoy)`.

**4. Dibuja las relaciones.**

```mermaid
classDiagram
    class Gimnasio {
        +registrarEntrada(socio, hoy)
    }
    class Socio {
        -String nombre
        -LocalDate vence
        +comprar(plan, hoy)
        +puedeEntrar(hoy) boolean
    }
    class Plan {
        <<enumeration>>
        PRUEBA
        MENSUAL
        TRIMESTRAL
    }
    Gimnasio "1" --> "*" Socio
    Gimnasio "1" *-- "*" Entrada
    Socio ..> Plan
```

**5. Pruébalo con una historia.** "Ana compra el mensual, entra hoy, y vuelve en 40 días". Recorre el diagrama con el dedo. Si en algún paso no sabes a quién pedirle algo, falta una pieza.

## Dos medidas: cohesión y acoplamiento

- **Cohesión:** qué tanto lo que hay dentro de una clase habla de lo mismo. Queremos **alta**.
- **Acoplamiento:** qué tanto una clase depende de los detalles de otras. Queremos **bajo**.

Una prueba rápida de cohesión: describe la clase en una frase **sin usar "y"**. "Calcula el total del pedido **y** manda el correo **y** genera el PDF" son tres clases disfrazadas de una.

Para el acoplamiento, pregúntate: **si cambio esto, ¿cuántos archivos debo tocar?**

## Señales de alarma

| Señal | Qué suele pasar | Qué hacer |
|---|---|---|
| Clase `Gestor`, `Manager` o `Utils` de 800 líneas | Hace de todo | Sacar clases por responsabilidad |
| Clases con solo getters y setters | La lógica vive en otra parte | Mover el comportamiento a los datos |
| El mismo `switch` en varios lugares | Falta polimorfismo | Un método por tipo |
| Métodos con 6 parámetros | Hay un concepto sin nombre | Agruparlos en un `record` |
| `String tipo`, `int estado` | Valores sin control | Un `enum` o un `record` |
| Herencia de 4 niveles | Se heredó para reutilizar | Composición |

A estas señales se les llama ***code smells***, "malos olores": no son errores, pero invitan a revisar.

## No diseñes de más

El error contrario también existe: 14 clases, 6 interfaces y una fábrica para sumar dos números. Dos principios para mantener los pies en la tierra:

- **YAGNI** (*You Aren't Gonna Need It*): no construyas lo que nadie ha pedido.
- **KISS** (*Keep It Simple*): entre dos diseños que funcionan, gana el que se explica más rápido.

El mejor momento para agregar una abstracción es cuando aparece **el segundo o tercer caso real**, no cuando te lo imaginas. Mejorar el diseño de algo que ya funciona, sin cambiar lo que hace, se llama **refactorizar**, y es parte normal del trabajo.

```quiz
id: quiz-diseno
title: "Decisiones de diseño"
questions:
  - prompt: "Una clase calcula nómina, genera el PDF y lo envía por correo. ¿Qué problema tiene?"
    options: ["Acoplamiento demasiado bajo", "Cohesión baja", "Falta de herencia", "Exceso de interfaces"]
    answer: 1
    explanation: "Junta tres responsabilidades sin relación. Cambiar el diseño del PDF no debería poner en riesgo la nómina."
  - prompt: "crearEnvio(calle, numero, ciudad, departamento, codigoPostal, pais). ¿Qué mejora aplicarías primero?"
    options: ["Pasar los datos en un arreglo de String", "Convertir los parámetros en atributos static", "Dividirlo en seis métodos distintos", "Agrupar los datos en un record Direccion"]
    answer: 3
    explanation: "Esos seis datos son un concepto que ya existe en el negocio: solo faltaba darle nombre."
  - prompt: "Solo existe un tipo de reporte y nadie ha pedido otro. ¿Creas una interfaz Reporte?"
    options: ["No todavía: espera a que exista un segundo caso real", "Sí: toda clase debe tener su interfaz correspondiente", "Sí: agregarla después obligaría a reescribir el sistema", "No: las interfaces solo sirven para librerías externas"]
    answer: 0
    explanation: "Es YAGNI. Con un buen diseño, extraer la interfaz después toma minutos."
  - prompt: "¿Dónde pondrías la regla un socio entra solo si su plan está vigente?"
    options: ["En la pantalla que muestra el torniquete", "En Main, junto a las demás reglas del sistema", "En Socio, que conoce la fecha de vencimiento", "En Entrada, que guarda la hora de ingreso"]
    answer: 2
    explanation: "La regla vive con los datos que necesita, y así sirve para el torniquete, la app y la recepción."
```

```codigo
id: codigo-refactor
title: "Refactoriza sin cambiar el resultado"
points: 25
language: java
prompt: |
  Este código **funciona**, pero huele mal. Mejora su diseño sin cambiar ni una letra de la salida.

  Mínimo: elimina los arreglos paralelos, los tipos como `String` y el cálculo mezclado con la impresión. Tú decides las clases.
  Antes de empezar, ejecútalo para ver la salida que debes conservar.
starter: |
  public class Main {
      public static void main(String[] args) {
          String[] n = {"Ana", "Luis", "Marta"};
          String[] t = {"MENSUAL", "TRIMESTRAL", "MENSUAL"};
          boolean[] e = {true, false, false};
          int total = 0;
          for (int i = 0; i < n.length; i++) {
              int p = 0;
              if (t[i].equals("MENSUAL")) {
                  p = 90000;
              } else if (t[i].equals("TRIMESTRAL")) {
                  p = 240000;
              }
              if (e[i]) {
                  p = p - p * 15 / 100;
              }
              System.out.println(n[i] + " paga $" + p);
              total = total + p;
          }
          System.out.println("Total: $" + total);
      }
  }
expectedOutput: |
  Ana paga $76500
  Luis paga $240000
  Marta paga $90000
  Total: $406500
hints:
  - "¿Qué significa cada letra? Empieza por poner nombres: n es nombre, t es tipo de plan, e es estudiante."
  - "Un enum Plan con su precio elimina el if. Un record o clase Socio junta los tres arreglos."
rubric: |
  La salida debe ser idéntica. Evalúa el diseño: enum Plan con precio en lugar de Strings; Socio como record o clase con nombre, plan y
  si es estudiante; el pago calculado en un método de Socio que no imprime; constante para el 15 %; nombres claros; main corto.
  Penaliza tanto dejar los arreglos paralelos como sobrediseñar (fábricas o interfaces con una sola implementación). 70+ si elimina
  los tres problemas mínimos.
```

```caso
id: caso-diseno-veterinaria
title: "Diseña el sistema de una veterinaria"
points: 30
minWords: 120
prompt: |
  Una veterinaria te cuenta: *"Atendemos perros, gatos y aves. Cada mascota tiene un dueño, y un dueño puede traer varias. Agendamos
  consultas, vacunas y cirugías. Las tres tienen precio, pero el de la cirugía depende del peso y el de la vacuna del laboratorio.
  Al terminar se genera una factura. Más adelante quizá abramos otra sede."*

  Describe tu diseño:

  1. Qué clases, records, enums o interfaces tendría, y **por qué** cada uno es lo que es.
  2. Perro, gato y ave: ¿herencia, enum u otra cosa? Justifica.
  3. ¿Dónde vive el cálculo del precio y cómo agregarías "peluquería" mañana?
  4. ¿Qué harías hoy sobre la segunda sede?
rubric: |
  No hay una única respuesta: evalúa la justificación. (1) Dueno, Mascota, Cita o servicio, Factura con el tipo de construcción
  adecuado; (2) lo más sólido es un enum Especie, porque el enunciado no da comportamiento distinto; acepta herencia solo si da un
  comportamiento diferente concreto; (3) polimorfismo: interfaz o clase abstracta Servicio con precio(), una clase por servicio, y
  peluquería como clase nueva sin tocar la factura; (4) no construir nada aún (YAGNI), tal vez evitar decisiones que lo impidan.
  70+ si justifica bien (2) y (3). Penaliza listas de clases sin explicación.
```
