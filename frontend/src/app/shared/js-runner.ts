/**
 * Ejecuta JavaScript del estudiante en un Web Worker aislado (sin acceso al DOM ni a las cookies de la página),
 * captura console.log y corta la ejecución si tarda demasiado (por ejemplo, un ciclo infinito).
 */
export function runJavaScript(code: string, timeoutMs = 3000): Promise<{ output: string; error: string | null }> {
  const workerSource = `
    const lines = [];
    const fmt = (v) => typeof v === 'string' ? v : (() => { try { return JSON.stringify(v); } catch { return String(v); } })();
    console.log = (...a) => lines.push(a.map(fmt).join(' '));
    console.error = (...a) => lines.push('Error: ' + a.map(fmt).join(' '));
    self.onmessage = (e) => {
      try {
        new Function(e.data)();
        postMessage({ output: lines.join('\\n'), error: null });
      } catch (err) {
        postMessage({ output: lines.join('\\n'), error: String(err) });
      }
    };
  `;
  const url = URL.createObjectURL(new Blob([workerSource], { type: 'text/javascript' }));
  const worker = new Worker(url);
  return new Promise((resolve) => {
    const timer = setTimeout(() => {
      worker.terminate();
      resolve({ output: '', error: `Tiempo agotado (${timeoutMs / 1000}s). ¿Hay un ciclo infinito?` });
    }, timeoutMs);
    worker.onmessage = (e) => {
      clearTimeout(timer);
      worker.terminate();
      URL.revokeObjectURL(url);
      resolve(e.data);
    };
    worker.postMessage(code);
  });
}
