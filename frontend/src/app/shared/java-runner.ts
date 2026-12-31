/**
 * Compila y ejecuta Java dentro del navegador (javac + TeaVM en WebAssembly), en un Web Worker que se puede
 * cortar si el programa no termina. No usa el servidor. Ver docs/adr/0007-java-en-el-navegador.md.
 */
export interface RunResult {
  output: string;
  error: string | null;
}

interface EngineResult {
  ok: boolean;
  stdout: string;
  stderr: string;
}

interface Engine {
  run(source: string, options: { input: string; mainClass?: string }): Promise<EngineResult>;
  destroy(): void;
}

declare global {
  interface Window {
    JavaWasm?: { createRuntime(options: { baseUrl: string }): Promise<Engine> };
  }
}

/** Debe coincidir con la carpeta de salida en angular.json: la versión en la ruta permite caché permanente. */
const BASE_URL = '/java/0.1.0/';
const TIMEOUT_MS = 20_000;
const LAUNCHER = 'ForjaLanzador';
const UNCAUGHT = 'Exception in thread "main" ';

let engine: Promise<Engine> | null = null;
let queue: Promise<unknown> = Promise.resolve();

/** El motor atiende un programa a la vez, así que las ejecuciones hacen fila. */
export function runJava(code: string, input = ''): Promise<RunResult> {
  const next = queue.then(() => execute(code, input));
  queue = next.catch(() => undefined);
  return next;
}

async function execute(code: string, input: string): Promise<RunResult> {
  engine ??= loadEngine();
  let current: Engine;
  try {
    current = await engine;
  } catch (e) {
    engine = null;
    throw e;
  }
  let timer: ReturnType<typeof setTimeout> | undefined;
  const timeout = new Promise<null>((resolve) => (timer = setTimeout(() => resolve(null), TIMEOUT_MS)));
  const result = await Promise.race([current.run(prepareJava(code), { input, mainClass: mainClassOf(code) }), timeout]);
  clearTimeout(timer);
  if (!result) {
    current.destroy();
    engine = null;
    return { output: '', error: `Tiempo agotado (${TIMEOUT_MS / 1000} s). ¿Hay un ciclo infinito?` };
  }
  const failed = !result.ok || result.stderr.includes(UNCAUGHT);
  return { output: failed ? result.stdout : result.stdout + result.stderr, error: failed ? explain(result.stderr) : null };
}

async function loadEngine(): Promise<Engine> {
  if (!window.JavaWasm) {
    await new Promise<void>((resolve, reject) => {
      const script = document.createElement('script');
      script.src = `${BASE_URL}java-wasm.iife.js`;
      script.onload = () => resolve();
      script.onerror = () => {
        script.remove();
        reject(new Error('No se pudo descargar el motor de Java.'));
      };
      document.head.append(script);
    });
  }
  return window.JavaWasm!.createRuntime({ baseUrl: BASE_URL });
}

function mainClassOf(code: string): string | undefined {
  return /\bclass\s+Main\b/.test(code) && /\bstatic\s+void\s+main\s*\(\s*(final\s+)?String\b/.test(code) ? LAUNCHER : undefined;
}

/**
 * Ajustes invisibles para el estudiante (no cambian los números de línea):
 * - Un lanzador que muestra las excepciones con su nombre, como la consola real.
 * - TeaVM falla si después de "%%" hay otro especificador en printf/format; "%1$%" significa lo mismo.
 */
export function prepareJava(code: string): string {
  const source = code
    .split('\n')
    .map((line) => (/\b(printf|format|formatted)\b/.test(line) ? line.replaceAll('%%', '%1$$%') : line))
    .join('\n');
  if (!mainClassOf(code)) return source;
  return `${source}
final class ${LAUNCHER} {
  public static void main(String[] args) {
    try { Main.main(args); } catch (Throwable e) { System.out.flush(); System.err.print("${UNCAUGHT.replaceAll('"', '\\"')}" + e); }
  }
}`;
}

/** WebAssembly detiene el programa en estos casos sin lanzar la excepción de Java: se traduce a la equivalente. */
const TRAPS: [string, string][] = [
  ['array element access out of bounds', 'java.lang.ArrayIndexOutOfBoundsException: usaste un índice que no existe en el arreglo'],
  ['dereferencing a null pointer', 'java.lang.NullPointerException: usaste una variable que vale null'],
  ['Maximum call stack size exceeded', 'java.lang.StackOverflowError: un método se llama a sí mismo sin parar'],
];

export function explain(stderr: string): string {
  const trap = TRAPS.find(([message]) => stderr.includes(message));
  return trap ? UNCAUGHT + trap[1] : stderr.trim() || 'El programa terminó con un error.';
}
