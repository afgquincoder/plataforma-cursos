import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  ActivityResult,
  CourseDetail,
  CourseSummary,
  LeaderRow,
  LessonDetail,
  ProjectDetail,
  ProjectSummary,
  PublicCourse,
  Stats,
} from './models';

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

  evaluate(lessonId: number, blockId: string, answer: string): Observable<ActivityResult> {
    return this.http.post<ActivityResult>(`/api/lessons/${lessonId}/activities/${blockId}/evaluate`, { answer });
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
    return this.http.post<ActivityResult>(`/api/projects/${slug}/milestones/${milestoneId}/evaluate`, { answer });
  }
}
