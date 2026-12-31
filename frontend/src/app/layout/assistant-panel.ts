import { Component, ElementRef, afterRenderEffect, inject, input, output, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AssistantChat } from '../core/assistant-chat';
import { AssistantReference } from '../core/models';
import { MarkdownView } from '../shared/markdown-view';

@Component({
  selector: 'app-assistant-panel',
  imports: [MarkdownView, RouterLink],
  template: `
    <section role="dialog" aria-label="Asistente de dudas" [class]="open() ? 'flex' : 'hidden'"
             class="card fixed inset-x-0 bottom-0 z-40 h-[85dvh] flex-col overflow-hidden rounded-b-none shadow-2xl sm:inset-x-auto sm:bottom-22 sm:right-4 sm:h-[min(38rem,calc(100dvh-11rem))] sm:w-[26rem] sm:rounded-2xl">
      <header class="flex items-center gap-2 border-b border-slate-200 px-4 py-3">
        <div class="min-w-0 flex-1">
          <h2 class="font-bold">Asistente de dudas</h2>
          @if (chat.lesson(); as l) {
            <p class="truncate text-xs text-slate-500">Lección: {{ l.title }}</p>
          }
        </div>
        @if (chat.messages().length) {
          <button type="button" class="rounded-lg px-2 py-1 text-xs font-medium text-slate-600 hover:bg-slate-100" (click)="chat.clear()">
            Nueva conversación
          </button>
        }
        <button type="button" class="grid h-9 w-9 place-items-center rounded-lg text-slate-600 hover:bg-slate-100 sm:hidden"
                aria-label="Cerrar" (click)="closed.emit()">✕</button>
      </header>

      <div #scroll class="flex-1 space-y-4 overflow-y-auto overscroll-contain px-4 py-4" aria-live="polite">
        @if (!chat.messages().length) {
          <p class="text-sm text-slate-600">
            Pregúntame lo que no te haya quedado claro de esta lección o de las anteriores. Si es algo que verás más
            adelante, te digo en qué parte de la ruta está.
          </p>
        }
        @for (m of chat.messages(); track $index) {
          @if (m.fromStudent) {
            <p class="ml-auto w-fit max-w-[85%] whitespace-pre-wrap rounded-2xl rounded-br-sm bg-slate-900 px-3 py-2 text-sm text-white [overflow-wrap:anywhere]">{{ m.text }}</p>
          } @else {
            <div>
              <app-markdown class="prose-sm" [content]="m.text" />
              @for (r of m.references; track $index) {
                @if (r.available) {
                  <a [routerLink]="r.lessonSlug ? ['/cursos', r.courseSlug, r.lessonSlug] : ['/cursos', r.courseSlug]" (click)="closeOnPhone()"
                     class="mt-2 block rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm hover:border-brand-400 hover:bg-brand-50">
                    <span class="block text-xs font-semibold text-brand-700">{{ relationLabel(r) }}</span>
                    <span class="block font-medium text-slate-900">
                      {{ r.lessonSlug ? 'Lección ' + r.lessonPosition + ': ' + r.lessonTitle : r.courseTitle }}
                    </span>
                    <span class="block text-xs text-slate-500">{{ r.phase }}{{ r.lessonSlug ? ' · ' + r.courseTitle : '' }}</span>
                  </a>
                } @else {
                  <div class="mt-2 rounded-xl border border-dashed border-slate-300 px-3 py-2 text-sm">
                    <span class="block text-xs font-semibold text-slate-600">{{ relationLabel(r) }}</span>
                    <span class="block font-medium text-slate-900">{{ r.courseTitle }}</span>
                    <span class="block text-xs text-slate-500">{{ r.phase }} · Próximamente</span>
                  </div>
                }
              }
            </div>
          }
        }
        @if (chat.sending()) {
          <p class="flex items-center gap-2 text-sm text-slate-500">
            <span class="h-4 w-4 animate-spin rounded-full border-2 border-slate-300 border-t-brand-600"></span>
            Pensando tu respuesta…
          </p>
        }
        @if (chat.error()) {
          <div class="rounded-lg bg-red-50 p-3 text-sm text-red-700" role="alert">
            {{ chat.error() }}
            <button type="button" class="ml-1 font-semibold underline" (click)="chat.retry()">Reintentar</button>
          </div>
        }
      </div>

      <form class="flex items-end gap-2 border-t border-slate-200 p-3" (submit)="$event.preventDefault(); send()">
        <!-- 16 px en el celular: con menos, iPhone hace zoom al escribir. -->
        <textarea #box rows="2" maxlength="4000" class="input max-h-40 resize-none text-base [field-sizing:content] sm:text-sm"
                  aria-label="Tu pregunta" placeholder="Escribe tu duda…" [value]="text()" (input)="text.set(box.value)"
                  (keydown.enter)="onEnter($event)"></textarea>
        <button type="submit" class="btn-primary" [disabled]="chat.sending() || !text().trim()">Enviar</button>
      </form>
    </section>
  `,
})
export class AssistantPanel {
  protected readonly chat = inject(AssistantChat);
  readonly open = input.required<boolean>();
  readonly closed = output<void>();
  protected readonly text = signal('');
  private readonly box = viewChild.required<ElementRef<HTMLTextAreaElement>>('box');
  private readonly scroll = viewChild.required<ElementRef<HTMLElement>>('scroll');

  constructor() {
    afterRenderEffect(() => {
      if (this.open()) this.box().nativeElement.focus();
    });
    // Muestra el principio de lo último: si la respuesta es larga, se lee desde arriba.
    afterRenderEffect(() => {
      this.chat.messages();
      this.chat.sending();
      this.chat.error();
      if (!this.open()) return;
      const list = this.scroll().nativeElement;
      const last = list.lastElementChild as HTMLElement | null;
      if (last) list.scrollTop = last.offsetTop - list.offsetTop - 16;
    });
  }

  protected send(): void {
    if (this.chat.sending() || !this.text().trim()) return;
    this.chat.ask(this.text());
    this.text.set('');
  }

  /** Enter envía; Shift+Enter baja de línea. Enter para confirmar una tilde o sugerencia del teclado no envía. */
  protected onEnter(event: Event): void {
    const e = event as KeyboardEvent;
    if (e.shiftKey || e.isComposing) return;
    e.preventDefault();
    this.send();
  }

  protected relationLabel(r: AssistantReference): string {
    return { SEEN: 'Repásalo en', AHEAD: 'Lo verás en', RELATED: 'Se relaciona con' }[r.relation];
  }

  /** En el celular el panel tapa la lección que se acaba de abrir. */
  protected closeOnPhone(): void {
    if (matchMedia('(max-width: 639px)').matches) this.closed.emit();
  }
}
