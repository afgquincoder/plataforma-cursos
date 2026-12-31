import { Component, OnInit, computed, effect, inject, input, output, signal } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';

import { Draft, Drafts } from '../core/draft';
import { errorMessage } from '../core/http-errors';
import { ActivityResult, AiFeedback, BlockProgress } from '../core/models';
import { CodeEditor } from '../shared/code-editor';
import { DraftBar } from '../shared/draft-bar';
import { runJava } from '../shared/java-runner';
import { runJavaScript } from '../shared/js-runner';
import { MarkdownView } from '../shared/markdown-view';
import { renderMermaid } from '../shared/markdown';
import { ActivityFrame } from './activity-frame';
import { FeedbackPanel } from './feedback-panel';

export type AiKind = 'codigo' | 'caso' | 'diagrama' | 'salida' | 'proyecto';

interface OutputFields {
  output: string;
  code: string;
}

const OUTPUT_MARK = '=== SALIDA DE CONSOLA ===';
const CODE_MARK = '=== CÓDIGO ===';
const MAX_EXECUTION = 4000;

/**
 * Actividad evaluada por la IA: ejercicio de código, caso abierto, diagrama Mermaid,
 * salida de consola del IDE local o hito de proyecto.
 */
@Component({
  selector: 'app-ai-activity',
  imports: [FormsModule, ActivityFrame, FeedbackPanel, CodeEditor, MarkdownView, DraftBar],
  template: `
    <app-activity-frame [type]="kind()" [title]="title()" [points]="points()"
                        [passed]="passed()" [attempts]="attempts()" [bestScore]="bestScore()">
      <app-markdown [content]="prompt()" />

      @if (steps()?.length) {
        <ol class="mt-4 list-inside list-decimal space-y-1 rounded-lg bg-slate-50 p-4 text-sm text-slate-700">
          @for (s of steps(); track $index) { <li>{{ s }}</li> }
        </ol>
      }

      @switch (kind()) {
        @case ('codigo') {
          <div class="mt-4 overflow-hidden rounded-xl border border-slate-800">
            <div class="flex items-center justify-between bg-slate-800 px-3 py-1.5 text-xs text-slate-300">
              <span class="font-mono">{{ language() === 'java' ? 'Main.java' : 'main.js' }}</span>
              <span class="flex gap-2">
                <button type="button" class="rounded px-2 py-0.5 hover:bg-slate-700" (click)="reset()">Reiniciar</button>
                @if (canRun()) {
                  <button type="button" class="rounded bg-green-600 px-2 py-0.5 font-semibold text-white hover:bg-green-500 disabled:opacity-60"
                          [disabled]="running()" (click)="run()">{{ running() ? 'Ejecutando…' : '▶ Ejecutar' }}</button>
                }
              </span>
            </div>
            <app-code-editor [value]="answer()" (valueChange)="draft()?.edit($event)" [language]="language()" />
          </div>
          @if (needsInput()) {
            <label class="label mt-3" [for]="blockId() + '-in'">Datos que escribirías en el teclado (uno por línea)</label>
            <textarea [id]="blockId() + '-in'" class="input min-h-16 font-mono text-xs" [ngModel]="stdin()" (ngModelChange)="stdin.set($event)"></textarea>
          }
          @if (runOutput() !== null) {
            <pre class="mt-2 max-h-60 overflow-auto rounded-lg bg-slate-950 p-3 font-mono text-xs text-green-300">{{ runOutput() || '(sin salida)' }}</pre>
          }
          @if (language() === 'java') {
            <p class="mt-2 text-xs text-slate-500">
              💡 Ejecuta tu código aquí mismo para probarlo. La primera vez descarga el motor de Java (unos 8 MB). Al evaluar, la IA también ve lo que imprimió.
            </p>
          }
          @if (expectedOutput()) {
            <details class="mt-3 text-sm"><summary class="cursor-pointer font-medium text-slate-600">Ver salida esperada</summary>
              <pre class="mt-2 rounded-lg bg-slate-100 p-3 font-mono text-xs">{{ expectedOutput() }}</pre>
            </details>
          }
          @if (hints()?.length) {
            <details class="mt-2 text-sm"><summary class="cursor-pointer font-medium text-slate-600">¿Atascado? Ver pistas</summary>
              <ul class="mt-2 list-inside list-disc space-y-1 text-slate-600">
                @for (h of hints(); track $index) { <li>{{ h }}</li> }
              </ul>
            </details>
          }
        }
        @case ('diagrama') {
          <div class="mt-4 grid gap-4 lg:grid-cols-2">
            <div class="overflow-hidden rounded-xl border border-slate-800 bg-[#282c34]">
              <div class="bg-slate-800 px-3 py-1.5 font-mono text-xs text-slate-300">diagrama.mmd (Mermaid)</div>
              <app-code-editor [value]="answer()" (valueChange)="draft()?.edit($event)" language="text" minHeight="260px" />
            </div>
            <div class="flex min-h-64 items-center justify-center overflow-auto rounded-xl border border-slate-200 bg-white p-3">
              @if (diagramError()) {
                <p class="text-sm text-amber-700">⚠️ {{ diagramError() }}</p>
              } @else {
                <div class="w-full" [innerHTML]="diagramSvg()"></div>
              }
            </div>
          </div>
          <p class="mt-2 text-xs text-slate-500">
            Escribe el diagrama con <a class="underline" href="https://mermaid.js.org/intro/" target="_blank" rel="noopener noreferrer">sintaxis Mermaid</a>; la vista previa se actualiza sola.
          </p>
        }
        @case ('salida') {
          <label class="label mt-4" [for]="blockId() + '-out'">Salida de la consola</label>
          <textarea [id]="blockId() + '-out'" class="input min-h-40 font-mono text-xs" [ngModel]="fields().output" (ngModelChange)="editFields({ output: $event })"
                    placeholder="Pega aquí lo que muestra tu terminal…"></textarea>
          <label class="label mt-3" [for]="blockId() + '-code'">Tu código (opcional, ayuda a darte mejor retroalimentación)</label>
          <textarea [id]="blockId() + '-code'" class="input min-h-28 font-mono text-xs" [ngModel]="fields().code" (ngModelChange)="editFields({ code: $event })"></textarea>
        }
        @case ('proyecto') {
          <label class="label mt-4" [for]="blockId() + '-p'">Tu entrega</label>
          <textarea [id]="blockId() + '-p'" class="input min-h-48 font-mono text-xs" [ngModel]="answer()" (ngModelChange)="draft()?.edit($event)"
                    placeholder="Explica qué hiciste, pega enlaces a archivos o commits de tu repositorio, salidas de consola y fragmentos de código clave…"></textarea>
        }
        @default {
          <label class="label mt-4" [for]="blockId() + '-txt'">Tu respuesta</label>
          <textarea [id]="blockId() + '-txt'" class="input min-h-40" [ngModel]="answer()" (ngModelChange)="draft()?.edit($event)"
                    placeholder="Argumenta tu decisión con tus propias palabras…"></textarea>
          <p class="mt-1 text-xs" [class]="belowMin() ? 'text-amber-700' : 'text-slate-500'">
            {{ words() }} palabras @if (minWords()) { · mínimo sugerido: {{ minWords() }} }
          </p>
        }
      }

      <div class="mt-4 flex flex-wrap items-center gap-3">
        <button type="button" class="btn-primary" (click)="submit()" [disabled]="sending() || !canSubmit()">
          @if (sending()) {
            <span class="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white"></span>
            {{ running() ? 'Ejecutando tu código…' : 'Evaluando con IA…' }}
          } @else {
            🧠 {{ result() ? 'Evaluar de nuevo' : 'Evaluar con IA' }}
          }
        </button>
        @if (sending()) {
          <span class="text-xs text-slate-500">
            {{ elapsed() }} s · Suele tardar menos de 15 segundos. Si la IA está ocupada, reintentamos por ti.
          </span>
        }
        @if (draft(); as d) {
          <app-draft-bar class="ml-auto" [draft]="d" />
        }
      </div>
      @if (error()) {
        <p class="mt-3 rounded-lg bg-red-50 p-3 text-sm text-red-700" role="alert">{{ error() }}</p>
      }
      @if (result(); as r) {
        <app-feedback-panel [result]="r" />
      }
    </app-activity-frame>
  `,
})
export class AiActivity implements OnInit {
  readonly kind = input.required<AiKind>();
  readonly blockId = input.required<string>();
  /** Identifica el borrador en el navegador; debe ser único por actividad. */
  readonly draftRef = input.required<string>();
  readonly title = input<string | undefined>();
  readonly points = input<number | null | undefined>();
  readonly prompt = input.required<string>();
  readonly language = input<string>('java');
  readonly starter = input<string | undefined>();
  readonly expectedOutput = input<string | undefined>();
  readonly hints = input<string[] | undefined>();
  readonly steps = input<string[] | undefined>();
  readonly minWords = input<number | undefined>();
  readonly progress = input<BlockProgress | null>(null);
  readonly submitFn = input.required<(answer: string, execution?: string) => Observable<ActivityResult>>();
  readonly done = output<ActivityResult>();

