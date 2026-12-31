---
slug: buenas-practicas-git
title: "Buenas prácticas y seguridad en Git"
summary: "Qué no subir nunca, commits atómicos, versiones y estrategias de ramas."
minutes: 30
---
# Buenas prácticas y seguridad

## .gitignore: lo que no va al repositorio

El archivo `.gitignore` le dice a Git qué ignorar. Para un proyecto Java con IntelliJ:

```text
# Resultado de compilar: se genera de nuevo
target/
out/
*.class

# Configuración personal del editor
.idea/
*.iml

# Secretos y configuración local
.env

# Archivos del sistema operativo
.DS_Store
Thumbs.db
```

La regla es simple: sube lo que **escribe una persona** y se necesita para construir el proyecto. No subas lo que se genera solo, lo personal ni lo secreto.

> ⚠️ `.gitignore` no actúa sobre archivos que Git **ya sigue**. Si subiste `target/` por error, agrégalo al `.gitignore`, ejecuta `git rm -r --cached target` y haz commit. La opción `--cached` lo saca del repositorio sin borrarlo de tu disco.

## 🔒 Secretos: la regla más importante

Nunca subas contraseñas, claves de API ni tokens. Hay programas que recorren GitHub buscándolos y pueden encontrarlos en minutos.

**Forma correcta:** el código lee el secreto de una **variable de entorno**.

```java
String apiKey = System.getenv("PAGOS_API_KEY");
if (apiKey == null) {
    throw new IllegalStateException("Falta la variable PAGOS_API_KEY");
}
```

El valor real vive en un `.env` ignorado o en la configuración del servidor. En el repositorio subes un `.env.example` con los nombres y sin los valores.

### ¿Y si ya lo subiste?

1. **Revoca la clave y crea otra de inmediato.** Es lo primero y lo más importante.
2. Revisa si alguien la usó.
3. Saca el secreto del código y agrega el archivo al `.gitignore`.
4. Si hace falta, limpia la historia con una herramienta como `git filter-repo`.

Borrar el archivo y hacer otro commit **no basta**: el secreto sigue en la historia y alguien pudo copiarlo.

## Commits atómicos

Un commit **atómico** contiene una sola idea completa y deja el proyecto funcionando. Así se puede entender, revisar y revertir sin afectar lo demás.

Una prueba rápida: si para describirlo necesitas "y", quizá son dos commits.

Para elegir qué partes de un archivo preparar, usa `git add -p`: Git te muestra cada bloque y tú respondes `y` (sí) o `n` (no).

## Merge o rebase

Las dos opciones sirven para poner al día tu rama con `main`:

| | `git merge main` | `git rebase main` |
|---|---|---|
| Historia | Conserva lo que pasó, con un commit de merge | La reescribe para que quede en línea recta |
| Riesgo | Bajo | Alto si otras personas usan tu rama |
| Cuándo | Por defecto, y siempre en ramas compartidas | En una rama solo tuya, si el equipo lo prefiere |

## Versiones con tags

Un **tag** marca un commit importante, como una versión publicada:

```bash
git tag -a v1.0.0 -m "Primera versión"
git push origin v1.0.0
```

El **versionado semántico** usa tres números, `MAYOR.MENOR.PARCHE`:

- **PARCHE** (1.0.**1**): corrige errores.
- **MENOR** (1.**1**.0): agrega funciones sin romper lo existente.
- **MAYOR** (**2**.0.0): rompe la compatibilidad.

## Estrategias de ramas

- **GitHub Flow**: una rama `main` siempre lista para publicar y ramas cortas con PR. Es simple y sirve para la mayoría de los equipos web.
- **Git Flow**: ramas `develop`, `release` y `hotfix` además de `main`. Es útil si mantienes varias versiones publicadas a la vez. Para lo demás suele ser demasiado.
- **Trunk-based**: todos integran a `main` al menos una vez al día, con pruebas automáticas muy sólidas.

No hay una mejor para todos. Depende de cada cuánto publicas, el tamaño del equipo y qué tan buenas son tus pruebas.

