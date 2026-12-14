import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink],
  template: `
    <section class="mx-auto max-w-lg px-4 py-24 text-center">
      <p class="text-6xl font-extrabold text-brand-600">404</p>
      <h1 class="mt-4 text-2xl font-bold">Esta página no existe</h1>
      <p class="mt-2 text-slate-600">Quizás el enlace está mal escrito o la lección cambió de lugar.</p>
      <a routerLink="/" class="btn-primary mt-6">Volver al inicio</a>
    </section>
  `,
})
export class NotFound {}
