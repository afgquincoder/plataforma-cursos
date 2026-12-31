import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { KeepAwake } from './keep-awake';

const MINUTE = 60_000;

describe('KeepAwake', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    TestBed.inject(KeepAwake).start();
  });

  afterEach(() => vi.useRealTimers());

  it('consulta el servidor cada 10 minutos y se detiene tras una hora sin uso', () => {
    vi.advanceTimersByTime(60 * MINUTE);
    expect(http.match('/api/auth/csrf').length).toBe(6);
    vi.advanceTimersByTime(180 * MINUTE);
    expect(http.match('/api/auth/csrf').length).toBe(0);
  });

  it('despierta el servidor apenas el estudiante vuelve', () => {
    vi.advanceTimersByTime(240 * MINUTE);
    http.match('/api/auth/csrf');
    document.dispatchEvent(new Event('pointerdown'));
    expect(http.match('/api/auth/csrf').length).toBe(1);
  });
});
