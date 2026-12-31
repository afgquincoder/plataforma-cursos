import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { Draft } from './draft';

describe('Draft', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.useFakeTimers();
  });
  afterEach(() => {
    vi.restoreAllMocks();
    vi.useRealTimers();
  });

  const pause = () => vi.advanceTimersByTime(2000);

  it('recupera lo escrito y el historial al recargar', () => {
    const d = new Draft('k', 'original');
    d.edit('uno');
    pause();
    d.edit('uno dos');
    const reloaded = new Draft('k', 'original');
    expect(reloaded.value()).toBe('uno dos');
    reloaded.undo();
    expect(reloaded.value()).toBe('uno');
    reloaded.undo();
    expect(reloaded.value()).toBe('original');
    expect(reloaded.canUndo()).toBe(false);
    reloaded.redo();
    expect(reloaded.value()).toBe('uno');
  });

  it('agrupa lo tecleado seguido y volver al original también se puede deshacer', () => {
    const d = new Draft('k', '');
    for (const v of ['h', 'ho', 'hola']) d.edit(v);
    d.restoreOriginal();
    expect(d.value()).toBe('');
    d.undo();
    expect(d.value()).toBe('hola');
    d.undo();
    expect(d.value()).toBe('');
  });

  it('muestra lo enviado desde otro equipo solo si no hay cambios pendientes', () => {
    const d = new Draft('k', 'a');
    d.edit('b');
    d.markSent('b');
    expect(new Draft('k', 'c').value()).toBe('c');
    pause();
    d.edit('b pendiente');
    const other = new Draft('k', 'c');
    expect(other.value()).toBe('b pendiente');
    other.undo();
    expect(other.value()).toBe('c');
  });

  it('limita el historial sin perder el original ni lo último', () => {
    const d = new Draft('k', 'original');
    for (let i = 0; i < 80; i++) {
      pause();
      d.edit(`v${i}`);
    }
    expect(d.value()).toBe('v79');
    while (d.canUndo()) d.undo();
    expect(d.value()).toBe('original');
  });

  it('avisa si el navegador no deja guardar, sin perder lo que hay en pantalla', () => {
    vi.spyOn(Storage.prototype, 'setItem').mockImplementation(() => {
      throw new Error('QuotaExceededError');
    });
    const d = new Draft('k', '');
    d.edit('texto');
    expect(d.saved()).toBe(false);
    expect(d.value()).toBe('texto');
  });
});
