import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-error-box',
  template: `
    <div class="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800" role="alert">
      <p>{{ message() }}</p>
      @if (retryable()) {
        <button type="button" class="mt-2 font-semibold underline" (click)="retry.emit()">Reintentar</button>
      }
    </div>
  `,
})
export class ErrorBox {
  readonly message = input.required<string>();
  readonly retryable = input(false);
  readonly retry = output<void>();
}
