import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, filter, map, switchMap, take, timeout, timer } from 'rxjs';

import {
  ActivityResult,
  AssistantReply,
  AssistantTurn,
  CourseDetail,
  CourseSummary,
  LeaderRow,
  LessonDetail,
  ProjectDetail,
  ProjectSummary,
  PublicCourse,
  Stats,
} from './models';

interface AiJob<T> {
  id: string;
  status: 'PENDING' | 'DONE' | 'FAILED';
  result: T | null;
  error: string | null;
}

/** Error de negocio de una evaluación o respuesta de la IA (por ejemplo, la IA está saturada). Su mensaje ya está listo para mostrar. */
export class EvaluationError extends Error {}

/** Cliente de la API REST. Las rutas son relativas: en local las atiende el proxy y en producción Vercel. */
@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  publicRoute(): Observable<PublicCourse[]> {
    return this.http.get<PublicCourse[]>('/api/catalog/route');
  }

  courses(): Observable<CourseSummary[]> {
    return this.http.get<CourseSummary[]>('/api/courses');
  }

  course(slug: string): Observable<CourseDetail> {
    return this.http.get<CourseDetail>(`/api/courses/${slug}`);
  }

  lesson(courseSlug: string, lessonSlug: string): Observable<LessonDetail> {
    return this.http.get<LessonDetail>(`/api/courses/${courseSlug}/lessons/${lessonSlug}`);
  }

  submitQuiz(lessonId: number, blockId: string, answers: number[]): Observable<ActivityResult> {
    return this.http.post<ActivityResult>(`/api/lessons/${lessonId}/activities/${blockId}/quiz`, { answers });
  }

  /** La IA evalúa en segundo plano: se envía la respuesta y se consulta el resultado hasta que esté listo. */
  evaluate(lessonId: number, blockId: string, answer: string, execution?: string): Observable<ActivityResult> {
    return this.http
      .post<{ jobId: string }>(`/api/lessons/${lessonId}/activities/${blockId}/evaluate`, { answer, execution })
      .pipe(switchMap(({ jobId }) => this.waitForAi<ActivityResult>(jobId)));
  }

  completeLesson(lessonId: number): Observable<{ completed: boolean; pointsEarned: number }> {
    return this.http.post<{ completed: boolean; pointsEarned: number }>(`/api/lessons/${lessonId}/complete`, {});
  }

  stats(): Observable<Stats> {
    return this.http.get<Stats>('/api/me/stats');
  }

  leaderboard(): Observable<LeaderRow[]> {
    return this.http.get<LeaderRow[]>('/api/leaderboard');
  }

  projects(): Observable<ProjectSummary[]> {
    return this.http.get<ProjectSummary[]>('/api/projects');
  }

  project(slug: string): Observable<ProjectDetail> {
    return this.http.get<ProjectDetail>(`/api/projects/${slug}`);
  }

  startProject(slug: string, repoUrl: string): Observable<void> {
    return this.http.post<void>(`/api/projects/${slug}/start`, { repoUrl });
  }

  evaluateMilestone(slug: string, milestoneId: string, answer: string): Observable<ActivityResult> {
    return this.http
      .post<{ jobId: string }>(`/api/projects/${slug}/milestones/${milestoneId}/evaluate`, { answer })
      .pipe(switchMap(({ jobId }) => this.waitForAi<ActivityResult>(jobId)));
  }

  /** Pregunta al asistente de dudas. `lessonId` es la lección abierta, si hay una. */
  ask(question: string, lessonId: number | null, history: AssistantTurn[]): Observable<AssistantReply> {
    return this.http
      .post<{ jobId: string }>('/api/assistant/questions', { question, lessonId, history })
      .pipe(switchMap(({ jobId }) => this.waitForAi<AssistantReply>(jobId)));
  }

  /** Consulta cada 1,5 s; el servidor corta a la IA a los ~50 s, así que 3 minutos es un margen amplio. */
  private waitForAi<T>(jobId: string): Observable<T> {
    return timer(1000, 1500).pipe(
      switchMap(() => this.http.get<AiJob<T>>(`/api/evaluations/${jobId}`)),
      filter((job) => job.status !== 'PENDING'),
      take(1),
      timeout(180_000),
      map((job) => {
        if (job.status === 'DONE' && job.result) return job.result;
        throw new EvaluationError(job.error ?? 'La IA no pudo responder. Intenta de nuevo.');
      }),
    );
  }
}
