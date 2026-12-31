---
slug: polimorfismo
title: "Polimorfismo y clases abstractas"
summary: "Un mismo mensaje, distintas respuestas: la idea que hace que la POO valga la pena."
minutes: 40
---
# Muchas formas, un solo trato

Mira este código, que calcula el envío según el tipo de paquete:

```java
int costo;
if (tipo.equals("SOBRE")) {
    costo = 6000;
} else if (tipo.equals("CAJA")) {
    costo = 8000 + peso * 1500;
} else if (tipo.equals("FRAGIL")) {
    costo = 8000 + peso * 1500 + 10000;
}
```

Hoy son tres casos. El problema es que el mismo `if` aparece también donde se imprime la etiqueta, donde se calcula el tiempo y donde se asigna el camión. Agregar un tipo obliga a encontrar y cambiar **todos** esos lugares.

Con **polimorfismo**, cada tipo sabe responder por sí mismo:

```java
abstract class Paquete {
    private final int peso;

    Paquete(int peso) { this.peso = peso; }

    int getPeso() { return peso; }

    abstract int costoEnvio();              // sin cuerpo: cada hija lo define

    String etiqueta() {                     // común para todos
        return "Costo: $" + costoEnvio();
    }
}

class Sobre extends Paquete {
    Sobre() { super(0); }

    @Override
    int costoEnvio() { return 6000; }
}

class Caja extends Paquete {
    Caja(int peso) { super(peso); }

    @Override
    int costoEnvio() { return 8000 + getPeso() * 1500; }
}
```

Y quien los usa no pregunta de qué tipo son:

```java
List<Paquete> camion = List.of(new Sobre(), new Caja(3), new Caja(10));

int total = 0;
for (Paquete paquete : camion) {
    total += paquete.costoEnvio();     // cada uno responde a su manera
}
```

Si mañana aparece `PaqueteRefrigerado`, creas **una clase nueva** y este ciclo no cambia ni una letra.

## ¿Cómo sabe Java cuál método llamar?

```java
Paquete p = new Caja(3);
p.costoEnvio();      // 12500: la versión de Caja
```

Hay dos tipos en juego:

- El **tipo de la variable** (`Paquete`) decide **qué puedes llamar**. Lo revisa el compilador.
- El **tipo del objeto** (`Caja`) decide **qué versión se ejecuta**. Se resuelve al correr el programa.

```mermaid
flowchart LR
    V["Paquete p"] -->|señala| O["objeto Caja"]
    O -->|"costoEnvio()"| C["versión de Caja"]
```

## Clases abstractas

Una clase `abstract` es un molde incompleto: **no se puede crear con `new`**, porque un "paquete" a secas no existe. Puede tener:

- Métodos **abstractos**: sin cuerpo. Las hijas están obligadas a escribirlos o no compilan.
- Métodos **normales**: código que comparten todas, como `etiqueta()`.

Observa a `etiqueta()`: el padre define los pasos y las hijas completan una parte. Acabas de ver tu primer patrón de diseño, **Template Method**. 🎉

## `instanceof`: con cuidado

A veces necesitas saber el tipo real. Java lo permite así:

```java
if (p instanceof Caja caja) {
    System.out.println("Pesa " + caja.getPeso());   // caja ya es de tipo Caja
}
```

También existe el *cast* directo, `(Caja) p`, que lanza `ClassCastException` si te equivocas. Prefiere `instanceof`.

Pero si te ves escribiendo una cadena de `if (x instanceof A) ... else if (x instanceof B)`, detente: casi siempre es un método polimórfico que está pidiendo nacer.

> 🎯 **¿Entonces los `if` son malos?** No. Un `if` que aparece una sola vez está bien. El polimorfismo paga cuando la **misma pregunta sobre el tipo** se repite en varios lugares.

