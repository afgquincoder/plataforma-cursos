import { Component } from '@angular/core';

@Component({
  selector: 'app-logo',
  template: `
    <svg width="28" height="28" viewBox="0 0 32 32" aria-hidden="true">
      <rect width="32" height="32" rx="8" fill="#0f172a" />
      <path d="M9 23h14l-2-4H11z" fill="#f59e0b" />
      <path d="M12 18l4-9 4 9z" fill="#fb923c" />
    </svg>
    <span class="text-lg font-extrabold tracking-tight text-slate-900">Forja</span>
  `,
  host: { class: 'flex items-center gap-2' },
})
export class Logo {}
