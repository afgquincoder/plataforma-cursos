import { Component, ElementRef, effect, inject, input } from '@angular/core';

import { MarkdownRenderer } from './markdown';

@Component({
  selector: 'app-markdown',
  template: '',
  host: { class: 'lesson-prose block' },
})
export class MarkdownView {
  readonly content = input.required<string>();
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly renderer = inject(MarkdownRenderer);

  constructor() {
    effect(() => {
      const el = this.host.nativeElement;
      // HTML ya sanitizado por Angular (DomSanitizer) antes de insertarlo.
      el.innerHTML = this.renderer.toSafeHtml(this.content());
      void this.renderer.enhance(el);
    });
  }
}
