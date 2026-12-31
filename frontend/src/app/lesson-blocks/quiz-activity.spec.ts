import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { QuizActivity } from './quiz-activity';

describe('QuizActivity', () => {
  it('mezcla las opciones, pero envía la posición original de la elegida', () => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])] });
    vi.spyOn(Math, 'random').mockReturnValue(0);
    const fixture = TestBed.createComponent(QuizActivity);
    fixture.componentRef.setInput('lessonId', 1);
    fixture.componentRef.setInput('blockId', 'q');
    fixture.componentRef.setInput('questions', [{ prompt: '¿?', options: ['A', 'B', 'C', 'D'] }]);
    fixture.detectChanges();

    const labels = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('label'));
    expect(labels.map((l) => l.textContent!.trim())).toEqual(['B', 'C', 'D', 'A']);
    labels[1].querySelector('input')!.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('button.btn-primary')!.click();

    const request = TestBed.inject(HttpTestingController).expectOne('/api/lessons/1/activities/q/quiz');
    expect(request.request.body).toEqual({ answers: [2] });
    vi.restoreAllMocks();
  });
});
