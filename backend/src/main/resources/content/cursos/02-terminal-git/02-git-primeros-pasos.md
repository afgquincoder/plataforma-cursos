---
slug: git-primeros-pasos
title: "Git: tus primeros commits"
summary: "Qué problema resuelve Git, las tres zonas y el ciclo editar, preparar y confirmar."
minutes: 30
---
# Git: tus primeros commits

¿Has tenido archivos como `trabajo-final.docx`, `trabajo-final-2.docx` y `trabajo-final-AHORA-SI.docx`? **Git** resuelve ese problema: guarda la historia de una carpeta para que puedas saber qué cambió, cuándo, quién lo hizo y volver atrás.

**Git no es GitHub.** Git es el programa que corre en tu computador. GitHub es un sitio web donde se publican repositorios de Git. Puedes usar Git sin internet y sin GitHub.

## Conceptos base

- **Repositorio**: una carpeta cuya historia guarda Git. Esa historia vive en una subcarpeta oculta llamada `.git`. Si la borras, pierdes la historia.
- **Commit**: una foto del proyecto en un momento, con autor, fecha y un mensaje. Cada uno tiene un identificador, como `3eabccf`.

## Las tres zonas

Esto es lo que más confunde al empezar, y entenderlo hace fácil todo lo demás:

```mermaid
flowchart LR
    A["Carpeta de trabajo<br/>(lo que editas)"] -->|git add| B["Área de preparación<br/>(staging)"]
    B -->|git commit| C["Repositorio<br/>(historia)"]
```

Imagina que vas a tomar una foto de grupo. La **carpeta de trabajo** es toda la gente en el salón. Con `git add` eliges quién entra al encuadre. Con `git commit` tomas la foto.

¿Por qué existe la zona intermedia? Porque a veces cambias cinco archivos, pero solo dos pertenecen a la misma idea. Preparas esos dos, haces un commit, y luego haces otro con el resto.

## El ciclo diario

```bash
mkdir recetas
cd recetas
git init                       # convierte la carpeta en repositorio
echo "# Recetas" > README.md
git status                     # ¿qué ve Git?
```

```text
On branch main

No commits yet

Untracked files:
  (use "git add <file>..." to include in what will be committed)
	README.md
```

*Untracked* significa que Git ve el archivo, pero todavía no lo sigue. Lo preparas y confirmas:

```bash
git add README.md
git commit -m "docs: agregar README"
git log --oneline
```

```text
358dc4f docs: agregar README
```

> 💡 Ejecuta `git status` todo el tiempo. No cambia nada y casi siempre te sugiere el siguiente comando.

## Los estados de un archivo

| Estado | Qué significa | Cómo pasa al siguiente |
|---|---|---|
| *Untracked* | Es nuevo y Git no lo sigue | `git add` |
| *Modified* | Cambió desde el último commit | `git add` |
| *Staged* | Está listo para el próximo commit | `git commit` |
| *Committed* | Está guardado en la historia | Editarlo de nuevo |

`git add archivo` prepara uno y `git add .` prepara todo lo de la carpeta. Antes de usar el punto, mira `git status` para no incluir algo por accidente.

## Mensajes que ayudan

Un mensaje debe explicar **qué cambia**, para alguien que no estaba contigo (incluido tú en seis meses):

| ❌ Evita | ✅ Prefiere |
|---|---|
| `cambios` | `feat: agregar receta de arepa` |
| `arreglo` | `fix: corregir cantidad de sal` |
| `asdf` | `docs: explicar cómo medir el agua` |

Los prefijos `feat`, `fix` y `docs` son de una convención muy usada, *Conventional Commits*. La verás completa más adelante.

```quiz
id: quiz-git-primeros-pasos
title: "Primeros commits"
questions:
  - prompt: "¿Cuál es la diferencia entre Git y GitHub?"
    options: ["Son dos nombres para lo mismo", "GitHub es la versión de Git que funciona en internet y Git es la gratuita", "Git guarda la historia en tu equipo; GitHub aloja repositorios en internet", "Git solo sirve si hay conexión con GitHub"]
    answer: 2
    explanation: "Git funciona sin internet. GitHub, GitLab y Bitbucket son servicios para compartir repositorios."
  - prompt: "Editaste A.java y B.java, pero ejecutaste solo git add A.java. ¿Qué guarda git commit?"
    options: ["Solo A.java", "Los dos archivos", "Solo B.java", "Nada, porque falta uno"]
    answer: 0
    explanation: "El commit guarda lo que está en el área de preparación. B.java queda como modificado para otro commit."
  - prompt: "¿Qué hace git status?"
    options: ["Guarda los cambios", "Sube los cambios", "Descarta los cambios que no están preparados", "Muestra el estado sin modificar nada"]
    answer: 3
    explanation: "Solo informa. Por eso puedes ejecutarlo cuando quieras."
  - prompt: "¿Qué pasa si borras la carpeta .git?"
    options: ["Git la vuelve a crear con todo", "Pierdes la historia local, pero quedan tus archivos actuales", "Se borran la historia local y también todos los archivos del proyecto", "Se borra el repositorio de GitHub"]
    answer: 1
    explanation: "La historia vive en .git. Los archivos que ves en la carpeta siguen ahí."
```

```salida
id: salida-primer-repo
title: "Crea tu primer repositorio"
points: 20
prompt: |
  Crea un repositorio llamado `recetas` y haz **tres commits**:

  1. Un `README.md` con el título y una frase que explique el proyecto.
  2. Un archivo con una receta que te guste.
  3. Una mejora a esa receta (agrega o cambia una línea).

  Pega la salida de estos comandos:

  ```bash
  git log --oneline
  git status
  ```
steps:
  - "Crea la carpeta y ejecuta git init"
  - "Haz cada cambio, revísalo con git status, prepáralo y confírmalo"
  - "Ejecuta los dos comandos finales y pega la salida"
rubric: |
  Debe haber al menos tres commits en git log --oneline con mensajes descriptivos y un git status limpio ("nothing to commit,
  working tree clean", o su traducción). Valora un mensaje por idea y el uso de prefijos (feat, docs, fix), pero no los exijas.
  Menor a 70 si hay menos de tres commits. Penaliza mensajes como "cambios" o "commit 1" y explica cómo mejorarlos.
```
