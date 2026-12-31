import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Subject, throwError } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { Api, EvaluationError } from './api';
import { AssistantChat } from './assistant-chat';
import { Auth } from './auth';
import { AssistantReply } from './models';

describe('AssistantChat', () => {
  const user = signal<{ id: number } | null>({ id: 1 });
  const ask = vi.fn();
  let reply: Subject<AssistantReply>;

  function create(): AssistantChat {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        { provide: Api, useValue: { ask } },
        { provide: Auth, useValue: { user } },
      ],
    });
    const chat = TestBed.inject(AssistantChat);
    TestBed.tick();
    return chat;
  }

  beforeEach(() => {
    localStorage.clear();
    user.set({ id: 1 });
    ask.mockReset().mockImplementation(() => (reply = new Subject()));
  });

  it('envía la lección abierta y el historial, y conserva la conversación al recargar', () => {
    const chat = create();
    chat.lesson.set({ id: 7, title: 'Ciclos' });
    chat.ask(' ¿Qué es un for? ');
    expect(ask).toHaveBeenLastCalledWith('¿Qué es un for?', 7, []);
    chat.ask('doble envío');
    expect(ask).toHaveBeenCalledTimes(1);
    reply.next({ answer: 'Un ciclo', references: [] });

    chat.ask('¿Y while?');
    expect(ask).toHaveBeenLastCalledWith('¿Y while?', 7, [
      { fromStudent: true, text: '¿Qué es un for?' },
      { fromStudent: false, text: 'Un ciclo' },
    ]);
    reply.next({ answer: 'Otro ciclo', references: [] });
    expect(create().messages().map((m) => m.text)).toEqual(['¿Qué es un for?', 'Un ciclo', '¿Y while?', 'Otro ciclo']);
  });

  it('si falla conserva la pregunta y permite reintentar', () => {
    const chat = create();
    ask.mockReturnValueOnce(throwError(() => new EvaluationError('IA ocupada')));
    chat.ask('hola');
    expect(chat.error()).toBe('IA ocupada');
    chat.retry();
    expect(chat.error()).toBe('');
    reply.next({ answer: 'ok', references: [] });
    expect(chat.messages().map((m) => m.text)).toEqual(['hola', 'ok']);
  });

  it('no mezcla conversaciones de usuarios distintos ni recibe respuestas tardías', () => {
    const chat = create();
    chat.ask('secreto');
    const late = reply;
    user.set({ id: 2 });
    TestBed.tick();
    late.next({ answer: 'tarde', references: [] });
    expect(chat.messages()).toEqual([]);
    expect(chat.sending()).toBe(false);
  });
});
