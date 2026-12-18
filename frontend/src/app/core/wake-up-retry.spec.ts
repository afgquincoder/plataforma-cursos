import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { wakeUpRetryInterceptor } from './http-errors';
import { ServerStatus } from './server-status';

describe('wakeUpRetryInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let status: ServerStatus;

  beforeEach(() => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([wakeUpRetryInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    status = TestBed.inject(ServerStatus);
  });

  afterEach(() => vi.useRealTimers());

  it('reintenta un GET con 502 mientras el servidor despierta', () => {
    let body: unknown;
    http.get('/api/courses').subscribe((b) => (body = b));

    backend.expectOne('/api/courses').flush(null, { status: 502, statusText: 'Bad Gateway' });
    expect(status.waking()).toBe(true);

    vi.advanceTimersByTime(2000);
    backend.expectOne('/api/courses').flush([{ slug: 'x' }]);

    expect(body).toEqual([{ slug: 'x' }]);
    expect(status.waking()).toBe(false);
  });

  it('no reintenta los POST para no duplicar acciones', () => {
    let failed = false;
    http.post('/api/auth/login', {}).subscribe({ error: () => (failed = true) });
    backend.expectOne('/api/auth/login').flush(null, { status: 502, statusText: 'Bad Gateway' });
    vi.advanceTimersByTime(5000);
    backend.expectNone('/api/auth/login');
    expect(failed).toBe(true);
  });
});
