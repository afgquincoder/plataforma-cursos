---
slug: solid-inversion-de-dependencias
title: "SOLID: inversión de dependencias"
summary: "Que las reglas del negocio manden y la tecnología obedezca. La idea detrás de las arquitecturas limpias."
minutes: 35
---
# D: ¿quién depende de quién?

En POO aprendiste a **recibir** tus dependencias por el constructor. Eso es la técnica. El principio va un paso más allá y habla de **la dirección** de las flechas.

```java
class ServicioMatriculas {
    private final MySqlMatriculas base = new MySqlMatriculas();
    private final CorreoGmail correo = new CorreoGmail();

    void matricular(String estudiante, String curso) {
        if (base.contar(curso) >= 30) {
            throw new IllegalStateException("Curso lleno");
        }
        base.insertar(estudiante, curso);
        correo.enviar(estudiante, "Quedaste en " + curso);
    }
}
```

La regla valiosa, "máximo 30 estudiantes por curso", está amarrada a MySQL y a Gmail. Para probarla necesitas una base de datos y mandas correos. Para cambiar de proveedor tienes que abrir la clase de las reglas.

## Invertir la flecha

El negocio declara **qué necesita**, con sus propias palabras:

```java
interface Matriculas {
    int cuantasHay(String curso);
    void guardar(String estudiante, String curso);
}

interface Avisos {
    void avisar(String estudiante, String mensaje);
}

class ServicioMatriculas {
    private static final int CUPO = 30;
    private final Matriculas matriculas;
    private final Avisos avisos;

    ServicioMatriculas(Matriculas matriculas, Avisos avisos) {
        this.matriculas = matriculas;
        this.avisos = avisos;
    }

    void matricular(String estudiante, String curso) {
        if (matriculas.cuantasHay(curso) >= CUPO) {
            throw new IllegalStateException("Curso lleno");
        }
        matriculas.guardar(estudiante, curso);
        avisos.avisar(estudiante, "Quedaste en " + curso);
    }
}
```

La tecnología se adapta a ese contrato:

```mermaid
flowchart LR
    subgraph Negocio
        S[ServicioMatriculas] --> M["«interface»<br/>Matriculas"]
        S --> A["«interface»<br/>Avisos"]
    end
    P[MatriculasPostgres] -.->|implementa| M
    C[AvisosPorCorreo] -.->|implementa| A
```

Antes la flecha iba del negocio a la base de datos. Ahora **la base de datos apunta al negocio**. Por eso se llama inversión.

El principio dice: los módulos importantes no deben depender de los detalles. Ambos deben depender de abstracciones. Y un detalle clave: **la interfaz le pertenece al negocio**. Se llama `Avisos` y no `ClienteSmtp`, y sus métodos no mencionan tablas, puertos ni servidores.

## ¿Y quién hace los `new`?

Alguien tiene que armar todo. Ese lugar se llama **raíz de composición**, y suele ser el `main`:

```java
public static void main(String[] args) {
    Matriculas matriculas = new MatriculasPostgres(conexion);
    Avisos avisos = new AvisosPorCorreo(servidor);
    var servicio = new ServicioMatriculas(matriculas, avisos);
}
```

Con 5 clases es fácil. Con 200, tedioso. Por eso existen los **contenedores de inyección** como el de Spring: tú declaras las clases y él hace los `new` en el orden correcto. No es magia, es este `main` automatizado.

## Lo que ganas

- **Pruebas rápidas** de las reglas, con implementaciones en memoria.
- **Decidir después.** Puedes construir las reglas antes de elegir la base de datos.
- **Cambiar piezas** sin tocar lo que importa.

Esta es la semilla de la **arquitectura hexagonal**: el negocio en el centro, con *puertos* (las interfaces), y la tecnología alrededor, con *adaptadores* (las implementaciones). Tendrás un curso completo sobre eso.

## Qué no hay que invertir

`String`, `List`, `LocalDate` o tus propios records son estables: úsalos directamente. Invierte lo que es **volátil o externo**: bases de datos, correos, pagos, archivos, el reloj, servicios de terceros.

## SOLID en la vida real

En una revisión de código nadie dice "esto viola la L". Se dice "si agregamos otro tipo hay que tocar cuatro archivos" o "no puedo probar esto sin la base de datos". Habla del **problema** y deja la sigla para la entrevista.

