import { HttpErrorResponse } from '@angular/common/http';
import { describe, expect, it } from 'vitest';

import { errorMessage, fieldErrors } from './http-errors';

describe('errorMessage', () => {
  it('usa el detalle del Problem Details del backend', () => {
    const error = new HttpErrorResponse({ status: 409, error: { status: 409, detail: 'Ya existe una cuenta con ese correo.' } });
    expect(errorMessage(error)).toBe('Ya existe una cuenta con ese correo.');
  });

  it('explica el arranque en frío cuando el servidor no responde', () => {
    expect(errorMessage(new HttpErrorResponse({ status: 0 }))).toContain('despertar');
  });

  it('extrae los errores por campo', () => {
    const error = new HttpErrorResponse({ status: 400, error: { status: 400, errors: { email: 'Correo no válido' } } });
    expect(fieldErrors(error)).toEqual({ email: 'Correo no válido' });
  });
});
