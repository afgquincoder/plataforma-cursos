import { Injectable, computed, effect, inject, signal, untracked } from '@angular/core';
import { Subscription } from 'rxjs';

import { Api } from './api';
import { Auth } from './auth';
import { errorMessage } from './http-errors';
import { AssistantReference, AssistantTurn } from './models';

export interface ChatMessage extends AssistantTurn {
  references?: AssistantReference[];
}

const MAX_MESSAGES = 40;
/** Límites que valida la API. */
const MAX_HISTORY = 8;
const MAX_HISTORY_CHARS = 8000;

/**
 * Conversación con el asistente de dudas. Vive fuera del panel para que cambiar de página no la interrumpa,
 * y se guarda en el navegador para que sobreviva a una recarga.
 */
@Injectable({ providedIn: 'root' })
export class AssistantChat {
  private readonly api = inject(Api);
  private readonly auth = inject(Auth);
  private readonly userId = computed(() => this.auth.user()?.id ?? null);

  /** Lección abierta, o la última que se abrió. */
  readonly lesson = signal<{ id: number; title: string } | null>(null);
  readonly messages = signal<ChatMessage[]>([]);
  readonly sending = signal(false);
  readonly error = signal('');
  private request?: Subscription;

  constructor() {
    // Cada usuario tiene su conversación, aunque compartan el navegador.
    effect(() => {
      const id = this.userId();
      untracked(() => {
        this.cancel();
        this.messages.set(id === null ? [] : read(key(id)));
      });
    });
  }

  ask(question: string): void {
    const text = question.trim();
    if (!text || this.sending()) return;
    // Si la pregunta anterior falló y se escribe otra, la nueva la reemplaza.
    const previous = this.messages().at(-1)?.fromStudent ? this.messages().slice(0, -1) : this.messages();
    this.save([...previous, { fromStudent: true, text }]);
    this.send();
  }

  /** Reenvía la última pregunta, que quedó sin respuesta. */
  retry(): void {
    if (!this.sending() && this.messages().at(-1)?.fromStudent) this.send();
  }

  clear(): void {
    this.cancel();
    this.save([]);
  }

  private send(): void {
    const all = this.messages();
    const history = all
      .slice(0, -1)
      .slice(-MAX_HISTORY)
      .map(({ fromStudent, text }) => ({ fromStudent, text: text.slice(0, MAX_HISTORY_CHARS) }));
    this.error.set('');
    this.sending.set(true);
    this.request = this.api.ask(all.at(-1)!.text, this.lesson()?.id ?? null, history).subscribe({
      next: (reply) => {
        this.sending.set(false);
        this.save([...this.messages(), { fromStudent: false, text: reply.answer, references: reply.references }]);
      },
      error: (e) => {
        this.sending.set(false);
        this.error.set(errorMessage(e));
      },
    });
  }

  private cancel(): void {
    this.request?.unsubscribe();
    this.sending.set(false);
    this.error.set('');
  }

  private save(messages: ChatMessage[]): void {
    const kept = messages.slice(-MAX_MESSAGES);
    this.messages.set(kept);
    const id = this.userId();
    if (id === null) return;
    try {
      localStorage.setItem(key(id), JSON.stringify(kept));
    } catch {
      /* sin espacio o almacenamiento bloqueado: la conversación sigue en pantalla */
    }
  }
}

function key(userId: number): string {
  return `forja:asistente:${userId}`;
}

function read(storageKey: string): ChatMessage[] {
  try {
    const value: unknown = JSON.parse(localStorage.getItem(storageKey) ?? '[]');
    return Array.isArray(value) ? value : [];
  } catch {
    return [];
  }
}
