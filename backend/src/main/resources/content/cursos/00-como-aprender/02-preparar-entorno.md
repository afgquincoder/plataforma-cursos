---
slug: preparar-entorno
title: "Prepara tu computador"
summary: "Instala Java 21, un editor profesional y Git, y verifica que todo funciona."
minutes: 25
---
# Prepara tu computador 🛠️

Antes de programar necesitas tres herramientas. Son las mismas que usan los equipos profesionales.

| Herramienta | Para qué sirve | Cuál instalar |
|---|---|---|
| **JDK 21** (Java Development Kit) | Compilar y ejecutar programas Java | [Eclipse Temurin 21 (LTS)](https://adoptium.net/) |
| **IDE** (editor) | Escribir código con ayudas: autocompletado, errores en vivo, depurador | [IntelliJ IDEA Community](https://www.jetbrains.com/idea/download/) (recomendado) o VS Code con el *Extension Pack for Java* |
| **Git** | Guardar el historial de tu código y subirlo a GitHub | [git-scm.com](https://git-scm.com/downloads) |

> **¿Por qué Java 21?** Es una versión LTS (*Long Term Support*): recibe actualizaciones de seguridad durante años, por eso es la que más usan las empresas hoy junto con Java 17.

## JDK, JRE y JVM en 30 segundos

```mermaid
flowchart LR
    A[Tu código<br/>Main.java] -->|javac compila| B[Bytecode<br/>Main.class]
    B -->|la JVM ejecuta| C[Windows / macOS / Linux]
```

- **JVM** (Java Virtual Machine): el programa que ejecuta el *bytecode*. Gracias a ella, el mismo código corre en cualquier sistema operativo.
- **JDK**: trae la JVM **más** las herramientas para desarrollar (`javac`, `java`, `jshell`...). Como desarrollador, siempre instalas el JDK.

## Paso a paso

1. Instala **Temurin 21**. En Windows, marca la opción *"Set JAVA_HOME variable"* y *"Add to PATH"* durante la instalación.
2. Instala **Git** con las opciones por defecto.
3. Instala **IntelliJ IDEA Community**.
4. Abre una terminal (en Windows: *PowerShell*; en macOS: *Terminal*) y ejecuta:

```bash
java -version
git --version
```

Deberías ver algo como:

```text
openjdk version "21.0.5" 2024-10-15 LTS
OpenJDK Runtime Environment Temurin-21.0.5+11 (build 21.0.5+11-LTS)
git version 2.47.0
```

Si ves `"java" no se reconoce como un comando...`, cierra y vuelve a abrir la terminal. Si sigue fallando, revisa que la carpeta `bin` del JDK esté en la variable de entorno `PATH`.

5. Configura tu identidad en Git (se usará en cada *commit*):

```bash
git config --global user.name "Tu Nombre"
git config --global user.email "tu-correo@ejemplo.com"
git config --global init.defaultBranch main
```

6. Crea una cuenta en [GitHub](https://github.com) si aún no la tienes. Ahí vivirá tu portafolio.

```salida
id: verificar-entorno
title: "Verifica tu instalación"
points: 15
prompt: |
  Ejecuta en tu terminal los siguientes comandos y pega aquí la salida completa (puedes pegar todo junto):

  ```bash
  java -version
  javac -version
  git --version
  git config --global user.name
  ```
steps:
  - "Abre una terminal nueva"
  - "Ejecuta los 4 comandos uno por uno"
  - "Copia toda la salida y pégala aquí"
rubric: |
  Verifica que: (1) java -version muestre versión 21 o superior (17 es aceptable pero recomienda 21), (2) javac exista
  (prueba de que es un JDK y no solo un JRE), (3) git esté instalado, (4) user.name esté configurado.
  Si falta javac o git, el puntaje debe ser menor a 70 y debes explicar cómo solucionarlo en Windows y macOS.
  Si la salida parece inventada o incoherente (por ejemplo versiones que no existen), indícalo.
```

```quiz
id: quiz-entorno
title: "Herramientas del desarrollador"
points: 10
questions:
  - prompt: "¿Qué necesitas instalar para COMPILAR programas Java?"
    options: ["Solo la JVM", "El JDK", "Un navegador web", "Git"]
    answer: 1
    explanation: "El JDK incluye el compilador javac. La JVM sola solo sirve para ejecutar programas ya compilados."
  - prompt: "¿Qué produce el compilador javac a partir de Main.java?"
    options: ["Un archivo .exe", "Bytecode en Main.class", "Código JavaScript", "Una imagen de Docker"]
    answer: 1
    explanation: "javac genera bytecode (.class), que la JVM puede ejecutar en cualquier sistema operativo."
  - prompt: "¿Por qué las empresas prefieren versiones LTS como Java 21?"
    options: ["Porque son más rápidas de descargar", "Porque reciben soporte y parches de seguridad por años", "Porque son gratis y las otras no", "Porque no necesitan JVM"]
    answer: 1
    explanation: "LTS = soporte a largo plazo. En producción importa la estabilidad y la seguridad."
```
