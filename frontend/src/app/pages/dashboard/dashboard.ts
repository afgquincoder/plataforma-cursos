import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Api } from '../../core/api';
import { Auth } from '../../core/auth';
import { errorMessage } from '../../core/http-errors';
import { CourseSummary } from '../../core/models';
import { StatsStore } from '../../core/stats-store';
import { ErrorBox } from '../../shared/error-box';
import { Spinner } from '../../shared/spinner';

interface Phase {
  name: string;
  courses: CourseSummary[];
}

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, Spinner, ErrorBox],
  template: `
    <section class="mx-auto max-w-6xl px-4 py-10">
      <h1 class="text-3xl font-bold tracking-tight">Hola, {{ firstName() }} 👋</h1>
      <p class="mt-1 text-slate-600">{{ greeting() }}</p>

      <!-- Resumen -->
      <div class="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        @let s = statsStore.stats();
        <div class="card p-5">
          <p class="text-sm text-slate-500">Racha actual</p>
          <p class="mt-1 text-3xl font-extrabold">🔥 {{ s?.currentStreak ?? 0 }} <span class="text-base font-medium text-slate-500">días</span></p>
          <p class="mt-1 text-xs text-slate-500">Récord: {{ s?.longestStreak ?? 0 }} días</p>
        </div>
        <div class="card p-5">
          <p class="text-sm text-slate-500">Puntos</p>
          <p class="mt-1 text-3xl font-extrabold">⭐ {{ s?.points ?? 0 }}</p>
          <p class="mt-1 text-xs text-slate-500"><a routerLink="/ranking" class="underline">Ver ranking</a></p>
        </div>
        <div class="card p-5">
          <p class="text-sm text-slate-500">Lecciones completadas</p>
          <p class="mt-1 text-3xl font-extrabold">{{ s?.completedLessons ?? 0 }}<span class="text-base font-medium text-slate-500"> / {{ s?.totalLessons ?? 0 }}</span></p>
          <div class="mt-2 h-2 rounded-full bg-slate-100"><div class="h-2 rounded-full bg-brand-500" [style.width.%]="overall()"></div></div>
        </div>
        <div class="card flex flex-col justify-between bg-slate-900 p-5 text-white">
          @if (s?.continueWith; as next) {
            <div>
              <p class="text-sm text-slate-300">Continúa con</p>
              <p class="mt-1 font-semibold">{{ next.title }}</p>
            </div>
            <a [routerLink]="['/cursos', next.courseSlug, next.lessonSlug]" class="btn-primary mt-3">Seguir aprendiendo →</a>
          } @else {
            <p class="text-sm text-slate-300">¡Completaste todo lo disponible! Muy pronto llegan más cursos.</p>
            <a routerLink="/proyectos" class="btn-primary mt-3">Ir a proyectos</a>
          }
        </div>
      </div>

      @if (s && !s.activeToday && s.currentStreak > 0) {
        <p class="mt-4 rounded-xl border border-amber-200 bg-amber-50 p-3 text-sm text-amber-800">
          ⚠️ Aún no practicas hoy. Haz al menos una actividad para mantener tu racha de {{ s.currentStreak }} días.
        </p>
      }

      <!-- Ruta -->
      <h2 class="mt-12 text-xl font-bold">Tu ruta: Full Stack Java + Angular</h2>
      @if (loading()) {
        <app-spinner label="Cargando tu ruta…" />
      } @else if (error()) {
        <div class="mt-4"><app-error-box [message]="error()" [retryable]="true" (retry)="load()" /></div>
      } @else {
        @for (phase of phases(); track phase.name) {
          <h3 class="mt-8 text-xs font-bold uppercase tracking-wider text-brand-700">{{ phase.name }}</h3>
          <div class="mt-3 grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            @for (c of phase.courses; track c.slug) {
              @if (c.available) {
                <a [routerLink]="['/cursos', c.slug]" class="card group p-5 transition hover:-translate-y-0.5 hover:border-brand-300 hover:shadow-md">
                  <h4 class="font-semibold group-hover:text-brand-700">{{ c.title }}</h4>
                  <p class="mt-1 line-clamp-2 text-sm text-slate-600">{{ c.summary }}</p>
                  <div class="mt-4 flex items-center gap-3">
                    <div class="h-2 flex-1 rounded-full bg-slate-100">
                      <div class="h-2 rounded-full bg-green-500" [style.width.%]="percent(c)"></div>
                    </div>
                    <span class="text-xs font-medium text-slate-500">{{ c.completedLessons }}/{{ c.totalLessons }}</span>
                  </div>
                </a>
              } @else {
                <div class="card p-5 opacity-60" aria-disabled="true">
                  <div class="flex items-start justify-between gap-2">
                    <h4 class="font-semibold">{{ c.title }}</h4>
                    <span class="chip shrink-0 bg-slate-100 text-slate-500">Próximamente</span>
                  </div>
                  <p class="mt-1 line-clamp-2 text-sm text-slate-600">{{ c.summary }}</p>
                </div>
              }
            }
          </div>
        }
      }
    </section>
  `,
})
export class Dashboard implements OnInit {
  private readonly api = inject(Api);
  private readonly auth = inject(Auth);
  protected readonly statsStore = inject(StatsStore);

  protected readonly courses = signal<CourseSummary[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');

  protected readonly firstName = computed(() => (this.auth.user()?.name ?? '').split(' ')[0]);
  protected readonly phases = computed<Phase[]>(() => {
    const map = new Map<string, CourseSummary[]>();
    for (const c of this.courses()) {
      map.set(c.phase, [...(map.get(c.phase) ?? []), c]);
    }
    return [...map.entries()].map(([name, courses]) => ({ name, courses }));
  });
  protected readonly overall = computed(() => {
    const s = this.statsStore.stats();
    return s && s.totalLessons > 0 ? (100 * s.completedLessons) / s.totalLessons : 0;
  });

  ngOnInit(): void {
    this.statsStore.refresh();
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.api.courses().subscribe({
      next: (c) => {
        this.courses.set(c);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
  }

  protected percent(c: CourseSummary): number {
    return c.totalLessons ? (100 * c.completedLessons) / c.totalLessons : 0;
  }

  protected greeting(): string {
    const hour = new Date().getHours();
    if (hour < 12) return 'Buenos días. Un poco de práctica cada día hace la diferencia.';
    if (hour < 19) return 'Buenas tardes. ¿Listo para seguir construyendo?';
    return 'Buenas noches. Una lección corta antes de dormir también cuenta.';
  }
}
