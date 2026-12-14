import { Injectable, SecurityContext, inject } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import hljs from 'highlight.js/lib/core';
import bash from 'highlight.js/lib/languages/bash';
import dockerfile from 'highlight.js/lib/languages/dockerfile';
import java from 'highlight.js/lib/languages/java';
import javascript from 'highlight.js/lib/languages/javascript';
import json from 'highlight.js/lib/languages/json';
import plaintext from 'highlight.js/lib/languages/plaintext';
import sql from 'highlight.js/lib/languages/sql';
import typescript from 'highlight.js/lib/languages/typescript';
import xml from 'highlight.js/lib/languages/xml';
import yaml from 'highlight.js/lib/languages/yaml';
import { Marked } from 'marked';

hljs.registerLanguage('java', java);
hljs.registerLanguage('javascript', javascript);
hljs.registerLanguage('js', javascript);
hljs.registerLanguage('typescript', typescript);
hljs.registerLanguage('ts', typescript);
hljs.registerLanguage('bash', bash);
hljs.registerLanguage('shell', bash);
hljs.registerLanguage('sql', sql);
hljs.registerLanguage('json', json);
hljs.registerLanguage('yaml', yaml);
hljs.registerLanguage('xml', xml);
hljs.registerLanguage('html', xml);
hljs.registerLanguage('dockerfile', dockerfile);
hljs.registerLanguage('text', plaintext);

let mermaidReady: Promise<typeof import('mermaid').default> | null = null;
let mermaidCounter = 0;

/** Carga Mermaid solo cuando una lección tiene diagramas (la librería es pesada). */
export async function renderMermaid(code: string): Promise<string> {
  mermaidReady ??= import('mermaid').then((m) => {
    m.default.initialize({
      startOnLoad: false,
      securityLevel: 'strict',
      theme: 'neutral',
      fontFamily: 'Inter, sans-serif',
    });
    return m.default;
  });
  const mermaid = await mermaidReady;
  const { svg } = await mermaid.render(`mmd-${++mermaidCounter}`, code);
  return svg;
}

/** Convierte Markdown en HTML seguro y luego aplica resaltado de código y diagramas. */
@Injectable({ providedIn: 'root' })
export class MarkdownRenderer {
  private readonly sanitizer = inject(DomSanitizer);
  private readonly marked = new Marked({ gfm: true, breaks: false });

  toSafeHtml(markdown: string): string {
    const raw = this.marked.parse(markdown, { async: false }) as string;
    return this.sanitizer.sanitize(SecurityContext.HTML, raw) ?? '';
  }

  /** Abre los enlaces externos en otra pestaña, resalta el código y dibuja los diagramas. */
  async enhance(root: HTMLElement): Promise<void> {
    root.querySelectorAll<HTMLAnchorElement>('a[href^="http"]').forEach((a) => {
      a.target = '_blank';
      a.rel = 'noopener noreferrer';
    });
    for (const code of Array.from(root.querySelectorAll<HTMLElement>('pre code'))) {
      const lang = /language-(\w+)/.exec(code.className)?.[1];
      if (lang === 'mermaid') {
        const pre = code.parentElement!;
        const holder = document.createElement('div');
        holder.className = 'mermaid-diagram';
        try {
          holder.innerHTML = await renderMermaid(code.textContent ?? '');
        } catch {
          holder.textContent = 'No se pudo dibujar este diagrama.';
        }
        pre.replaceWith(holder);
      } else if (lang && hljs.getLanguage(lang)) {
        code.innerHTML = hljs.highlight(code.textContent ?? '', { language: lang }).value;
      }
    }
  }
}