```quiz
id: quiz-dip
title: "Inversión de dependencias"
questions:
  - prompt: "¿Qué es lo que se invierte en este principio?"
    options: ["El orden en que se ejecutan los métodos del programa", "La herencia: el padre pasa a depender de sus hijos", "La dirección de la dependencia entre negocio y tecnología", "El orden de los parámetros en el constructor"]
    answer: 2
    explanation: "La tecnología pasa a implementar contratos definidos por el negocio, en vez de que el negocio la use directamente."
  - prompt: "¿Cuál interfaz está mejor pensada desde el negocio?"
    options: ["Pedidos, con guardar(pedido) y pendientes()", "MySqlDao, con ejecutarSql(texto)", "ClienteHttp, con post(url, json)", "TablaPedidos, con insertarFila(columnas)"]
    answer: 0
    explanation: "Habla el idioma del negocio. Las otras filtran la tecnología, así que cambiarla rompería el contrato."
  - prompt: "¿Qué hace un contenedor de inyección como el de Spring?"
    options: ["Convierte las interfaces en tablas de la base de datos", "Evita que haya que escribir constructores e interfaces", "Vigila que ninguna clase incumpla los principios SOLID", "Crea los objetos y les entrega sus dependencias"]
    answer: 3
    explanation: "Automatiza la raíz de composición: hace los new y conecta las piezas."
  - prompt: "¿Para cuál de estas dependencias NO crearías una interfaz propia?"
    options: ["El servicio de mensajes de texto", "LocalDate, para representar una fecha", "La pasarela de pagos", "El lugar donde se guardan los pedidos"]
    answer: 1
    explanation: "Es un tipo estable del lenguaje, sin efectos externos. Lo que sí conviene aislar es preguntar la hora actual."
```

```codigo
id: codigo-prestamos
title: "Una regla sin base de datos"
points: 25
language: java
prompt: |
  Una biblioteca presta máximo **3 libros** por socio. Construye:

  1. Las interfaces `Prestamos` (`cuantosTiene(socio)`, `registrar(socio, libro)`) y `Avisos` (`avisar(socio, mensaje)`).
  2. `ServicioPrestamos`, que recibe ambas y tiene `prestar(socio, libro)`. Si el socio ya tiene 3, lanza `IllegalStateException` con el
     mensaje `Límite de préstamos alcanzado` y **no registra ni avisa**.
  3. `PrestamosEnMemoria` y `AvisosEnMemoria`, para probar sin tecnología real. La segunda guarda los mensajes en una lista.

  No cambies el `main`: ya es una prueba.
starter: |
  import java.util.*;

  // Interfaces, servicio e implementaciones en memoria

  public class Main {
      static void verificar(String nombre, boolean condicion) {
          System.out.println((condicion ? "PASA  " : "FALLA ") + nombre);
      }

      public static void main(String[] args) {
          PrestamosEnMemoria prestamos = new PrestamosEnMemoria();
          AvisosEnMemoria avisos = new AvisosEnMemoria();
          ServicioPrestamos servicio = new ServicioPrestamos(prestamos, avisos);

          servicio.prestar("Ana", "Cien años de soledad");
          servicio.prestar("Ana", "La vorágine");
          servicio.prestar("Ana", "María");
          verificar("Registra tres préstamos", prestamos.cuantosTiene("Ana") == 3);
          verificar("Avisa cada préstamo", avisos.mensajes().size() == 3);

          boolean rechazado = false;
          try {
              servicio.prestar("Ana", "Delirio");
          } catch (IllegalStateException e) {
              rechazado = e.getMessage().equals("Límite de préstamos alcanzado");
          }
          verificar("Rechaza el cuarto", rechazado);
          verificar("El rechazo no registra", prestamos.cuantosTiene("Ana") == 3);
          verificar("El rechazo no avisa", avisos.mensajes().size() == 3);

          servicio.prestar("Luis", "Delirio");
          verificar("El límite es por socio", prestamos.cuantosTiene("Luis") == 1);
      }
  }
expectedOutput: |
  PASA  Registra tres préstamos
  PASA  Avisa cada préstamo
  PASA  Rechaza el cuarto
  PASA  El rechazo no registra
  PASA  El rechazo no avisa
  PASA  El límite es por socio
hints:
  - "PrestamosEnMemoria puede usar un Map<String, List<String>>."
  - "El límite es una regla del negocio: vive en el servicio y no en la implementación en memoria."
rubric: |
  Las seis verificaciones deben pasar. Verifica: ServicioPrestamos solo conoce las interfaces, recibidas por el constructor y guardadas
  en atributos private final; el límite es una constante del servicio; valida antes de registrar y avisar; los nombres de las interfaces
  no mencionan tecnología. Penaliza poner la regla en PrestamosEnMemoria o crear implementaciones con new dentro del servicio.
```
