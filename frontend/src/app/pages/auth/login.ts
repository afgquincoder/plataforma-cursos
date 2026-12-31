import { Component, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Auth } from '../../core/auth';
import { errorMessage } from '../../core/http-errors';
import { Logo } from '../../shared/logo';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink, Logo],
  template: `
    <section class="mx-auto max-w-md px-4 py-16">
      <div class="card p-8">
        <app-logo class="justify-center" />
        <h1 class="mt-6 text-center text-2xl font-bold">Bienvenido de nuevo</h1>
        @if (expirada()) {
          <p class="mt-4 rounded-lg bg-amber-50 p-3 text-sm text-amber-800">Tu sesión venció. Ingresa de nuevo para continuar.</p>
        }
        <form [formGroup]="form" (ngSubmit)="submit()" class="mt-6 space-y-4" novalidate>
          <div>
            <label class="label" for="email">Correo</label>
            <input id="email" type="email" class="input" formControlName="email" autocomplete="email" />
          </div>
          <div>
            <label class="label" for="password">Contraseña</label>
            <input id="password" type="password" class="input" formControlName="password" autocomplete="current-password" />
          </div>
          @if (error()) {
            <p class="text-sm text-red-600" role="alert">{{ error() }}</p>
          }
          <button type="submit" class="btn-primary w-full" [disabled]="loading() || form.invalid">
            {{ loading() ? 'Ingresando…' : 'Ingresar' }}
          </button>
        </form>
        <p class="mt-4 text-center text-sm">
          <a routerLink="/recuperar" [queryParams]="{ correo: form.value.email || null }" class="text-slate-500 underline">¿Olvidaste tu contraseña?</a>
        </p>
        <p class="mt-6 text-center text-sm text-slate-600">
          ¿No tienes cuenta? <a routerLink="/registro" class="font-semibold text-brand-700">Créala gratis</a>
        </p>
      </div>
    </section>
  `,
})
export class Login {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);

  readonly volver = input<string>();
  readonly expirada = input<string>();

  protected readonly loading = signal(false);
  protected readonly error = signal('');
  protected readonly form = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  protected submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.error.set('');
    const { email, password } = this.form.getRawValue();
    this.auth.login(email, password).subscribe({
      next: () => this.router.navigateByUrl(this.safeReturnUrl()),
      error: (e) => {
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
  }

  /** Solo rutas internas: evita redirecciones abiertas a sitios externos. */
  private safeReturnUrl(): string {
    const url = this.volver();
    return url && url.startsWith('/') && !url.startsWith('//') ? url : '/ruta';
  }
}
