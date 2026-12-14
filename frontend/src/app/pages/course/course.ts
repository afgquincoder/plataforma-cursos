import { Component, effect, inject, input, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';

import { Api } from '../../core/api';
import { errorMessage } from '../../core/http-errors';
import { CourseDetail } from '../../core/models';
import { ErrorBox } from '../../shared/error-box';
import { Spinner } from '../../shared/spinner';

@Component({
  selector: 'app-course',
  imports: [RouterLink, Spinner, ErrorBox],
  template: `
    <section class="mx-auto max-w-4xl px-4 py-10">
      <a routerLink="/ruta" class="text-sm font-medium text-slate-500 hover:text-slate-800">← Mi ruta</a>
      @if (error()) {
        <div class="mt-6"><app-error-box [message]="error()" /></div>
      } @else if (detail(); as d) {
        <p class="mt-6 text-xs font-bold uppercase tracking-wider text-brand-700">{{ d.course.phase }}</p>
        <h1 class="mt-1 text-3xl font-bold tracking-tight">{{ d.course.title }}</h1>
        <p class="mt-2 text-slate-600">{{ d.course.summary }}</p>

        @if (!d.course.available) {
          <p class="mt-8 rounded-xl bg-slate-100 p-4 text-slate-600">Este curso estará disponible pronto. 🚧</p>
        }

        <ol class="mt-8 space-y-3">
          @for (l of d.lessons; track l.slug; let i = $index) {
            <li>
              <a [routerLink]="['/cursos', d.course.slug, l.slug]"
                 class="card flex items-center gap-4 p-4 transition hover:border-brand-300 hover:shadow-md">
                <span class="grid h-10 w-10 shrink-0 place-items-center rounded-full text-sm font-bold"
                      [class]="l.completed ? 'bg-green-100 text-green-700' : 'bg-slate-100 text-slate-600'">
                  {{ l.completed ? '✓' : i + 1 }}
                </span>
                <div class="min-w-0 flex-1">
                  <h2 class="font-semibold">{{ l.title }}</h2>
                  <p class="truncate text-sm text-slate-600">{{ l.summary }}</p>
                </div>
                <div class="hidden shrink-0 text-right text-xs text-slate-500 sm:block">
                  <p>⏱ {{ l.minutes }} min</p>
                  <p>{{ l.activities }} actividades</p>
                </div>
              </a>
            </li>
          }
        </ol>
      } @else {
        <app-spinner />
      }
    </section>
  `,
})
export class CoursePage {
  private readonly api = inject(Api);
  private readonly title = inject(Title);
  readonly courseSlug = input.required<string>();

  protected readonly detail = signal<CourseDetail | null>(null);
  protected readonly error = signal('');

  constructor() {
    effect(() => {
      const slug = this.courseSlug();
      this.detail.set(null);
      this.error.set('');
      this.api.course(slug).subscribe({
        next: (d) => {
          this.detail.set(d);
          this.title.setTitle(`${d.course.title} · Forja`);
        },
        error: (e) => this.error.set(errorMessage(e)),
      });
    });
  }
}
