---
slug: resolver-conflictos
title: "Resolver conflictos sin pánico"
summary: "Por qué aparecen, cómo se leen y un método para resolverlos."
minutes: 25
---
# Resolver conflictos

Un **conflicto** aparece cuando dos ramas cambiaron **la misma parte del mismo archivo** de formas distintas. Git no puede adivinar cuál es la correcta y te pide decidir. No es un error ni significa que alguien trabajó mal.

Si los cambios están en archivos distintos, o en partes separadas del mismo archivo, Git los combina solo.

## Cómo se ve

```text
Auto-merging arepa.txt
CONFLICT (content): Merge conflict in arepa.txt
Automatic merge failed; fix conflicts and then commit the result.
```

Dentro del archivo, Git deja las dos versiones con marcas:

```text
<<<<<<< HEAD
Arepa: maíz blanco, agua, sal
=======
Arepa: maíz, agua, sal, queso
>>>>>>> feature/queso
```

- Entre `<<<<<<< HEAD` y `=======` está lo que hay en **tu rama actual**.
- Entre `=======` y `>>>>>>>` está lo que viene de **la rama que estás uniendo**.

## Un método de cinco pasos

1. **Respira y mira**: `git status` lista los archivos en conflicto (*both modified*).
2. **Entiende las dos intenciones.** ¿Qué quería cada cambio? Si no lo sabes, pregúntale a quien lo hizo.
3. **Edita el archivo** hasta que quede como debe quedar. Puede ser una versión, la otra o una mezcla. Borra las tres marcas.
4. **Prueba**: compila y ejecuta. Que no haya marcas no significa que el resultado funcione.
5. **Termina**: `git add arepa.txt` y luego `git commit`.

En el ejemplo, una persona cambió el maíz y otra agregó queso. Las dos ideas son compatibles, así que la solución correcta conserva ambas:

```text
Arepa: maíz blanco, agua, sal, queso
```

> 💡 ¿Te enredaste? `git merge --abort` cancela la unión y deja todo como estaba antes de empezar.

IntelliJ y VS Code muestran las versiones lado a lado con botones para aceptarlas. Son cómodos, pero "aceptar todo lo mío" sin leer es la forma más común de borrar el trabajo de otra persona.

## Conflictos que Git no ve

Supón que en una rama alguien cambia el nombre del método `calcularTotal` a `calcularTotalConIva`, y en otra alguien agrega una llamada a `calcularTotal` en otro archivo. Git une todo sin quejarse, pero el proyecto **no compila**. Por eso se compila y se prueba después de cada unión.

## Cómo tener menos conflictos

- Ramas cortas y commits pequeños.
- Trae los cambios de `main` a tu rama con frecuencia: estando en tu rama, `git merge main`.
- No cambies el formato de archivos completos junto con un cambio de lógica.
- Conversen antes de que dos personas modifiquen lo mismo.

```quiz
id: quiz-conflictos
title: "Conflictos"
questions:
  - prompt: "¿Cuándo aparece un conflicto?"
    options: ["Siempre que dos personas suben cambios al mismo repositorio el mismo día", "Cuando dos ramas cambian de forma distinta la misma parte de un archivo", "Cuando una rama tiene muchos commits", "Cuando dos ramas crean archivos con nombres diferentes"]
    answer: 1
    explanation: "Si los cambios están en partes distintas, Git los combina sin preguntar."
  - prompt: "Durante un merge, ¿qué está entre <<<<<<< HEAD y =======?"
    options: ["Lo que se va a borrar", "La versión original de las dos", "Lo que viene de la rama que estás uniendo", "Lo que hay en tu rama actual"]
    answer: 3
    explanation: "HEAD es donde estás. Lo de la otra rama está después de =======."
  - prompt: "Quieres cancelar un merge con conflictos y volver al punto anterior. ¿Qué usas?"
    options: ["git merge --abort", "git add .", "git commit", "git branch -d"]
    answer: 0
    explanation: "Deja la rama como estaba antes de iniciar la unión."
  - prompt: "Git unió dos ramas sin conflictos. ¿Puedes asegurar que el programa funciona?"
    options: ["Sí, Git revisa que compile", "Sí, porque sin conflictos el código es compatible", "No, hay que compilar y probar", "No, siempre queda una marca oculta"]
    answer: 2
    explanation: "Git compara texto y no entiende el código. Un método renombrado en una rama y usado en otra no genera conflicto."
```

```salida
id: salida-conflicto
title: "Provoca y resuelve un conflicto"
points: 25
prompt: |
  En `recetas`, provoca un conflicto a propósito:

  1. Crea la rama `feature/version-a` y cambia **una línea** de una receta. Haz commit.
  2. Vuelve a `main`, cambia **esa misma línea** de otra manera y haz commit.
  3. Une `feature/version-a`: aparecerá el conflicto.
  4. Resuélvelo conservando lo mejor de los dos cambios.

  Pega: el mensaje de conflicto, el archivo con las marcas (`cat archivo`), el archivo ya resuelto y
  `git log --oneline --graph`. Agrega una frase que explique qué decidiste y por qué.
steps:
  - "Confirma con git branch dónde estás antes de cada cambio"
  - "Muestra el archivo antes y después de resolverlo"
  - "Termina con git add y git commit"
rubric: |
  Debe verse el mensaje CONFLICT, el archivo con las tres marcas, el archivo final sin ninguna marca y con un contenido
  coherente, y un grafo con commit de merge. Debe incluir una explicación de la decisión. Menor a 70 si quedaron marcas en el
  resultado o si no hubo conflicto real. Si eligió una sola versión está bien si lo justifica.
```
