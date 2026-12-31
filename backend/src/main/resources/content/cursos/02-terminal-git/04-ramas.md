---
slug: ramas-y-merge
title: "Ramas y merge"
summary: "Trabajar en varias ideas sin mezclar cambios y unirlas cuando estén listas."
minutes: 30
---
# Ramas

Imagina que la tienda en línea funciona y te piden agregar cupones. Te tomará tres días. Si trabajas sobre la versión que funciona, durante tres días estará a medias. Con una **rama** (*branch*) trabajas en una línea paralela y la unes cuando esté lista.

Una rama no es una copia de la carpeta. Es una **etiqueta que apunta a un commit** y avanza con cada commit nuevo. Por eso crearla es instantáneo.

```mermaid
gitGraph
    commit id: "README"
    commit id: "arepa"
    branch feature/jugo
    commit id: "jugo de lulo"
    commit id: "ajustar azucar"
    checkout main
    commit id: "corregir titulo"
    merge feature/jugo
```

## Comandos esenciales

```bash
git branch                      # lista las ramas; * marca la actual
git switch -c feature/jugo      # crea la rama y se cambia a ella
git switch main                 # vuelve a main
git merge feature/jugo          # trae a la rama actual los cambios de feature/jugo
git branch -d feature/jugo      # borra la rama ya unida
```

> En tutoriales antiguos verás `git checkout -b` en lugar de `git switch -c`. Hacen lo mismo. `switch` es más nuevo y claro, porque `checkout` servía para muchas cosas distintas.

Cuando te cambias de rama, los archivos de tu carpeta cambian para reflejarla. No se perdió nada: cada rama guarda lo suyo.

> 💡 El error más común es unir en la dirección contraria. `git merge X` trae **X hacia donde estás**. Antes de unir, confirma con `git branch` que estás en la rama que debe recibir los cambios.

## Dos formas de unir

**Fast-forward**: si `main` no avanzó mientras trabajabas, Git solo mueve la etiqueta hacia adelante.

```text
Updating 3eabccf..d844784
Fast-forward
 jugo.txt | 1 +
```

**Commit de merge**: si ambas ramas avanzaron, Git combina los cambios en un commit con dos padres. Lo ves con:

```bash
git log --oneline --graph
```

```text
*   693066a merge: combinar maíz blanco y queso
|\
| * ca1e225 feat: arepa con queso
* | e35aab4 feat: usar maíz blanco
|/
* d844784 feat: agregar jugo de lulo
```

## Nombres de ramas

Usa nombres cortos que digan el tipo de cambio y el tema:

| Prefijo | Para | Ejemplo |
|---|---|---|
| `feature/` | Funcionalidad nueva | `feature/cupones` |
| `fix/` | Corrección | `fix/calculo-envio` |
| `docs/` | Documentación | `docs/guia-instalacion` |

**Mantén las ramas cortas**, de uno a tres días. Mientras más tiempo vive una rama, más se aleja de `main` y más difícil es unirla.

## ¿Y si tengo cambios a medias?

Te piden un arreglo urgente y no quieres hacer un commit incompleto. Guárdalos por un momento con `stash`:

```bash
git stash -u       # guarda los cambios, incluidos los archivos nuevos, y limpia la carpeta
git switch main    # atiendes lo urgente y vuelves a tu rama
git stash pop      # recupera los cambios
```

```quiz
id: quiz-ramas
title: "Ramas"
questions:
  - prompt: "¿Qué es una rama en Git?"
    options: ["Una copia completa de la carpeta del proyecto", "Un repositorio independiente dentro de otro", "Una etiqueta que apunta a un commit", "Un respaldo en GitHub"]
    answer: 2
    explanation: "Por eso crear ramas es instantáneo y casi no ocupa espacio."
  - prompt: "Quieres llevar feature/cupones a main. ¿Qué haces?"
    options: ["Desde main, git merge feature/cupones", "Desde feature/cupones, git merge main", "Desde cualquier rama, git merge main", "git branch -d feature/cupones"]
    answer: 0
    explanation: "merge trae la otra rama hacia la actual, así que primero debes estar en main."
  - prompt: "¿Cuándo hace Git un fast-forward?"
    options: ["Cuando hay conflictos", "Cuando la rama que se une tiene un solo commit y ningún archivo nuevo", "Siempre que uses git switch", "Cuando la rama que recibe no avanzó desde que se creó la otra"]
    answer: 3
    explanation: "No hay nada que combinar: basta con mover la etiqueta hacia adelante."
  - prompt: "¿Por qué conviene que las ramas duren poco?"
    options: ["Porque Git las borra a los 7 días", "Porque se alejan menos de main y son más fáciles de unir y revisar", "Porque cada rama copia el proyecto completo y llena el disco del equipo", "Porque solo se permiten tres a la vez"]
    answer: 1
    explanation: "Una rama corta tiene menos cambios, menos conflictos y una revisión más rápida."
```

```diagrama
id: diagrama-ramas
title: "Dibuja el trabajo de un equipo"
points: 15
prompt: |
  Representa esta historia con un diagrama `gitGraph` de Mermaid:

  1. `main` empieza con dos commits: `inicio` y `login`.
  2. Se crea la rama `feature/carrito`, que recibe dos commits: `agregar productos` y `calcular total`.
  3. Mientras tanto aparece un error urgente: desde `main` se crea `fix/precio`, con un commit `corregir precio`, y se une a `main`.
  4. Al final, `feature/carrito` se une a `main`.

  Comandos que necesitas: `commit id: "texto"`, `branch nombre`, `checkout nombre` y `merge nombre`.
starter: |
  gitGraph
      commit id: "inicio"
      commit id: "login"
      branch feature/carrito
      commit id: "agregar productos"
rubric: |
  Debe ser un gitGraph válido con main (inicio, login), feature/carrito con dos commits, fix/precio creada desde main (con
  checkout main antes de branch) con un commit, y dos merges hacia main: primero fix/precio y después feature/carrito.
  Penaliza fuerte si los merges quedan en la rama equivocada por falta de checkout main, o si fix/precio sale de
  feature/carrito. No penalices diferencias menores en los textos.
```

```salida
id: salida-ramas
title: "Tu primera rama"
points: 20
prompt: |
  En `recetas`:

  1. Crea la rama `feature/jugo`, agrega un archivo con una receta de jugo y haz un commit.
  2. Vuelve a `main` y comprueba con `ls` que el archivo no está ahí.
  3. **Antes de unir**, haz en `main` un commit que modifique el `README.md`. Así las dos ramas habrán avanzado.
  4. Une `feature/jugo` a `main` y borra la rama.

  Pega los comandos con su salida y termina con `git log --oneline --graph`.
steps:
  - "Usa git branch para confirmar en qué rama estás antes de cada paso"
  - "Al unir, Git puede abrir un editor con el mensaje: guárdalo y ciérralo (en Vim, :wq y Enter)"
  - "Pega la salida completa"
rubric: |
  Verifica: creación de la rama, commit en ella, ls en main sin el archivo de jugo, commit en main antes de unir, merge desde
  main, borrado con git branch -d, y un grafo con bifurcación y commit de merge. Si el resultado fue Fast-forward es porque
  omitió el paso 3: explícalo y no des más de 75. Menor a 70 si no hay merge.
```
