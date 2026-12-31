import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';

import { Api } from '../../core/api';
import { AssistantChat } from '../../core/assistant-chat';
import { errorMessage } from '../../core/http-errors';
import { ActivityResult, Block, LessonDetail } from '../../core/models';
import { StatsStore } from '../../core/stats-store';
import { AiActivity } from '../../lesson-blocks/ai-activity';
import { QuizActivity } from '../../lesson-blocks/quiz-activity';
import { ErrorBox } from '../../shared/error-box';
import { MarkdownView } from '../../shared/markdown-view';
import { Spinner } from '../../shared/spinner';

@Component({
  selector: 'app-lesson',
  imports: [RouterLink, MarkdownView, QuizActivity, AiActivity, Spinner, ErrorBox],
  template: `
    @if (error()) {
      <div class="mx-auto max-w-3xl px-4 py-10"><app-error-box [message]="error()" [retryable]="true" (retry)="load()" /></div>
    } @else if (lesson(); as l) {
      <div class="sticky top-16 z-20 h-1 bg-slate-200">
        <div class="h-1 bg-brand-500 transition-all" [style.width.%]="progressPercent()"></div>
      </div>
      <article class="mx-auto max-w-3xl px-4 py-10">
        <nav class="text-sm text-slate-500" aria-label="Migas de pan">
          <a routerLink="/ruta" class="hover:text-slate-800">Mi ruta</a> /
          <a [routerLink]="['/cursos', l.courseSlug]" class="hover:text-slate-800">{{ l.courseTitle }}</a>
        </nav>
        <p class="mt-6 text-xs font-bold uppercase tracking-wider text-brand-700">
          Lección {{ l.position }} de {{ l.totalInCourse }} · ⏱ {{ l.minutes }} min
        </p>

        @for (block of l.blocks; track block.id) {
          @switch (block.type) {
            @case ('markdown') {
              <app-markdown class="mt-4" [content]="$any(block).content" />
            }
            @case ('quiz') {
              @let q = asQuiz(block);
              <app-quiz-activity [lessonId]="l.id" [blockId]="q.id" [title]="q.title" [points]="q.points"
                                 [questions]="q.questions" [progress]="l.progress[q.id] ?? null" (done)="onDone(q.id, $event)" />
            }
            @default {
              @let a = asAi(block);
              <app-ai-activity [kind]="a.type" [blockId]="a.id" [draftRef]="'lesson:' + l.id + ':' + a.id" [title]="a.title" [points]="a.points ?? defaultPoints(a.type)"
                               [prompt]="a.prompt" [language]="a.language ?? 'java'" [starter]="a.starter"
                               [expectedOutput]="a.expectedOutput" [hints]="a.hints" [steps]="a.steps" [minWords]="a.minWords"
                               [progress]="l.progress[a.id] ?? null" [submitFn]="submitFor(a.id)" (done)="onDone(a.id, $event)" />
            }
          }
        }

        <!-- Cierre de la lección -->
        <div class="mt-12 rounded-2xl border p-6"
             [class]="completed() ? 'border-green-200 bg-green-50' : 'border-slate-200 bg-white'">
          @if (completed()) {
            <p class="text-lg font-bold text-green-800">🎉 ¡Lección completada!</p>
            <p class="mt-1 text-sm text-green-900">Cada lección terminada es un ladrillo más de tus bases.</p>
          } @else if (pendingActivities() > 0) {
            <p class="font-semibold">Te faltan {{ pendingActivities() }} actividad(es) por aprobar para completar esta lección.</p>
            <p class="mt-1 text-sm text-slate-600">Puedes avanzar igual y volver luego; tu progreso queda guardado.</p>
          } @else {
            <p class="font-semibold">¿Terminaste de leer?</p>
            <button type="button" class="btn-primary mt-3" (click)="complete()" [disabled]="completing()">Marcar como completada</button>
          }
        </div>

        <nav class="mt-8 flex flex-col gap-3 sm:flex-row sm:justify-between" aria-label="Lecciones">
          @if (l.previous; as p) {
            <a [routerLink]="['/cursos', p.courseSlug, p.lessonSlug]" class="btn-ghost justify-start">← {{ p.title }}</a>
          } @else { <span></span> }
          @if (l.next; as n) {
            <a [routerLink]="['/cursos', n.courseSlug, n.lessonSlug]" class="btn-dark justify-end">{{ n.title }} →</a>
          } @else {
            <a [routerLink]="['/cursos', l.courseSlug]" class="btn-dark">Volver al curso</a>
          }
        </nav>
      </article>
    } @else {
      <app-spinner label="Cargando lección…" />
    }
  `,
})
export class LessonPage {
  private readonly api = inject(Api);
  private readonly stats = inject(StatsStore);
  private readonly title = inject(Title);
  private readonly chat = inject(AssistantChat);