```quiz
id: quiz-polimorfismo
title: "Polimorfismo"
questions:
  - prompt: "Paquete p = new Caja(3); ¿Qué versión de costoEnvio() se ejecuta?"
    options: ["La de Paquete, por el tipo de la variable", "Las dos, primero la del padre", "La de Caja, por el tipo del objeto", "Ninguna: esa asignación no compila"]
    answer: 2
    explanation: "El tipo de la variable decide qué se puede llamar. El tipo del objeto decide qué versión corre."
  - prompt: "¿Qué pasa si una clase normal extiende una abstracta y no escribe el método abstracto?"
    options: ["No compila", "El método devuelve 0", "Se usa el del padre", "Falla al ejecutar"]
    answer: 0
    explanation: "El compilador exige completar el molde, o declarar la hija también como abstract."
  - prompt: "Caja tiene un método apilar() que Paquete no tiene. ¿Qué pasa con Paquete p = new Caja(3); p.apilar();?"
    options: ["Funciona, porque el objeto real es una Caja", "Lanza ClassCastException al ejecutarse", "Se ejecuta, pero no hace nada", "No compila, porque Paquete no lo declara"]
    answer: 3
    explanation: "El compilador solo mira el tipo de la variable. Por eso conviene que el padre declare lo que todos comparten."
  - prompt: "¿Cuándo aporta más el polimorfismo?"
    options: ["Cuando hay un if que solo aparece una vez", "Cuando la misma decisión por tipo se repite en varios lugares", "Cuando el programa tiene una sola clase", "Cuando se quiere que todos los métodos de una clase sean static"]
    answer: 1
    explanation: "Reemplaza decisiones repetidas por clases que responden. Para un if aislado sería complicar las cosas."
```

```codigo
id: codigo-notificaciones
title: "Notificaciones sin if"
points: 20
language: java
prompt: |
  Una app avisa a sus usuarios por distintos canales. Crea la clase abstracta `Notificacion` y tres hijas:

  - Todas tienen un `mensaje`.
  - `formatear()` es abstracto y `costo()` devuelve 0, salvo que la hija diga otra cosa.
  - `Correo`: formato `[Correo] mensaje`.
  - `Sms`: formato `[SMS] mensaje`, cortado a **20 caracteres** si es más largo. Cuesta 80.
  - `WhatsApp`: formato `[WhatsApp] mensaje`. Cuesta 40.

  No cambies el `main` y no uses `if` ni `switch` para preguntar por el tipo.
starter: |
  import java.util.List;

  // Tus clases aquí

  public class Main {
      public static void main(String[] args) {
          List<Notificacion> envios = List.of(
                  new Correo("Tu pedido fue recibido"),
                  new Sms("Tu pedido va en camino a tu casa"),
                  new WhatsApp("Tu pedido llegó"));

          int total = 0;
          for (Notificacion n : envios) {
              System.out.println(n.formatear());
              total += n.costo();
          }
          System.out.println("Costo total: $" + total);
      }
  }
expectedOutput: |
  [Correo] Tu pedido fue recibido
  [SMS] Tu pedido va en cami
  [WhatsApp] Tu pedido llegó
  Costo total: $120
hints:
  - "costo() es un método normal en la clase abstracta: Correo no necesita redefinirlo."
  - "Para cortar sin fallar con textos cortos: substring(0, Math.min(20, largo))."
rubric: |
  La salida debe coincidir. Verifica: Notificacion abstract con constructor, mensaje private con getter (o protected justificado),
  formatear abstracto y costo con valor por defecto; hijas con super y @Override; Sms no falla con mensajes de menos de 20
  caracteres; el 20 idealmente en una constante. Penaliza preguntar por el tipo o redefinir costo en Correo sin necesidad.
```

```salida
id: salida-classcast
title: "Provoca un ClassCastException"
points: 15
prompt: |
  Leer errores es una habilidad. En **IntelliJ**, crea un proyecto con las clases `Paquete`, `Sobre` y `Caja` de esta lección y
  ejecuta en el `main`:

  ```java
  Paquete p = new Sobre();
  Caja caja = (Caja) p;
  System.out.println(caja.getPeso());
  ```

  Después corrígelo usando `instanceof` para que imprima `No es una caja`.

  Pega las **dos salidas** (el error completo y la versión corregida), tu código corregido, y responde en una o dos frases:
  ¿por qué el compilador no detectó el error?
steps:
  - "Ejecuta la versión con el cast directo y copia el error"
  - "Busca en el error el nombre de la clase, el método y la línea"
  - "Corrige con instanceof y ejecuta de nuevo"
rubric: |
  Debe verse la excepción java.lang.ClassCastException, con el texto de que Sobre no puede convertirse en Caja y la línea de Main.
  La segunda salida debe ser "No es una caja". La explicación: la variable es de tipo Paquete y podría señalar una Caja, así que el
  cast es posible para el compilador; el tipo real solo se conoce al ejecutar. 70+ con el error real y la corrección. Si falta la
  explicación, máximo 80.
```
