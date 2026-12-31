---
slug: github-y-remotos
title: "GitHub: publica y sincroniza tu código"
summary: "Remotos, clone, push, pull y fetch, y cómo identificarte de forma segura."
minutes: 35
---
# GitHub

Hasta ahora tu historia vive solo en tu computador. Si el disco falla, se pierde. **GitHub** guarda una copia en internet, permite trabajar en equipo y es tu **portafolio**: muchos reclutadores lo miran antes que la hoja de vida.

## Remotos

Un **remoto** es la dirección de otra copia del repositorio. Al principal se le llama `origin` por costumbre.

```mermaid
flowchart LR
    A[Tu computador] -->|git push| B[(GitHub<br/>origin)]
    B -->|git pull| A
    B -->|git clone| C[Otro computador]
```

| Comando | Qué hace |
|---|---|
| `git clone <url>` | Descarga un repositorio completo por primera vez |
| `git push` | Sube tus commits |
| `git fetch` | Descarga los commits nuevos sin tocar tus archivos |
| `git pull` | Hace `fetch` y además los une a tu rama actual |
| `git remote -v` | Muestra a dónde apunta `origin` |

## Publicar un repositorio que ya existe

1. En GitHub, crea un repositorio nuevo con el botón **New**. Déjalo **vacío**: sin README ni licencia, porque ya tienes historia local.
2. Conecta y sube:

```bash
git remote add origin https://github.com/tu-usuario/recetas.git
git push -u origin main
```

La opción `-u` deja conectada tu rama con la de GitHub. Desde entonces basta con `git push`.

## Identificarte

GitHub **no acepta la contraseña de tu cuenta** en la terminal. Hay dos caminos:

- **HTTPS con el navegador** (recomendado para empezar): en Windows, Git incluye *Git Credential Manager*. En el primer `push` se abre el navegador, autorizas y queda guardado. En macOS y Linux puedes instalar [GitHub CLI](https://cli.github.com) y ejecutar `gh auth login`.
- **SSH**: creas un par de llaves. La **pública** se registra en GitHub y la **privada** nunca sale de tu computador. La [guía oficial](https://docs.github.com/es/authentication/connecting-to-github-with-ssh) explica cada paso.

> 🔒 Activa la **verificación en dos pasos** en GitHub y guarda los códigos de recuperación. Quien entra a tu cuenta puede cambiar tu código.

## Cuando el push es rechazado

```text
! [rejected]        main -> main (fetch first)
```

Significa que en GitHub hay commits que tú no tienes. No lo fuerces. Descárgalos, resuelve si hay conflictos y vuelve a subir:

```bash
git pull
git push
```

La primera vez que tu rama y la de GitHub hayan avanzado por separado, Git te pedirá elegir cómo combinarlas. Para empezar, usa merge:

```bash
git config --global pull.rebase false
```

> ⚠️ `git push --force` reemplaza la historia de GitHub por la tuya y puede borrar el trabajo de otras personas. No lo uses en ramas compartidas.

## Un README que abre puertas

GitHub muestra `README.md` en la portada del repositorio. Debe responder rápido:

1. **Qué es** y qué problema resuelve, en una o dos frases.
2. **Cómo se ve**: una captura o un ejemplo de uso.
3. **Cómo se ejecuta**, con los comandos exactos.
4. **Con qué está hecho** y qué aprendiste o decidiste.

```quiz
id: quiz-github
title: "GitHub y remotos"
questions:
  - prompt: "¿Qué diferencia hay entre git fetch y git pull?"
    options: ["fetch sube tus commits y pull baja los de los demás", "fetch solo descarga; pull descarga y además une", "Son iguales", "pull solo funciona en main"]
    answer: 1
    explanation: "Con fetch puedes revisar qué hay de nuevo antes de unirlo a tu rama."
  - prompt: "git push fue rechazado porque el remoto tiene commits que no tienes. ¿Qué haces?"
    options: ["git push --force", "Borrar el repositorio de GitHub y publicarlo otra vez desde cero", "git pull, resolver si hace falta y volver a subir", "Crear otra cuenta"]
    answer: 2
    explanation: "Forzar el push borraría esos commits del remoto."
  - prompt: "Con SSH, ¿qué registras en GitHub?"
    options: ["La llave privada", "Tu contraseña", "Las dos llaves", "La llave pública"]
    answer: 3
    explanation: "La pública se puede compartir. La privada nunca debe salir de tu equipo."
  - prompt: "¿Para qué sirve -u en: git push -u origin main?"
    options: ["Deja asociada la rama local con la remota", "Actualiza la rama remota con todas tus ramas locales", "Sube solo los archivos nuevos", "Fuerza la subida"]
    answer: 0
    explanation: "Después de eso, git push y git pull saben con qué rama trabajar."
```

```salida
id: salida-github
title: "Publica tu repositorio"
points: 25
prompt: |
  1. Crea en GitHub un repositorio vacío llamado `recetas` y publica el tuyo.
  2. Mejora el `README.md`: qué es, cómo está organizado y qué aprendiste. Haz commit y `push`.
  3. Clona el repositorio **en otra carpeta** para comprobar que la copia de internet está completa.

  Pega el enlace a tu repositorio y la salida de:

  ```bash
  git remote -v
  git push
  git clone <url> recetas-copia
  git -C recetas-copia log --oneline
  ```
steps:
  - "Crea el repositorio en GitHub sin README"
  - "Conecta origin y sube la rama main"
  - "Clónalo fuera de la carpeta original"
rubric: |
  Verifica: remoto origin apuntando a github.com, un push exitoso ("main -> main" o "Everything up-to-date"), un clone sin
  errores y en la copia un log con varios commits. Debe incluir el enlace. No puedes abrir el enlace: evalúa solo lo pegado y
  dilo si hace falta. Menor a 70 si no hay evidencia de push. Si aparece un token o contraseña en la salida, adviértelo como
  lo más importante y pide revocarlo de inmediato.
```