  private readonly drafts = inject(Drafts);
  protected readonly draft = signal<Draft | null>(null);
  /** Contenido actual. En las actividades de tipo "salida" es un JSON con los dos campos. */
  protected readonly answer = computed(() => this.draft()?.value() ?? '');
  protected readonly fields = computed(() =>
    this.kind() === 'salida' && this.answer() ? (JSON.parse(this.answer()) as OutputFields) : { output: '', code: '' },
  );
  protected readonly result = signal<ActivityResult | null>(null);
  protected readonly sending = signal(false);
  protected readonly elapsed = signal(0);
  private ticker?: ReturnType<typeof setInterval>;
  protected readonly error = signal('');
  protected readonly runOutput = signal<string | null>(null);
  protected readonly running = signal(false);
  protected readonly stdin = signal('');
  protected readonly canRun = computed(() => this.kind() === 'codigo' && ['java', 'javascript'].includes(this.language()));
  protected readonly needsInput = computed(() => this.language() === 'java' && /\bSystem\.in\b/.test(this.answer()));
  /** Última ejecución: evita repetirla al evaluar si el código no cambió. */
  private lastRun: { code: string; output: string } | null = null;
  protected readonly diagramSvg = signal<SafeHtml>('');
  private readonly sanitizer = inject(DomSanitizer);
  protected readonly diagramError = signal('');

