import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Api } from '../../core/api';
import { errorMessage } from '../../core/http-errors';
import { ProjectSummary } from '../../core/models';
import { ErrorBox } from '../../shared/error-box';
import { Spinner } from '../../shared/spinner';

@Component({
  selector: 'app-projects',
  imports: [RouterLink, Spinner, ErrorBox],
  template: `
    <section class="mx-auto max-w-6xl px-4 py-10">
      <h1 class="text-3xl font-bold tracking-tight">Proyectos integradores</h1>
      <p class="mt-2 max-w-3xl text-slate-600">
        Un proyecto real es lo que más pesa en tu hoja de vida. Elige uno (o los tres) y constrúyelo por hitos a medida que
        avanzas en la ruta. Cada hito lo evalúa la IA y al final tendrás un repositorio profesional para tu portafolio de GitHub.
      </p>
      @if (error()) {
        <div class="mt-6"><app-error-box [message]="error()" /></div>
      } @else if (loading()) {
        <app-spinner />
      } @else {
        <div class="mt-8 grid gap-6 lg:grid-cols-3">
          @for (item of projects(); track item.project.slug) {
            @let p = item.project;
            <article class="card flex flex-col p-6">
              <div class="flex items-center justify-between">
                <span class="chip bg-slate-100 text-slate-600">{{ p.domain }}</span>
                @if (item.started) { <span class="chip bg-green-100 text-green-700">En curso</span> }
              </div>
              <h2 class="mt-4 text-xl font-bold">{{ p.title }}</h2>
              <p class="mt-1 font-medium text-brand-700">{{ p.tagline }}</p>
              <p class="mt-3 flex-1 text-sm text-slate-600">{{ p.description }}</p>
              <div class="mt-4 flex flex-wrap gap-1.5">
                @for (t of p.stack; track t) { <span class="chip bg-slate-900 text-white">{{ t }}</span> }
              </div>
              <div class="mt-5 flex items-center justify-between text-sm text-slate-500">
                <span>{{ p.milestones.length }} hitos · ~{{ p.weeks }} semanas</span>
                <span>{{ item.milestonesPassed }}/{{ p.milestones.length }} ✓</span>
              </div>
              <a [routerLink]="['/proyectos', p.slug]" class="btn-primary mt-4">{{ item.started ? 'Continuar' : 'Ver proyecto' }}</a>
            </article>
          }
        </div>
      }
    </section>
  `,
})
export class Projects implements OnInit {
  private readonly api = inject(Api);
  protected readonly projects = signal<ProjectSummary[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');

  ngOnInit(): void {
    this.api.projects().subscribe({
      next: (p) => {
        this.projects.set(p);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
  }
}
