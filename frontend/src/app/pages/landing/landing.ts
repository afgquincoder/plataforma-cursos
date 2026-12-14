import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';

import { Api } from '../../core/api';
import { PublicCourse } from '../../core/models';

@Component({
  selector: 'app-landing',
  imports: [RouterLink],
  template: `
    <!-- Hero -->
    <section class="relative overflow-hidden bg-slate-900 text-white">
      <div class="absolute inset-0 bg-[radial-gradient(ellipse_at_top_right,rgba(249,115,22,0.35),transparent_60%)]"></div>
      <div class="relative mx-auto grid max-w-6xl gap-10 px-4 py-20 md:grid-cols-2 md:py-28">
        <div>
          <span class="chip bg-white/10 text-brand-100">Ruta Full Stack · Java + Angular</span>
          <h1 class="mt-5 text-4xl font-extrabold leading-tight tracking-tight md:text-5xl">
            Aprende a programar <span class="text-brand-400">construyendo</span>, no solo viendo videos.
          </h1>
          <p class="mt-5 text-lg text-slate-300">
            Teoría corta, práctica en el navegador y en tu propio computador, y un mentor con IA que revisa tu código
            y tus decisiones. Desde cero hasta un proyecto de portafolio listo para buscar empleo.
          </p>
          <div class="mt-8 flex flex-wrap gap-3">
            <a routerLink="/registro" class="btn-primary px-6 py-3 text-base">Empezar gratis</a>
            <a href="#ruta" class="btn border border-white/20 px-6 py-3 text-base text-white hover:bg-white/10">Ver la ruta</a>
          </div>
        </div>
        <div class="hidden md:block">
          <div class="rounded-2xl border border-white/10 bg-slate-800/80 p-5 font-mono text-sm shadow-2xl">
            <div class="mb-4 flex gap-1.5"><span class="h-3 w-3 rounded-full bg-red-400"></span><span class="h-3 w-3 rounded-full bg-amber-400"></span><span class="h-3 w-3 rounded-full bg-green-400"></span></div>
            <pre class="text-slate-200"><span class="text-pink-400">public class</span> <span class="text-sky-300">Main</span> {{ '{' }}
  <span class="text-pink-400">public static void</span> <span class="text-sky-300">main</span>(String[] args) {{ '{' }}
    System.out.println(<span class="text-green-300">"¡Hola, Forja!"</span>);
  {{ '}' }}
{{ '}' }}</pre>
            <div class="mt-4 rounded-xl border border-green-400/30 bg-green-400/10 p-3 font-sans text-sm text-green-200">
              <p class="font-semibold">✅ 92/100 · ¡Aprobado! +15 puntos</p>
              <p class="mt-1 text-green-100/80">Buen uso de la convención de nombres. Siguiente paso: prueba leer el nombre desde los argumentos.</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Características -->
    <section class="mx-auto max-w-6xl px-4 py-20">
      <h2 class="text-center text-3xl font-bold tracking-tight">Una forma distinta de aprender</h2>
      <p class="mx-auto mt-3 max-w-2xl text-center text-slate-600">
        Bases sólidas de verdad: lo que piden las empresas, explicado para que se entienda.
      </p>
      <div class="mt-12 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
        @for (f of features; track f.title) {
          <article class="card p-6">
            <div class="text-3xl" aria-hidden="true">{{ f.icon }}</div>
            <h3 class="mt-4 font-bold">{{ f.title }}</h3>
            <p class="mt-2 text-sm text-slate-600">{{ f.text }}</p>
          </article>
        }
      </div>
    </section>

    <!-- Ruta -->
    <section id="ruta" class="border-y border-slate-200 bg-white">
      <div class="mx-auto max-w-6xl px-4 py-20">
        <h2 class="text-3xl font-bold tracking-tight">La ruta completa</h2>
        <p class="mt-3 max-w-2xl text-slate-600">
          De "¿qué es una variable?" a desplegar una aplicación Full Stack con Docker y CI/CD. Incluye patrones de diseño,
          buenas prácticas, arquitectura y seguridad.
        </p>
        <ol class="mt-10 grid gap-4 md:grid-cols-2">
          @for (c of route(); track c.slug; let i = $index) {
            <li class="flex gap-4 rounded-xl border border-slate-200 p-4">
              <span class="grid h-9 w-9 shrink-0 place-items-center rounded-lg bg-slate-900 text-sm font-bold text-white">{{ i }}</span>
              <div>
                <p class="text-xs font-semibold uppercase tracking-wide text-brand-700">{{ c.phase }}</p>
                <h3 class="font-semibold">{{ c.title }}</h3>
                <p class="mt-1 text-sm text-slate-600">{{ c.summary }}</p>
                @if (!c.available) {
                  <span class="chip mt-2 bg-slate-100 text-slate-500">Próximamente</span>
                }
              </div>
            </li>
          }
        </ol>
      </div>
    </section>

    <section class="mx-auto max-w-3xl px-4 py-20 text-center">
      <h2 class="text-3xl font-bold tracking-tight">¿Listo para tu primera línea de código?</h2>
      <p class="mt-3 text-slate-600">Es gratis. Solo necesitas ganas y 30 minutos al día.</p>
      <a routerLink="/registro" class="btn-primary mt-8 px-6 py-3 text-base">Crear mi cuenta</a>
    </section>
  `,
})
export class Landing {
  private readonly api = inject(Api);
  protected readonly route = toSignal(this.api.publicRoute().pipe(catchError(() => of([] as PublicCourse[]))), {
    initialValue: [] as PublicCourse[],
  });

  protected readonly features = [
    { icon: '📖', title: 'Teoría que se entiende', text: 'Lecciones cortas con ejemplos y diagramas. Sin relleno, directo a lo importante.' },
    { icon: '💻', title: 'Práctica real', text: 'Editor de código en el navegador y prácticas en tu IDE, terminal y Docker, como en el trabajo.' },
    { icon: '🧠', title: 'Mentor con IA', text: 'Evalúa tu código, tus diagramas y tus decisiones de arquitectura con retroalimentación concreta.' },
    { icon: '🚀', title: 'Proyecto de portafolio', text: 'Elige entre 3 proyectos integradores profesionales para mostrar en tu GitHub.' },
  ];
}