```quiz
id: quiz-buenas-practicas-git
title: "Buenas prácticas"
questions:
  - prompt: "Subiste por error una clave de API a un repositorio público. ¿Qué haces primero?"
    options: ["Borrar el archivo y hacer commit", "Agregarlo al .gitignore", "Poner el repositorio en privado para que nadie más la vea", "Revocar la clave y generar una nueva"]
    answer: 3
    explanation: "Debes asumir que alguien ya la copió. Lo demás se hace después de invalidarla."
  - prompt: "Agregaste target/ al .gitignore, pero Git sigue mostrando sus cambios. ¿Por qué?"
    options: ["El .gitignore solo se aplica cuando subes los cambios a GitHub con push", "Git ya seguía esos archivos; hay que usar git rm -r --cached", "Falta reiniciar el computador", "target/ no se puede ignorar"]
    answer: 1
    explanation: "Ignorar solo aplica a archivos sin seguimiento. --cached deja de seguirlos sin borrarlos del disco."
  - prompt: "Tu librería está en 1.4.2 y agregas una función nueva que no rompe nada. ¿Qué versión sigue?"
    options: ["1.5.0", "1.4.3", "2.0.0", "1.4.2.1"]
    answer: 0
    explanation: "Una función compatible sube el número MENOR y reinicia el PARCHE a 0."
  - prompt: "¿Cuándo es arriesgado usar git rebase?"
    options: ["Cuando la rama es solo tuya", "Cuando tu rama tiene un solo commit y main ya avanzó", "Cuando otras personas ya trabajan sobre esa rama", "Cuando no hay internet"]
    answer: 2
    explanation: "rebase crea commits nuevos y deja a los demás con una historia que ya no coincide."
```

```salida
id: salida-gitignore
title: "Protege un repositorio"
points: 20
prompt: |
  En una carpeta nueva llamada `practica-segura`:

  1. Inicia un repositorio y crea un `.env` con un valor **inventado**: `PAGOS_API_KEY=clave-falsa-123`.
  2. Crea un `.gitignore` que ignore `.env`, `target/` y `*.class`.
  3. Crea un `.env.example` con el nombre de la variable y sin el valor.
  4. Crea la carpeta `target` con un archivo cualquiera adentro.
  5. Haz un commit con lo que sí debe ir en el repositorio.

  Pega la salida de:

  ```bash
  ls -A
  git status --ignored
  git ls-files
  ```
steps:
  - "Usa solo valores inventados, nunca una clave real"
  - "Revisa git status antes de hacer git add"
  - "git ls-files muestra lo que Git está siguiendo: .env no debe aparecer"
rubric: |
  git ls-files debe incluir .gitignore y .env.example, y NO debe incluir .env ni nada de target/. git status --ignored debe
  mostrar .env y target/ como ignorados. Menor a 70 si .env está en git ls-files; en ese caso explica git rm --cached y por
  qué además habría que revocar una clave real. Si la clave pegada parece real, adviértelo primero.
```

```caso
id: caso-estrategia-ramas
title: "Elige una estrategia de ramas"
points: 20
minWords: 100
prompt: |
  Llegas como líder técnico a una startup de Medellín con **4 desarrolladores**. Tienen una aplicación web de domicilios y
  publican varias veces por semana. Hoy todos suben cambios directo a `main`, hay pocas pruebas automáticas y la semana pasada
  se cayó la aplicación dos veces.

  ¿Qué estrategia de ramas propones y por qué? Explica qué reglas pondrías en `main`, qué opción descartas y cómo harías el
  cambio sin frenar al equipo.
rubric: |
  No hay una única respuesta, pero lo más coherente es GitHub Flow (equipo pequeño, web, publicaciones frecuentes). Evalúa:
  (1) elección justificada con datos del caso; (2) reglas concretas para main: PR obligatorio, al menos una revisión, pruebas
  automáticas; (3) descarta otra opción con argumentos (Git Flow es pesado para este caso; trunk-based exige pruebas sólidas
  que hoy no tienen); (4) transición gradual y realista. 70+ si cubre bien (1), (2) y (3). Acepta otra estrategia si la
  defiende con coherencia.
```
