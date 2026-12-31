import { Component, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';

import { Api } from '../../core/api';
import { Draft, Drafts } from '../../core/draft';
import { errorMessage } from '../../core/http-errors';
import { ActivityResult, Milestone, ProjectDetail } from '../../core/models';
import { StatsStore } from '../../core/stats-store';
import { AiActivity } from '../../lesson-blocks/ai-activity';
import { DraftBar } from '../../shared/draft-bar';
import { ErrorBox } from '../../shared/error-box';
import { Spinner } from '../../shared/spinner';

@Component({
  selector: 'app-project-detail',
  imports: [RouterLink, FormsModule, AiActivity, Spinner, ErrorBox, DraftBar],
  template: `
    <section class="mx-auto max-w-4xl px-4 py-10">
      <a routerLink="/proyectos" class="text-sm font-medium text-slate-500 hover:text-slate-800">← Proyectos</a>
      @if (error()) {
        <div class="mt-6"><app-error-box [message]="error()" /></div>
      } @else if (detail(); as d) {
        @let p = d.project;
        <p class="mt-6 text-xs font-bold uppercase tracking-wider text-brand-700">{{ p.domain }} · {{ p.difficulty }}</p>
        <h1 class="mt-1 text-3xl font-bold tracking-tight">{{ p.title }}</h1>
        <p class="mt-1 text-lg font-medium text-slate-700">{{ p.tagline }}</p>
        <p class="mt-4 text-slate-600">{{ p.description }}</p>

        <div class="mt-6 grid gap-4 sm:grid-cols-2">
          <div class="card p-5">
            <h2 class="font-semibold">Stack</h2>
            <div class="mt-3 flex flex-wrap gap-1.5">
              @for (t of p.stack; track t) { <span class="chip bg-slate-900 text-white">{{ t }}</span> }
            </div>
          </div>
          <div class="card p-5">
            <h2 class="font-semibold">Lo que demuestras con este proyecto</h2>
            <ul class="mt-3 list-inside list-disc space-y-1 text-sm text-slate-600">
              @for (s of p.skills; track s) { <li>{{ s }}</li> }
            </ul>
          </div>
        </div>

        <div class="card mt-6 p-5">
          <h2 class="font-semibold">Tu repositorio</h2>
          @if (d.started) {
            <p class="mt-1 text-sm text-slate-600">
              @if (d.repoUrl) {
                Trabajando en <a [href]="d.repoUrl" target="_blank" rel="noopener noreferrer" class="font-medium text-brand-700 underline">{{ d.repoUrl }}</a>
              } @else {
                Aún no indicas el repositorio. Agrégalo para que la IA lo tenga en cuenta.
              }
            </p>
          } @else {
            <p class="mt-1 text-sm text-slate-600">Crea un repositorio público en GitHub para este proyecto y pega su URL. Puedes agregarlo después.</p>
          }
          <form class="mt-3 flex flex-col gap-2 sm:flex-row" (ngSubmit)="start()">
            <input class="input" name="repo" [ngModel]="repo()?.value()" (ngModelChange)="repo()?.edit($event)" placeholder="https://github.com/tu-usuario/{{ p.slug }}" />
            <button class="btn-primary shrink-0" type="submit" [disabled]="saving()">{{ d.started ? 'Guardar' : 'Elegir este proyecto' }}</button>
          </form>
          @if (repo(); as r) { <app-draft-bar class="mt-2 block" [draft]="r" /> }
          @if (saveError()) { <p class="mt-2 text-sm text-red-600">{{ saveError() }}</p> }
        </div>

        <h2 class="mt-10 text-xl font-bold">Hitos</h2>
        @if (!d.started) {
          <p class="mt-2 text-sm text-slate-600">Elige el proyecto para empezar a entregar hitos. Mientras tanto, revisa lo que vas a construir:</p>
          <ol class="mt-4 space-y-3">
            @for (m of p.milestones; track m.id; let i = $index) {
              <li class="card p-4"><p class="font-semibold">{{ i + 1 }}. {{ m.title }}</p><p class="mt-1 text-sm text-slate-600">{{ m.description }}</p></li>
            }
          </ol>
        } @else {
          @for (m of p.milestones; track m.id; let i = $index) {
            <app-ai-activity kind="proyecto" [blockId]="m.id" [draftRef]="'project:' + p.slug + ':' + m.id" [title]="(i + 1) + '. ' + m.title" [points]="m.points ?? 50"
                             [prompt]="milestonePrompt(m)" [progress]="d.progress[m.id] ?? null"
                             [submitFn]="submitFor(m.id)" (done)="onDone($event)" />
          }
        }
      } @else {
        <app-spinner />
      }
    </section>
  `,
})
export class ProjectDetailPage {
  private readonly api = inject(Api);
  private readonly stats = inject(StatsStore);
  private readonly title = inject(Title);
  readonly slug = input.required<string>();

  protected readonly detail = signal<ProjectDetail | null>(null);
  protected readonly error = signal('');
  protected readonly saving = signal(false);
  protected readonly saveError = signal('');
  private readonly drafts = inject(Drafts);
  protected readonly repo = signal<Draft | null>(null);
  private readonly submitters = new Map<string, (a: string) => ReturnType<Api['evaluateMilestone']>>();

  constructor() {
    effect(() => this.load(this.slug()));
  }

  private load(slug: string): void {
    this.api.project(slug).subscribe({
      next: (d) => {
        this.detail.set(d);
        this.repo.set(this.drafts.open(`project:${slug}:repo`, d.repoUrl ?? ''));
        this.title.setTitle(`${d.project.title} · Forja`);
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  protected start(): void {
    this.saving.set(true);
    this.saveError.set('');
    this.api.startProject(this.slug(), (this.repo()?.value() ?? '').trim()).subscribe({
      next: () => {
        this.saving.set(false);
        this.load(this.slug());
      },
      error: (e) => {
        const errors = (e?.error?.errors ?? {}) as Record<string, string>;
        this.saveError.set(errors['repoUrl'] ?? errorMessage(e));
        this.saving.set(false);
      },
    });
  }

  protected milestonePrompt(m: Milestone): string {
    return `${m.description}\n\n**Entregables:**\n\n${m.deliverables.map((d) => `- ${d}`).join('\n')}`;
  }

  protected submitFor(id: string) {
    let fn = this.submitters.get(id);
    if (!fn) {
      fn = (answer: string) => this.api.evaluateMilestone(this.slug(), id, answer);
      this.submitters.set(id, fn);
    }
    return fn;
  }

  protected onDone(_r: ActivityResult): void {
    this.stats.refresh();
  }
}
