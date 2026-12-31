---
slug: proyecto-billetera-github
title: "Mini proyecto: lleva tu billetera a GitHub"
summary: "Publica la billetera del curso anterior como lo haría un equipo profesional."
minutes: 60
---
# Mini proyecto: tu billetera, versión profesional

En el curso anterior construiste una billetera en consola. Ahora la vas a convertir en el primer proyecto de tu portafolio, con un flujo de trabajo real.

> ¿No la tienes? Vuelve a la [lección de la billetera](/cursos/fundamentos-java/proyecto-billetera), o usa cualquier programa Java que hayas hecho.

## Lo que vas a lograr

```mermaid
flowchart LR
    A[Repositorio limpio] --> B[README claro]
    B --> C[Rama y PR<br/>con una mejora]
    C --> D[Versión v1.0.0]
```

## Requisitos

1. **Repositorio público** `billetera-consola` con un `.gitignore` para Java e IntelliJ. No debe tener `.idea/`, `out/` ni archivos `.class`.
2. **README** con qué hace, un ejemplo de la consola, cómo ejecutarlo y qué aprendiste.
3. **Un issue** que describa una mejora. Ideas: filtrar solo los gastos, mostrar el gasto más alto o pedir confirmación al salir.
4. **Una rama y un Pull Request** que implemente la mejora, con al menos dos commits en formato Conventional Commits y `Closes #1` en la descripción (usa el número de tu issue).
5. **Una versión** `v1.0.0` marcada con un tag después de unir el PR.

## Si ya habías hecho `git init`

Tu historia anterior sirve: no la borres. Si subiste carpetas que no debían ir, sácalas con `git rm -r --cached .idea out` y haz un commit `chore: dejar de versionar archivos generados`.

## Revisa antes de entregar

- Alguien que no te conoce podría ejecutar el programa siguiendo el README.
- No hay datos personales, contraseñas ni archivos generados.
- `git log --oneline` se lee como una historia y no como una lista de "cambios".
- El programa compila después de unir el PR.

```salida
id: salida-billetera-github
title: "Entrega tu repositorio"
points: 40
prompt: |
  Pega lo siguiente:

  1. El enlace al repositorio y al Pull Request.
  2. El contenido de tu `README.md`.
  3. La descripción de tu Pull Request.
  4. La salida de estos comandos, en `main` actualizado:

  ```bash
  git log --oneline --graph
  git ls-files
  git tag
  ```
steps:
  - "Completa los cinco requisitos"
  - "Actualiza tu main local con git pull"
  - "Sube el tag con git push origin v1.0.0"
  - "Pega los textos y las salidas"
rubric: |
  Evalúa: (1) git ls-files con el código, README.md y .gitignore, y sin .idea, out, target ni .class; (2) README que explique
  qué es, muestre un ejemplo, diga cómo ejecutarlo y qué aprendió; (3) PR con descripción concreta y referencia al issue
  (Closes #n); (4) commits con Conventional Commits; (5) tag v1.0.0. 70+ si cumple (1), (2) y (3). 90+ solo si cumple los
  cinco con calidad. No puedes abrir los enlaces: evalúa lo pegado. Da consejos concretos para que el repositorio llame la
  atención de un reclutador.
```

```caso
id: caso-retro-git
title: "Explícaselo a alguien que empieza"
points: 15
minWords: 80
prompt: |
  Un amigo te dice: "Yo guardo mi código en carpetas con la fecha y me funciona, ¿para qué aprender Git?".

  Respóndele con tus palabras. Usa **un ejemplo de algo que te pasó** en este curso (un conflicto, algo que deshiciste, un PR)
  y dile cuáles son los tres comandos que más debería practicar primero y por qué.
rubric: |
  Evalúa: (1) explica ventajas reales frente a las carpetas: historia con autor y razón, volver atrás, trabajar en paralelo,
  colaborar; (2) incluye un ejemplo propio y concreto; (3) recomienda tres comandos con una razón para cada uno (por ejemplo
  status, add/commit, switch); (4) lenguaje claro para un principiante y sin errores de concepto, como confundir Git con
  GitHub. 70+ si cumple (1), (2) y (3).
```
