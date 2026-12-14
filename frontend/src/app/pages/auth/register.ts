import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Auth } from '../../core/auth';
import { errorMessage, fieldErrors } from '../../core/http-errors';
import { Logo } from '../../shared/logo';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink, Logo],
  template: `
    <section class="mx-auto max-w-md px-4 py-16">
      <div class="card p-8">
        <app-logo class="justify-center" />
        <h1 class="mt-6 text-center text-2xl font-bold">Crea tu cuenta</h1>
        <p class="mt-2 text-center text-sm text-slate-600">Gratis. Empieza desde cero y a tu ritmo.</p>
        <form [formGroup]="form" (ngSubmit)="submit()" class="mt-6 space-y-4" novalidate>
          <div>
            <label class="label" for="name">Nombre</label>
            <input id="name" class="input" formControlName="name" autocomplete="name" />
            @if (errors()['name']) { <p class="mt-1 text-xs text-red-600">{{ errors()['name'] }}</p> }
          </div>
          <div>
            <label class="label" for="email">Correo</label>
            <input id="email" type="email" class="input" formControlName="email" autocomplete="email" />
            @if (errors()['email']) { <p class="mt-1 text-xs text-red-600">{{ errors()['email'] }}</p> }
          </div>
          <div>
            <label class="label" for="password">Contraseña</label>
            <input id="password" type="password" class="input" formControlName="password" autocomplete="new-password" />
            <p class="mt-1 text-xs" [class]="errors()['password'] ? 'text-red-600' : 'text-slate-500'">
              {{ errors()['password'] ?? 'Mínimo 8 caracteres. Mejor una frase que una palabra.' }}
            </p>
          </div>
          @if (error()) {
            <p class="text-sm text-red-600" role="alert">{{ error() }}</p>
          }
          <button type="submit" class="btn-primary w-full" [disabled]="loading() || form.invalid">
            {{ loading() ? 'Creando cuenta…' : 'Crear cuenta' }}
          </button>
        </form>
        <p class="mt-6 text-center text-sm text-slate-600">
          ¿Ya tienes cuenta? <a routerLink="/ingresar" class="font-semibold text-brand-700">Ingresa</a>
        </p>
      </div>
    </section>
  `,
})
export class Register {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);

  protected readonly loading = signal(false);
  protected readonly error = signal('');
  protected readonly errors = signal<Record<string, string>>({});
  protected readonly form = inject(FormBuilder).nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(80)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  protected submit(): void {
    if (this.form.invalid) return;
    this.loading.set(true);
    this.error.set('');
    this.errors.set({});
    const { name, email, password } = this.form.getRawValue();
    this.auth.register(name, email, password).subscribe({
      next: () => this.router.navigateByUrl('/ruta'),
      error: (e) => {
        this.errors.set(fieldErrors(e));
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
  }
}
