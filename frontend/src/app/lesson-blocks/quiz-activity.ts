import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';

import { Api } from '../core/api';
import { Draft, Drafts } from '../core/draft';
import { errorMessage } from '../core/http-errors';
import { ActivityResult, BlockProgress, Question } from '../core/models';
import { DraftBar } from '../shared/draft-bar';
import { shuffledIndexes } from '../shared/shuffle';
import { ActivityFrame } from './activity-frame';

@Component({
  selector: 'app-quiz-activity',
  imports: [ActivityFrame, DraftBar],
  template: `
    <app-activity-frame type="quiz" [title]="title()" [points]="points() ?? 10"
                        [passed]="(progress()?.passed ?? false) || (result()?.passed ?? false)"
                        [attempts]="(progress()?.attempts ?? 0) + sentNow()"
                        [bestScore]="max(progress()?.bestScore ?? 0, result()?.score ?? 0)">
      <ol class="space-y-6">
        @for (q of questions(); track $index; let qi = $index) {
          @let res = result()?.questions?.[qi];
          <li>
            <p class="font-medium text-slate-900">{{ qi + 1 }}. {{ q.prompt }}</p>
            <div class="mt-3 grid gap-2" role="radiogroup" [attr.aria-label]="q.prompt">
              @for (oi of order()[qi]; track oi) {
                <label class="flex cursor-pointer items-start gap-3 rounded-lg border px-3 py-2 text-sm transition"
                       [class]="optionClass(qi, oi)">
                  <input type="radio" class="mt-0.5 accent-brand-600" [name]="blockId() + '-' + qi"
                         [checked]="answers()[qi] === oi" (change)="choose(qi, oi)" />
                  <span>{{ q.options[oi] }}</span>
                </label>
              }
            </div>
            @if (res?.explanation) {
              <p class="mt-2 rounded-lg px-3 py-2 text-sm" [class]="res!.correct ? 'bg-green-50 text-green-800' : 'bg-amber-50 text-amber-900'">
                {{ res!.correct ? '✓ Correcto.' : '✗ Incorrecto.' }} {{ res!.explanation }}
              </p>
            }
          </li>
        }
      </ol>
      <div class="mt-6 flex flex-wrap items-center gap-3">
        <button type="button" class="btn-primary" (click)="submit()" [disabled]="sending() || !complete()">
          {{ sending() ? 'Calificando…' : result() ? 'Volver a enviar' : 'Enviar respuestas' }}
        </button>
        @if (result(); as r) {
          <span class="text-sm font-medium" [class]="r.passed ? 'text-green-700' : 'text-amber-700'">
            {{ r.summary }} @if (r.pointsEarned) { <strong>+{{ r.pointsEarned }} puntos</strong> }
          </span>
        }
        @if (error()) { <span class="text-sm text-red-600">{{ error() }}</span> }
        @if (draft(); as d) {
          <app-draft-bar class="ml-auto" [draft]="d" originalLabel="Borrar selección" />
        }
      </div>
    </app-activity-frame>
  `,
})
export class QuizActivity implements OnInit {
  private readonly api = inject(Api);
  readonly lessonId = input.required<number>();
  readonly blockId = input.required<string>();
  readonly title = input<string | undefined>();
  readonly points = input<number | undefined>();
  readonly questions = input.required<Question[]>();
  readonly progress = input<BlockProgress | null>(null);
  readonly done = output<ActivityResult>();

  private readonly drafts = inject(Drafts);
  protected readonly draft = signal<Draft | null>(null);
  /** Se guarda el texto elegido por pregunta, no su posición: así el borrador resiste cambios de orden. */
  private readonly chosen = computed(() => JSON.parse(this.draft()?.value() ?? '{}') as Record<string, string>);
  protected readonly answers = computed(() =>
    this.questions().map((q) => {
      const i = q.options.indexOf(this.chosen()[q.prompt]);
      return i < 0 ? null : i;
    }),
  );
  /** Orden en que se muestran las opciones (cambia cada vez que se abre la lección); las respuestas usan la posición original. */
  protected readonly order = computed(() => this.questions().map((q) => shuffledIndexes(q.options.length)));
  protected readonly result = signal<ActivityResult | null>(null);
  protected readonly sending = signal(false);
  protected readonly error = signal('');
  protected readonly sentNow = signal(0);
  protected readonly max = Math.max;

  ngOnInit(): void {
    this.draft.set(this.drafts.open(`lesson:${this.lessonId()}:${this.blockId()}`, '{}'));
  }

  protected choose(q: number, option: number): void {
    const { prompt, options } = this.questions()[q];
    this.draft()?.replace(JSON.stringify({ ...this.chosen(), [prompt]: options[option] }));
  }

  protected complete(): boolean {
    const a = this.answers();
    return this.questions().every((_, i) => a[i] !== null);
  }

  protected optionClass(q: number, o: number): string {
    const res = this.result()?.questions?.[q];
    const selected = this.answers()[q] === o;
    if (res) {
      if (o === res.correctAnswer && (res.correct || selected)) return 'border-green-400 bg-green-50';
      if (selected && !res.correct) return 'border-red-300 bg-red-50';
    }
    return selected ? 'border-brand-400 bg-brand-50' : 'border-slate-200 hover:bg-slate-50';
  }

  protected submit(): void {
    this.sending.set(true);
    this.error.set('');
    this.api.submitQuiz(this.lessonId(), this.blockId(), this.answers().map((a) => a ?? -1)).subscribe({
      next: (r) => {
        this.result.set(r);
        this.sentNow.update((n) => n + 1);
        this.sending.set(false);
        this.done.emit(r);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.sending.set(false);
      },
    });
  }
}
