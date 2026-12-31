import { Component, effect, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { Auth } from '../core/auth';
import { KeepAwake } from '../core/keep-awake';
import { ServerStatus } from '../core/server-status';
import { StatsStore } from '../core/stats-store';
import { Logo } from '../shared/logo';
import { Assistant } from './assistant';
import { PasswordCheck } from './password-check';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Logo, PasswordCheck, Assistant],
  template: `
    <div class="flex min-h-screen flex-col">
      <header class="sticky top-0 z-30 border-b border-slate-200 bg-white/90 backdrop-blur">
        <nav class="mx-auto flex h-16 max-w-6xl items-center gap-6 px-4" aria-label="Principal">
          <a [routerLink]="auth.isLoggedIn() ? '/ruta' : '/'" class="flex items-center gap-2" aria-label="Forja, inicio">
            <app-logo />
          </a>
          @if (auth.isLoggedIn()) {
            <div class="hidden items-center gap-1 text-sm font-medium sm:flex">
              @for (link of links; track link.path) {
                <a [routerLink]="link.path" routerLinkActive="bg-slate-100 text-slate-900"
                   class="rounded-lg px-3 py-2 text-slate-600 hover:text-slate-900">{{ link.label }}</a>
              }
            </div>
            <div class="ml-auto flex items-center gap-3">
              @if (stats.stats(); as s) {
                <span class="chip bg-amber-100 text-amber-800" title="Racha de días seguidos practicando">
                  🔥 {{ s.currentStreak }}
                </span>
                <span class="chip bg-brand-100 text-brand-700" title="Puntos totales">⭐ {{ s.points }}</span>
              }
              <details class="relative">
                <summary class="flex cursor-pointer list-none items-center gap-2 rounded-full p-1 hover:bg-slate-100">
                  <span class="grid h-8 w-8 place-items-center rounded-full bg-slate-900 text-sm font-bold text-white">
                    {{ initial() }}
                  </span>
                </summary>
                <div class="absolute right-0 mt-2 w-56 rounded-xl border border-slate-200 bg-white p-2 shadow-lg">
                  <p class="truncate px-3 py-2 text-sm text-slate-500">{{ auth.user()?.email }}</p>
                  @for (link of links; track link.path) {
                    <a [routerLink]="link.path" class="block rounded-lg px-3 py-2 text-sm hover:bg-slate-100 sm:hidden">{{ link.label }}</a>
                  }
                  <button type="button" (click)="auth.logout()" class="w-full rounded-lg px-3 py-2 text-left text-sm text-red-600 hover:bg-red-50">
                    Cerrar sesión
                  </button>
                </div>
              </details>
            </div>
          } @else {
            <div class="ml-auto flex items-center gap-2">
              <a routerLink="/ingresar" class="btn-ghost">Ingresar</a>
              <a routerLink="/registro" class="btn-primary">Empezar gratis</a>
            </div>
          }
        </nav>
      </header>

      @if (server.waking()) {
        <div class="border-b border-amber-200 bg-amber-50 px-4 py-2 text-center text-sm text-amber-900" role="status">
          <span class="mr-2 inline-block h-3 w-3 animate-spin rounded-full border-2 border-amber-300 border-t-amber-700 align-middle"></span>
          El servidor está despertando (estuvo inactivo un rato). Esto puede tardar hasta un minuto; seguimos intentando por ti.
        </div>
      }

      <main class="flex-1">
        <router-outlet />
      </main>

      <footer class="border-t border-slate-200 bg-white">
        <div class="mx-auto flex max-w-6xl flex-col gap-2 px-4 py-6 text-sm text-slate-500 sm:flex-row sm:justify-between">
          <p>Forja · Aprende desarrollo Full Stack construyendo.</p>
          <p>Hecho con Java, Spring Boot y Angular.</p>
        </div>
      </footer>

      @if (auth.isLoggedIn()) {
        <app-assistant />
      }
      <app-password-check />
    </div>
  `,
})
export class Shell {
  protected readonly auth = inject(Auth);
  protected readonly stats = inject(StatsStore);
  protected readonly server = inject(ServerStatus);
  protected readonly links = [
    { path: '/ruta', label: 'Mi ruta' },
    { path: '/proyectos', label: 'Proyectos' },
    { path: '/ranking', label: 'Ranking' },
  ];

  constructor() {
    inject(KeepAwake).start();
    effect(() => {
      if (this.auth.isLoggedIn()) {
        this.stats.refresh();
      } else {
        this.stats.clear();
      }
    });
  }

  protected initial(): string {
    return (this.auth.user()?.name ?? '?').charAt(0).toUpperCase();
  }
}
