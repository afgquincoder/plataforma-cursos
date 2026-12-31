import { Component, ElementRef, effect, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { NavigationEnd, Router } from '@angular/router';
import { filter, fromEvent, merge } from 'rxjs';

import { Auth } from '../core/auth';
import { errorMessage } from '../core/http-errors';

/**
 * Cada 72 horas pide la contraseña para que no se olvide. Va encima de la página actual, sin cerrar
 * la sesión ni perder lo escrito. Se revisa al navegar o volver a la pestaña, no en mitad de una respuesta.
 */
@Component({
  selector: 'app-password-check',
  template: `
    @if (due()) {
      <dialog #dialog class="card m-auto w-full max-w-sm p-6 backdrop:bg-slate-900/60" aria-labelledby="password-check-title"
              (cancel)="$event.preventDefault()" (close)="dialog.showModal()">
        <h2 id="password-check-title" class="text-lg font-bold">¿Recuerdas tu contraseña?</h2>
        <p class="mt-2 text-sm text-slate-600">
          Te la pedimos cada 3 días para que no se te olvide. Tu sesión sigue abierta y vuelves justo a donde ibas.
        </p>
        <form class="mt-4 space-y-4" (submit)="$event.preventDefault(); confirm(password.value)">
          <input type="email" class="hidden" autocomplete="username" [value]="auth.user()?.email" readonly />
          <div>
            <label class="label" for="password-check">Contraseña</label>
            <input #password id="password-check" type="password" class="input" autocomplete="off" autofocus required />
          </div>
          @if (error()) {
            <p class="text-sm text-red-600" role="alert">{{ error() }}</p>
          }
          <button type="submit" class="btn-primary w-full" [disabled]="loading()">
            {{ loading() ? 'Comprobando…' : 'Continuar' }}
          </button>
        </form>
        <div class="mt-4 flex justify-between text-sm">
          <button type="button" class="text-slate-500 underline" (click)="auth.logout()">Cerrar sesión</button>
          <button type="button" class="text-slate-500 underline" (click)="recover()">La olvidé</button>
          @if (error()) {
            <button type="button" class="text-slate-500 underline" (click)="postpone()">Seguir por ahora</button>
          }
        </div>
      </dialog>
    }
  `,
})
export class PasswordCheck {
  protected readonly auth = inject(Auth);
  private readonly router = inject(Router);

  protected readonly due = signal(false);
  protected readonly loading = signal(false);
  protected readonly error = signal('');
  private readonly dialog = viewChild<ElementRef<HTMLDialogElement>>('dialog');
  /** Salida para quien no la recuerda en el momento: vuelve a preguntar al abrir la app de nuevo. */
  private postponed = false;

  constructor() {
    merge(
      this.router.events.pipe(filter((e) => e instanceof NavigationEnd)),
      fromEvent(document, 'visibilitychange'),
    )
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.check());
    effect(() => {
      const dialog = this.dialog()?.nativeElement;
      if (dialog && !dialog.open) dialog.showModal();
    });
  }

  private check(): void {
    const user = this.auth.user();
    this.due.set(!!user && !this.postponed && Date.now() >= Date.parse(user.passwordDueAt));
  }

  protected confirm(password: string): void {
    const user = this.auth.user();
    if (!user || !password || this.loading()) return;
    this.loading.set(true);
    this.error.set('');
    // Volver a ingresar renueva la cookie y reinicia las 72 horas.
    this.auth.login(user.email, password).subscribe({
      next: () => this.close(),
      error: (e) => {
        this.loading.set(false);
        this.error.set(
          e instanceof HttpErrorResponse && e.status === 401 ? 'Esa no es tu contraseña. Inténtalo de nuevo.' : errorMessage(e),
        );
      },
    });
  }

  protected postpone(): void {
    this.postponed = true;
    this.close();
  }

  protected recover(): void {
    this.postpone();
    this.router.navigateByUrl('/recuperar');
  }

  private close(): void {
    this.due.set(false);
    this.loading.set(false);
    this.error.set('');
  }
}