  protected readonly passed = computed(() => (this.result()?.passed ?? false) || (this.progress()?.passed ?? false));
  protected readonly bestScore = computed(() => Math.max(this.progress()?.bestScore ?? 0, this.result()?.score ?? 0));
  private readonly sentNow = signal(0);
  protected readonly attempts = computed(() => (this.progress()?.attempts ?? 0) + this.sentNow());
  protected readonly words = computed(() => this.answer().trim().split(/\s+/).filter(Boolean).length);
  protected readonly belowMin = computed(() => !!this.minWords() && this.words() < this.minWords()!);

  constructor() {
    let timer: ReturnType<typeof setTimeout> | undefined;
    effect(() => {
      if (this.kind() !== 'diagrama') return;
      const source = this.answer();
      clearTimeout(timer);
      timer = setTimeout(() => this.preview(source), 400);
    });
  }

  ngOnInit(): void {
    const p = this.progress();
    const last = p?.lastAnswer ?? null;
    if (this.kind() === 'salida') {
      const [out, codePart] = (last ?? '').replace(OUTPUT_MARK, '').split(CODE_MARK);
      this.openDraft(JSON.stringify({ output: out.trim(), code: (codePart ?? '').trim() }));
    } else {
      this.openDraft(last ?? this.starter() ?? '');
    }
    if (p?.lastFeedback) {
      try {
        const f = JSON.parse(p.lastFeedback) as AiFeedback;
        this.result.set({ ...f, passed: f.score >= 70, pointsEarned: 0, lessonCompleted: false, questions: null });
      } catch {
        /* retroalimentación antigua con otro formato: se ignora */
      }
    }
  }

  private openDraft(original: string): void {
    this.draft.set(this.drafts.open(this.draftRef(), original));
  }

  protected editFields(change: Partial<OutputFields>): void {
    this.draft()?.edit(JSON.stringify({ ...this.fields(), ...change }));
  }

  protected canSubmit(): boolean {
    if (this.kind() === 'salida') return this.fields().output.trim().length > 0;
    return this.answer().trim().length > 0;
  }

  protected reset(): void {
    this.draft()?.replace(this.starter() ?? '');
    this.runOutput.set(null);
  }

  protected async run(): Promise<void> {
    const code = this.answer();
    this.running.set(true);
    this.lastRun = null;
    try {
      const { output, error } = this.language() === 'java' ? await runJava(code, this.stdin()) : await runJavaScript(code);
      const text = error ? `${output.trimEnd()}\n❌ ${error}`.trim() : output;
      this.lastRun = { code, output: text };
      this.runOutput.set(text);
    } catch {
      this.runOutput.set('No se pudo ejecutar aquí. Actualiza tu navegador o prueba el código en tu IDE; igual puedes evaluarlo con la IA.');
    } finally {
      this.running.set(false);
    }
  }

  /** Salida real del código enviado, para que la IA no tenga que adivinar si compila. */
  private async execution(code: string): Promise<string | undefined> {
    if (!this.canRun()) return undefined;
    if (this.lastRun?.code !== code && !this.needsInput()) await this.run();
    return this.lastRun?.code === code ? (this.lastRun.output || '(sin salida)').slice(0, MAX_EXECUTION) : undefined;
  }

  private async preview(source: string): Promise<void> {
    if (!source.trim()) {
      this.diagramSvg.set('');
      return;
    }
    try {
      // Mermaid ya sanitiza el SVG (securityLevel: 'strict'); Angular eliminaría el SVG si no lo marcamos como confiable.
      this.diagramSvg.set(this.sanitizer.bypassSecurityTrustHtml(await renderMermaid(source)));
      this.diagramError.set('');
    } catch {
      this.diagramError.set('El diagrama tiene un error de sintaxis. Revisa la línea que acabas de escribir.');
    }
  }

  protected async submit(): Promise<void> {
    const sent = this.answer();
    let answer = sent;
    if (this.kind() === 'salida') {
      const { output, code } = this.fields();
      answer = `${OUTPUT_MARK}\n${output.trim()}` + (code.trim() ? `\n\n${CODE_MARK}\n${code.trim()}` : '');
    } else if (this.kind() === 'proyecto') {
      answer = sent.trim();
    }
    this.sending.set(true);
    this.error.set('');
    this.elapsed.set(0);
    clearInterval(this.ticker);
    this.ticker = setInterval(() => this.elapsed.update((s) => s + 1), 1000);
    const stop = () => {
      clearInterval(this.ticker);
      this.sending.set(false);
    };
    const execution = await this.execution(sent);
    this.elapsed.set(0);
    this.submitFn()(answer, execution).subscribe({
      next: (r) => {
        this.result.set(r);
        this.draft()?.markSent(sent);
        this.sentNow.update((n) => n + 1);
        stop();
        this.done.emit(r);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        stop();
      },
    });
  }
}
