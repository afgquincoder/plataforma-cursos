import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { beforeEach, describe, expect, it } from 'vitest';

import { Auth } from './auth';

describe('Auth', () => {
  let auth: Auth;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])] });
    auth = TestBed.inject(Auth);
    http = TestBed.inject(HttpTestingController);
  });

  it('guarda el usuario al iniciar sesión', () => {
    auth.login('ana@correo.co', 'secreta123').subscribe();
    const req = http.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, name: 'Ana', email: 'ana@correo.co', role: 'STUDENT', passwordDueAt: '2026-01-04T00:00:00Z' });
    expect(auth.isLoggedIn()).toBe(true);
    expect(auth.user()?.name).toBe('Ana');
  });

  it('al iniciar sin sesión queda como visitante', async () => {
    const init = auth.init();
    http.expectOne('/api/auth/csrf').flush({});
    await Promise.resolve();
    await new Promise((r) => setTimeout(r));
    http.expectOne('/api/auth/me').flush(null, { status: 401, statusText: 'Unauthorized' });
    await init;
    expect(auth.isLoggedIn()).toBe(false);
  });
});
