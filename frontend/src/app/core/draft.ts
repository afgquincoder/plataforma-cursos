import { Injectable, computed, inject, signal } from '@angular/core';

import { Auth } from './auth';

interface Stored {
  /** Valor original: lo último enviado o el contenido inicial de la actividad. */
  base: string;
  /** Versiones por las que ha pasado el borrador; `index` señala la actual. */
  states: string[];
  index: number;
}

/** Cambios seguidos dentro de este lapso cuentan como un solo paso de "Deshacer". */
const GROUP_PAUSE_MS = 1000;
const GROUP_MAX_MS = 10_000;
const MAX_STATES = 50;
const MAX_CHARS = 100_000;

/**
 * Borrador con historial. Cada cambio se guarda al instante en el navegador, así que sobrevive a recargas,
 * cierres y caídas del servidor. El original nunca se pierde: siempre se puede volver a él.
 */
export class Draft {
  private readonly state = signal<Stored>({ base: '', states: [''], index: 0 });
  private groupStart = 0;
  private lastEdit = 0;

  readonly value = computed(() => this.state().states[this.state().index]);
  readonly canUndo = computed(() => this.state().index > 0);
  readonly canRedo = computed(() => this.state().index < this.state().states.length - 1);
  readonly changed = computed(() => this.value() !== this.state().base);
  /** false si el navegador no dejó guardar (sin espacio o almacenamiento bloqueado). */
  readonly saved = signal(true);

  constructor(
    private readonly key: string,
    original: string,
  ) {
    this.state.set(reconcile(read(key), original));
  }

  edit(value: string): void {
    if (value === this.value()) return;
    const now = Date.now();
    const { base, states, index } = this.state();
    const sameGroup =
      index > 0 && states[index] !== base && now - this.lastEdit < GROUP_PAUSE_MS && now - this.groupStart < GROUP_MAX_MS;
    if (!sameGroup) this.groupStart = now;
    this.lastEdit = now;
    const next = [...states.slice(0, sameGroup ? index : index + 1), value];
    this.save(trim({ base, states: next, index: next.length - 1 }));
  }

  /** Cambio puntual (botón, opción elegida): siempre es un paso propio de "Deshacer". */
  replace(value: string): void {
    this.lastEdit = 0;
    this.edit(value);
    this.lastEdit = 0;
  }

  undo(): void {
    this.move(-1);
  }

  redo(): void {
    this.move(1);
  }

  restoreOriginal(): void {
    this.replace(this.state().base);
  }

  /** Lo enviado pasa a ser el original. */
  markSent(value: string): void {
    this.save({ ...this.state(), base: value });
  }

  private move(step: number): void {
    const s = this.state();
    const index = s.index + step;
    if (index < 0 || index >= s.states.length) return;
    this.lastEdit = 0;
    this.save({ ...s, index });
  }

  private save(s: Stored): void {
    this.state.set(s);
    // Sin espacio: es preferible perder el historial que lo escrito.
    this.saved.set(write(this.key, s) || write(this.key, { base: s.base, states: [s.base, s.states[s.index]], index: 1 }));
  }
}

/** Une lo guardado con el original que llega del servidor, que pudo cambiar (por ejemplo, desde otro equipo). */
function reconcile(stored: Stored | null, original: string): Stored {
  if (!stored) return { base: original, states: [original], index: 0 };
  if (stored.base === original) return stored;
  const current = stored.states[stored.index];
  if (current === original) return { ...stored, base: original };
  const past = stored.states.slice(0, stored.index + 1);
  // Sin cambios pendientes se muestra el nuevo original; si los hay, gana lo escrito y el original queda un paso atrás.
  const states = current === stored.base ? [...past, original] : [...past, original, current];
  return trim({ base: original, states, index: states.length - 1 });
}

/** Limita el historial quitando los pasos más viejos; conserva el primero. */
function trim(s: Stored): Stored {
  const states = [...s.states];
  let chars = states.reduce((n, v) => n + v.length, 0);
  while (states.length > 2 && (states.length > MAX_STATES || chars > MAX_CHARS)) {
    chars -= states.splice(1, 1)[0].length;
  }
  return { ...s, states, index: states.length - 1 };
}

function read(key: string): Stored | null {
  try {
    const s = JSON.parse(localStorage.getItem(key) ?? 'null') as Stored | null;
    const valid =
      s && typeof s.base === 'string' && Array.isArray(s.states) && s.states.every((v) => typeof v === 'string') &&
      typeof s.states[s.index] === 'string';
    return valid ? s : null;
  } catch {
    return null;
  }
}

function write(key: string, s: Stored): boolean {
  try {
    localStorage.setItem(key, JSON.stringify(s));
    return true;
  } catch {
    return false;
  }
}

/** Abre borradores separados por usuario, para no mezclar cuentas en el mismo navegador. */
@Injectable({ providedIn: 'root' })
export class Drafts {
  private readonly auth = inject(Auth);

  open(ref: string, original: string): Draft {
    return new Draft(`forja.draft:${this.auth.user()?.id ?? 0}:${ref}`, original);
  }
}