  readonly courseSlug = input.required<string>();
  readonly lessonSlug = input.required<string>();

  protected readonly lesson = signal<LessonDetail | null>(null);
  protected readonly error = signal('');
  protected readonly completed = signal(false);
  protected readonly completing = signal(false);
  private readonly passedIds = signal<Set<string>>(new Set());

  private readonly activityIds = computed(() =>
    (this.lesson()?.blocks ?? []).filter((b) => b.type !== 'markdown').map((b) => b.id),
  );
  protected readonly pendingActivities = computed(
    () => this.activityIds().filter((id) => !this.passedIds().has(id)).length,
  );
  protected readonly progressPercent = computed(() => {
    const total = this.activityIds().length;
    if (this.completed()) return 100;
    return total ? (100 * (total - this.pendingActivities())) / total : 0;
  });

  private readonly submitters = new Map<string, (answer: string, execution?: string) => ReturnType<Api['evaluate']>>();

  constructor() {
    effect(() => {
      this.courseSlug();
      this.lessonSlug();
      this.load();
    });
  }

  load(): void {
    this.lesson.set(null);
    this.error.set('');
    this.submitters.clear();
    this.api.lesson(this.courseSlug(), this.lessonSlug()).subscribe({
      next: (l) => {
        this.lesson.set(l);
        this.chat.lesson.set({ id: l.id, title: l.title });
        this.completed.set(l.completed);
        this.passedIds.set(new Set(Object.entries(l.progress).filter(([, p]) => p.passed).map(([id]) => id)));
        this.title.setTitle(`${l.title} · Forja`);
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  /** Función estable por actividad (evita recrearla en cada detección de cambios). */
  protected submitFor(blockId: string) {
    let fn = this.submitters.get(blockId);
    if (!fn) {
      fn = (answer: string, execution?: string) => this.api.evaluate(this.lesson()!.id, blockId, answer, execution);
      this.submitters.set(blockId, fn);
    }
    return fn;
  }

  protected onDone(blockId: string, result: ActivityResult): void {
    if (result.passed) {
      this.passedIds.update((s) => new Set(s).add(blockId));
    }
    if (result.lessonCompleted) {
      this.completed.set(true);
    }
    this.stats.refresh();
  }

  protected complete(): void {
    this.completing.set(true);
    this.api.completeLesson(this.lesson()!.id).subscribe({
      next: () => {
        this.completed.set(true);
        this.completing.set(false);
        this.stats.refresh();
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.completing.set(false);
      },
    });
  }

  protected asQuiz(b: Block) {
    return b as Extract<Block, { type: 'quiz' }>;
  }

  protected asAi(b: Block) {
    return b as Exclude<Block, { type: 'markdown' | 'quiz' }> & {
      language?: string;
      starter?: string;
      expectedOutput?: string;
      hints?: string[];
      steps?: string[];
      minWords?: number;
    };
  }

  protected defaultPoints(type: string): number {
    return type === 'caso' ? 20 : 15;
  }
}
