---
slug: historial-y-deshacer
title: "Revisar la historia y deshacer errores"
summary: "diff, log, restore, revert y reset: qué comando usar según lo que quieras deshacer."
minutes: 30
---
# Revisar la historia y deshacer errores

La gran ventaja de Git es que puedes equivocarte con tranquilidad. Para eso necesitas saber mirar y saber deshacer.

## Mirar antes de actuar

```bash
git diff               # cambios que aún no has preparado
git diff --staged      # cambios preparados para el próximo commit
git log --oneline      # historia resumida
git show 3eabccf       # qué cambió en un commit
```

Un `diff` se lee así:

```text
diff --git a/arepa.txt b/arepa.txt
@@ -1 +1,2 @@
 Arepa: maíz, agua, sal
+Sal: 1 cucharadita
```

Las líneas con `+` se agregaron, las que tienen `-` se quitaron y las demás son contexto. Modificar una línea aparece como quitar la vieja y agregar la nueva.

> 💡 Si `git log` llena la pantalla y no puedes salir, presiona **q**.

## ¿Qué quieres deshacer?

```mermaid
flowchart TD
    A{"¿Ya hiciste commit?"} -- No --> B{"¿Ya hiciste git add?"}
    B -- No --> C["git restore archivo<br/>⚠️ pierde lo editado"]
    B -- Sí --> D["git restore --staged archivo<br/>conserva lo editado"]
    A -- Sí --> E{"¿Ya lo subiste<br/>o lo compartiste?"}
    E -- Sí --> F["git revert commit<br/>crea un commit contrario"]
    E -- No --> G["git reset --soft HEAD~1<br/>o git commit --amend"]
```

### Antes del commit

```bash
git restore --staged arepa.txt   # lo saca del área de preparación; tu edición sigue ahí
git restore arepa.txt            # descarta tu edición y vuelve al último commit
```

> ⚠️ `git restore archivo` borra cambios que nunca guardaste en un commit. Git no puede recuperarlos.

### Después del commit, si no lo has compartido

```bash
git commit --amend -m "feat: agregar receta de arepa de queso"   # corrige el último commit
git reset --soft HEAD~1     # quita el último commit y deja los cambios preparados
```

`HEAD` es el commit donde estás. `HEAD~1` es el anterior.

`git reset` tiene tres modos:

| Modo | El commit | Tus cambios |
|---|---|---|
| `--soft` | Se quita | Quedan preparados |
| `--mixed` (por defecto) | Se quita | Quedan en la carpeta, sin preparar |
| `--hard` | Se quita | **Se borran** |

### Después de compartirlo

```bash
git revert 3eabccf
```

`revert` no borra nada: crea un commit nuevo que hace lo contrario. La historia queda completa y tus compañeros no tienen problemas.

> **Regla de oro:** no reescribas (`reset`, `amend`, `rebase`) commits que otras personas ya descargaron. Para esos, usa `revert`.

## La red de seguridad: reflog

¿Hiciste `reset --hard` y perdiste un commit? Git recuerda por dónde pasaste:

```bash
git reflog
```

```text
e35aab4 HEAD@{0}: reset: moving to HEAD~1
693066a HEAD@{1}: commit: feat: arepa con queso
```

Con `git reset --hard 693066a` vuelves a ese commit. Esto funciona con lo que llegó a estar en un commit, así que **haz commits pequeños y seguidos**.

```quiz
id: quiz-deshacer
title: "Deshacer con criterio"
questions:
  - prompt: "Un commit con un error ya está en GitHub y tu equipo lo descargó. ¿Qué usas?"
    options: ["git reset --hard HEAD~1", "git revert", "git commit --amend", "Borrar la carpeta .git"]
    answer: 1
    explanation: "revert agrega un commit que lo contrarresta, sin reescribir la historia que otros ya tienen."
  - prompt: "Preparaste un archivo por error y quieres sacarlo del próximo commit sin perder lo editado. ¿Qué usas?"
    options: ["git restore --staged archivo", "git restore archivo", "git reset --hard", "rm archivo"]
    answer: 0
    explanation: "Con --staged solo sale del área de preparación. Sin esa opción se descarta la edición."
  - prompt: "¿Cuál de estos comandos puede borrar trabajo que nunca estuvo en un commit?"
    options: ["git revert HEAD", "git log", "git reset --hard", "git reset --soft HEAD~1"]
    answer: 2
    explanation: "--hard deja la carpeta igual al commit indicado y descarta las ediciones de los archivos que Git sigue."
  - prompt: "¿Qué muestra git diff --staged?"
    options: ["Los commits de otra rama", "Los archivos sin seguimiento", "Los cambios que todavía no has preparado", "Lo que entrará en el próximo commit"]
    answer: 3
    explanation: "Compara el área de preparación con el último commit. Es la mejor revisión antes de confirmar."
```

```salida
id: salida-deshacer
title: "Rompe y repara"
points: 20
prompt: |
  En tu repositorio `recetas`:

  1. Modifica un archivo y mira el cambio con `git diff`. Luego descártalo con `git restore`.
  2. Modifica el archivo otra vez, prepáralo con `git add` y sácalo con `git restore --staged`.
  3. Haz un commit con un cambio equivocado a propósito y deshazlo con `git revert HEAD --no-edit`.

  Pega los comandos, sus salidas y el resultado final de `git log --oneline`.
steps:
  - "Ejecuta git status después de cada paso para ver qué cambió"
  - "Si se abre un editor que no conoces (Vim), escribe :q! y presiona Enter para salir"
  - "Pega toda la salida"
rubric: |
  Verifica: (1) un git diff con el cambio y el restore posterior; (2) git restore --staged, idealmente con git status que
  muestre el archivo modificado pero sin preparar; (3) en el log, el commit equivocado y encima un commit que empieza por
  Revert. 70+ si están el revert y al menos uno de los otros dos. Si usó reset en vez de revert, explica la diferencia y
  cuándo conviene cada uno.
```

```caso
id: caso-commit-equivocado
title: "El commit que rompió la tienda"
points: 20
minWords: 80
prompt: |
  Son las 4 p. m. Un compañero descubre que tu commit de esta mañana, que ya está en la rama principal, hace fallar el
  cálculo del envío. Desde entonces otras dos personas subieron commits encima del tuyo. Alguien propone:
  "Haz `git reset --hard` a la versión de ayer y sube eso a la fuerza".

  Responde: ¿qué problemas trae esa propuesta? ¿Qué harías tú, paso a paso y con qué comandos? ¿Cómo evitarías que se repita?
rubric: |
  Evalúa: (1) explica que el reset a la versión de ayer con push forzado elimina el trabajo de las otras dos personas y
  reescribe historia compartida; (2) propone git revert de su commit específico (identificándolo con git log), probar y
  subir de forma normal; (3) propone prevención: pruebas automáticas, Pull Requests con revisión, commits pequeños.
  70+ si cubre bien (1) y (2). Valora que avise al equipo y que considere conflictos al revertir.
```
