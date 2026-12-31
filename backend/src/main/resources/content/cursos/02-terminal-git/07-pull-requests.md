---
slug: pull-requests
title: "Pull Requests y trabajo en equipo"
summary: "El flujo que usan los equipos reales: rama, Pull Request, revisión y merge."
minutes: 35
---
# Pull Requests

En un equipo casi nadie sube cambios directo a `main`. Cada cambio pasa por un **Pull Request** (PR): una propuesta que dice "esto cambié, revísenlo antes de unirlo". En GitLab se llama *Merge Request*.

```mermaid
flowchart LR
    A[Crear rama] --> B[Hacer commits]
    B --> C[git push]
    C --> D[Abrir PR]
    D --> E{Revisión y<br/>pruebas}
    E -- Piden cambios --> B
    E -- Aprobado --> F[Merge a main]
    F --> G[Borrar la rama]
```

## Paso a paso

```bash
git switch main
git pull                              # parte de la versión más reciente
git switch -c feature/buscar-recetas
# ... editas y haces commits ...
git push -u origin feature/buscar-recetas
```

Al subirla, GitHub muestra el botón **Compare & pull request**. Después del merge:

```bash
git switch main
git pull
git branch -d feature/buscar-recetas
```

> Si en GitHub elegiste **Squash and merge**, Git puede decir que la rama no está unida, porque sus commits se fundieron en uno nuevo. Confirma que el PR aparece como *Merged* y bórrala con `git branch -D`.

## Un buen PR

- **Pequeño**: si supera unas 300 o 400 líneas, intenta dividirlo. Nadie revisa bien 2.000 líneas.
- **De un solo tema**: no mezcles una función nueva con un cambio de formato.
- **Bien explicado**: qué cambia, por qué y cómo probarlo.

```text
## Qué cambia
Agrega un buscador de recetas por ingrediente.

## Por qué
Con más de 20 recetas ya era difícil encontrar una.

## Cómo probarlo
1. Ejecuta el programa y elige "Buscar".
2. Escribe "queso": deben salir 2 recetas.
```

Si escribes `Closes #12` en la descripción, GitHub cierra el *issue* 12 cuando el PR se une a la rama principal.

## Conventional Commits

Es una convención para que los mensajes digan de qué tipo es el cambio:

```text
tipo(alcance opcional): descripción corta en presente
```

| Tipo | Para |
|---|---|
| `feat` | Funcionalidad nueva |
| `fix` | Corrección de un error |
| `docs` | Documentación |
| `refactor` | Mejora interna sin cambiar el comportamiento |
| `test` | Pruebas |
| `chore` | Mantenimiento: dependencias, configuración |

Un `!` avisa que el cambio rompe la compatibilidad: `feat(api)!: cambiar formato de fechas`.

## Revisar con respeto

El objetivo es mejorar el código, no juzgar a quien lo escribió.

| ❌ Evita | ✅ Prefiere |
|---|---|
| "Esto está mal" | "Si la lista llega vacía, aquí falla. ¿Agregamos una validación?" |
| "¿Por qué hiciste eso?" | "No entendí este caso, ¿me cuentas la razón?" |
| Corregir solo detalles de estilo | Empezar por errores, seguridad y claridad |

Si te revisan a ti, no lo tomes como algo personal: responde cada comentario, haz el cambio o explica por qué no.

## Proteger main

En **Settings → Rules** de un repositorio público puedes exigir que todo cambio llegue por PR y con las pruebas aprobadas. Así un `push` directo a `main` se rechaza aunque alguien lo intente por accidente.

```quiz
id: quiz-pull-requests
title: "Pull Requests"
questions:
  - prompt: "¿Para qué sirve principalmente un Pull Request?"
    options: ["Para que un cambio se revise antes de unirlo", "Para descargar un repositorio", "Para guardar una copia de seguridad del código", "Para borrar una rama"]
    answer: 0
    explanation: "Es una propuesta de cambio con espacio para revisarla y ejecutar pruebas."
  - prompt: "Corregiste un error en el cálculo del IVA. ¿Qué mensaje sigue Conventional Commits?"
    options: ["feat: iva", "Arreglo del IVA!!!", "chore: cambios varios en los cálculos", "fix: corregir redondeo del IVA"]
    answer: 3
    explanation: "fix es para corregir errores, seguido de una descripción concreta."
  - prompt: "¿Cuál es el mejor comentario de revisión?"
    options: ["Esto no me gusta", "Si el monto es null, esta línea lanza un error. ¿Lo validamos antes?", "¿Quién escribió esto?", "Yo lo haría distinto. En mi equipo anterior esto se escribía de otra manera y quedaba mejor"]
    answer: 1
    explanation: "Señala un problema concreto, explica la consecuencia y propone una salida."
  - prompt: "Antes de crear una rama nueva desde main, ¿qué conviene hacer?"
    options: ["git push --force", "Borrar main", "git pull en main", "git stash pop"]
    answer: 2
    explanation: "Así partes de la versión más reciente y tendrás menos conflictos."
```

```salida
id: salida-pull-request
title: "Abre tu primer Pull Request"
points: 30
prompt: |
  En tu repositorio `recetas` de GitHub:

  1. Crea una rama con un nombre claro y haz **al menos dos commits** con Conventional Commits.
  2. Súbela y abre un Pull Request con las secciones "Qué cambia", "Por qué" y "Cómo probarlo".
  3. Revisa tu propio PR en la pestaña **Files changed** y deja al menos un comentario.
  4. Únelo, actualiza tu `main` local y borra la rama.

  Pega: el enlace al PR, su descripción, el comentario que dejaste y la salida de `git log --oneline -5` en `main` actualizado.
steps:
  - "Parte de main actualizado con git pull"
  - "Sube la rama con git push -u origin nombre-de-la-rama"
  - "Después de unirlo, ejecuta git switch main y git pull"
rubric: |
  Verifica: enlace a un PR de GitHub, descripción con qué, por qué y cómo probarlo (concreta, no genérica), un comentario de
  revisión útil, y un log con los commits o con el commit de merge/squash. Los mensajes deben seguir Conventional Commits. No
  puedes abrir el enlace: evalúa lo pegado. 70+ si hay PR con descripción completa y evidencia del merge. Penaliza
  descripciones de una palabra.
```

```caso
id: caso-code-review
title: "Haz un code review"
points: 20
minWords: 80
prompt: |
  Una compañera que lleva dos semanas en el equipo abre un PR titulado "cambios". No tiene descripción y modifica 25 archivos:
  agrega la búsqueda de productos, cambia el formato de todo el proyecto e incluye este método:

  ```java
  static double calcularDescuento(double total, String tipo) {
      if (tipo == "VIP") {
          return total * 0.2;
      }
      return 0;
  }
  ```

  Escribe tu revisión: qué comentarías sobre el código, qué le pedirías sobre el PR y cómo se lo dirías para que quiera seguir
  aprendiendo.
rubric: |
  Evalúa: (1) detecta que los String se comparan con equals y no con == y explica por qué falla; (2) pide separar el formato
  de la funcionalidad y dividir el PR; (3) pide un título y una descripción útiles; (4) tono respetuoso, específico y con
  sugerencias, idealmente reconociendo algo bueno. Bonus por mencionar el número mágico 0.2, una prueba o el caso null.
  70+ si cubre (1), (4) y al menos uno de (2) o (3).
```
