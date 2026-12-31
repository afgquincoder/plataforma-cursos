---
slug: la-terminal
title: "La terminal sin miedo"
summary: "Moverte entre carpetas, crear, copiar y buscar archivos escribiendo comandos."
minutes: 30
---
# La terminal sin miedo

La **terminal** es una forma de darle órdenes al computador escribiendo, en vez de hacer clic. Al principio parece más lenta. Se usa porque:

- Los servidores donde corre tu código casi nunca tienen ventanas ni ratón.
- Git, Docker, Maven y npm se manejan desde ahí.
- Un comando se puede copiar, repetir y automatizar. Un clic no.

> **¿Qué terminal abro?** En Windows usa **Git Bash**, que se instaló con Git: búscala en el menú Inicio. Así los comandos de este curso funcionan igual que en macOS y Linux. En macOS abre **Terminal**.

## Leer lo que ves

```text
ana@portatil ~/proyectos $
```

Esto se llama ***prompt***: te dice quién eres, en qué carpeta estás y que está esperando una orden. En los ejemplos no escribas el `$`. El símbolo `~` es tu carpeta personal.

Un comando tiene hasta tres partes:

```text
ls   -l        proyectos
│    │         └─ argumento: sobre qué actúa
│    └─ opción: cómo lo hace
└─ comando: qué hace
```

## Moverte

| Comando | Qué hace |
|---|---|
| `pwd` | Muestra en qué carpeta estás |
| `ls` | Lista lo que hay en la carpeta |
| `ls -la` | Lista con detalles e incluye los archivos ocultos (empiezan con `.`) |
| `cd proyectos` | Entra a la carpeta `proyectos` |
| `cd ..` | Sube un nivel |
| `cd ~` | Vuelve a tu carpeta personal |

Una **ruta absoluta** empieza desde la raíz (`/home/ana/proyectos`) y sirve desde cualquier lugar. Una **ruta relativa** (`proyectos/web`) depende de dónde estés.

```mermaid
flowchart TD
    H["~ (tu carpeta)"] --> P[proyectos]
    H --> D[documentos]
    P --> W[web]
    P --> J[java]
```

Si estás en `web`, para ir a `java` escribes `cd ../java`: sube a `proyectos` y entra a `java`.

## Crear, copiar, mover y borrar

```bash
mkdir practica              # crea una carpeta
cd practica
echo "Hola" > notas.txt     # crea el archivo con ese texto (si existía, lo reemplaza)
echo "Otra línea" >> notas.txt   # agrega al final sin borrar
cat notas.txt               # muestra el contenido
cp notas.txt copia.txt      # copia
mv copia.txt respaldo.txt   # mueve o cambia el nombre
rm respaldo.txt             # borra un archivo
```

> ⚠️ `rm` **no usa la papelera**: lo borrado no vuelve. `rm -r carpeta` borra una carpeta con todo lo que tiene dentro. Antes de usarlo, ejecuta `pwd` y `ls` para confirmar dónde estás. No pegues comandos con `rm -rf` que no entiendas.

## Buscar y encadenar

```bash
grep "error" registro.txt        # líneas que contienen "error"
grep -n "error" registro.txt     # lo mismo, con el número de línea
grep "error" registro.txt | wc -l   # cuántas líneas son
```

La barra `|` se llama ***pipe***: le pasa la salida de un comando al siguiente. Así, herramientas pequeñas resuelven problemas grandes.

## Atajos que ahorran tiempo

- **Tab** completa nombres de archivos y carpetas. Úsalo siempre: también evita errores de escritura.
- **Flecha arriba** trae los comandos anteriores.
- **Ctrl + C** detiene lo que se está ejecutando.
- `clear` limpia la pantalla.
- `comando --help` muestra la ayuda.

```quiz
id: quiz-terminal
title: "La terminal"
questions:
  - prompt: "Estás en ~/proyectos/web y quieres ir a ~/proyectos/java. ¿Qué comando sirve?"
    options: ["cd ../java", "cd java", "cd /java", "ls ../java"]
    answer: 0
    explanation: "Con .. subes a proyectos y desde ahí entras a java. cd java buscaría la carpeta dentro de web."
  - prompt: "Un archivo tiene 10 líneas. ¿Qué pasa si ejecutas: echo \"nueva\" > archivo.txt?"
    options: ["Agrega la palabra nueva como línea 11", "Muestra el archivo", "Da error porque ya existe", "Queda solo con la palabra nueva"]
    answer: 3
    explanation: "Un solo > reemplaza todo el contenido. Para agregar al final se usa >>."
  - prompt: "¿Qué hace el símbolo | en: grep \"error\" log.txt | wc -l?"
    options: ["Ejecuta los dos comandos por separado", "Guarda el resultado en un archivo", "Entrega la salida del primero como entrada del segundo", "Ejecuta el segundo comando solamente si el primero falla"]
    answer: 2
    explanation: "Es un pipe: wc -l cuenta las líneas que encontró grep."
  - prompt: "Borraste un archivo con rm. ¿Dónde lo encuentras?"
    options: ["En la papelera, hasta que la vacíes", "No queda en ninguna papelera", "En la carpeta ~", "Con ls -la"]
    answer: 1
    explanation: "rm borra de forma directa. Por eso conviene verificar con pwd y ls, y tener el trabajo en Git."
```

```salida
id: salida-terminal
title: "Organiza una carpeta solo con comandos"
points: 15
prompt: |
  Sin usar el explorador de archivos, haz lo siguiente desde la terminal:

  1. Crea la carpeta `taller-terminal` y, dentro, las carpetas `notas` y `respaldo`.
  2. En `notas`, crea `frutas.txt` con tres líneas: `manzana`, `pera` y `manzana verde`.
  3. Copia `frutas.txt` a `respaldo` con el nombre `frutas-copia.txt`.
  4. Busca las líneas que contienen `manzana`, con su número de línea.
  5. Muestra el contenido de las dos carpetas.

  Pega los comandos y su salida.
steps:
  - "Abre Git Bash (Windows) o Terminal (macOS/Linux)"
  - "Ejecuta los comandos uno por uno y revisa el resultado de cada uno"
  - "Copia todo lo que muestra la terminal"
rubric: |
  Debe verse: mkdir de taller-terminal, notas y respaldo; creación de frutas.txt con tres líneas (con echo y >>, o equivalente);
  cp hacia respaldo/frutas-copia.txt; grep -n con las líneas 1 y 3; y un ls de ambas carpetas. Acepta rutas relativas o
  absolutas, mkdir -p y printf. Si usó PowerShell con comandos equivalentes, acéptalo y recomienda Git Bash. Menor a 70 si
  falta la copia o la búsqueda, o si solo describe lo que haría sin mostrar la salida.
```
