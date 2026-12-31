import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Auth } from '../../core/auth';
import { errorMessage, fieldErrors } from '../../core/http-errors';
import { Logo } from '../../shared/logo';

/** Recuperar la contraseña: pide el correo, y luego el código que llegó y la contraseña nueva. */
@Component({
  selector: 'app-recover',
  imports: [ReactiveFormsModule, RouterLink, Logo],
  template: `
    <section class="mx-auto max-w-md px-4 py-16">
      <div class="card p-8">
        <app-logo class="justify-center" />
        <h1 class="mt-6 text-center text-2xl font-bold">Recupera tu contraseña</h1>
        @if (!sent()) {
          <p class="mt-2 text-center text-sm text-slate-600">Te enviaremos un código de 6 números a tu correo.</p>
          <form [formGroup]="emailForm" (ngSubmit)="requestCode()" class="mt-6 space-y-4" novalidate>
            <div>
              <label class="label" for="email">Correo</label>
              <input id="email" type="email" class="input" formControlName="email" autocomplete="email" />
            </div>
            @if (error()) { <p class="text-sm text-red-600" role="alert">{{ error() }}</p> }
            <button type="submit" class="btn-primary w-full" [disabled]="loading() || emailForm.invalid">
              {{ loading() ? 'Enviando…' : 'Enviar código' }}
            </button>
          </form>
        } @else {
          <p class="mt-4 rounded-lg bg-green-50 p-3 text-sm text-green-800" role="status">
            Si {{ emailForm.value.email }} tiene una cuenta, el código llegará en un momento. Vence en 15 minutos. Revisa también la carpeta de spam.
          </p>
          <form [formGroup]="resetForm" (ngSubmit)="reset()" class="mt-6 space-y-4" novalidate>
            <div>
              <label class="label" for="code">Código</label>
              <input id="code" class="input font-mono tracking-widest" formControlName="code" inputmode="numeric" maxlength="6" autocomplete="one-time-code" />
            </div>
            <div>
              <label class="label" for="password">Contraseña nueva</label>
              <input id="password" type="password" class="input" formControlName="password" autocomplete="new-password" />
              <p class="mt-1 text-xs text-slate-500">Mínimo 8 caracteres. Mejor una frase que una palabra.</p>
            </div>
            @if (error()) { <p class="text-sm text-red-600" role="alert">{{ error() }}</p> }
            <button type="submit" class="btn-primary w-full" [disabled]="loading() || resetForm.invalid">
              {{ loading() ? 'Guardando…' : 'Guardar e ingresar' }}
            </button>
          </form>
          <button type="button" class="mt-4 w-full text-center text-sm text-slate-500 underline" (click)="again()">Pedir otro código</button>
        }
        <p class="mt-6 text-center text-sm text-slate-600">
          <a routerLink="/ingresar" class="font-semibold text-brand-700">Volver</a>
        </p>
      </div>
    </section>
  `,
})
export class Recover implements OnInit {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder).nonNullable;

  readonly correo = input<string>();

  protected readonly sent = signal(false);
  protected readonly loading = signal(false);
  protected readonly error = signal('');
  protected readonly emailForm = this.fb.group({ email: ['', [Validators.required, Validators.email]] });
  protected readonly resetForm = this.fb.group({
    code: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  ngOnInit(): void {
    this.emailForm.setValue({ email: this.correo() ?? this.auth.user()?.email ?? '' });
  }

  protected requestCode(): void {
    if (this.emailForm.invalid || this.loading()) return;
    this.begin();
    this.auth.forgotPassword(this.emailForm.getRawValue().email).subscribe({
      next: () => {
        this.sent.set(true);
        this.loading.set(false);
      },
      error: (e) => this.fail(e),
    });
  }

  protected reset(): void {
    if (this.resetForm.invalid || this.loading()) return;
    this.begin();
    const { code, password } = this.resetForm.getRawValue();
    this.auth.resetPassword(this.emailForm.getRawValue().email, code, password).subscribe({
      next: () => this.router.navigateByUrl('/ruta'),
      error: (e) => this.fail(e),
    });
  }

  protected again(): void {
    this.sent.set(false);
    this.error.set('');
    this.resetForm.reset();
  }

  private begin(): void {
    this.loading.set(true);
    this.error.set('');
  }

  private fail(e: unknown): void {
    this.error.set(Object.values(fieldErrors(e))[0] ?? errorMessage(e));
    this.loading.set(false);
  }
}
