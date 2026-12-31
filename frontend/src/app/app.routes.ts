import { Routes } from '@angular/router';

import { authGuard, guestGuard } from './core/guards';
import { Shell } from './layout/shell';

export const routes: Routes = [
  {
    path: '',
    component: Shell,
    children: [
      { path: '', pathMatch: 'full', canActivate: [guestGuard], loadComponent: () => import('./pages/landing/landing').then((m) => m.Landing) },
      { path: 'ingresar', canActivate: [guestGuard], loadComponent: () => import('./pages/auth/login').then((m) => m.Login), title: 'Ingresar · Forja' },
      { path: 'registro', canActivate: [guestGuard], loadComponent: () => import('./pages/auth/register').then((m) => m.Register), title: 'Crear cuenta · Forja' },
      { path: 'recuperar', loadComponent: () => import('./pages/auth/recover').then((m) => m.Recover), title: 'Recuperar contraseña · Forja' },
      { path: 'ruta', canActivate: [authGuard], loadComponent: () => import('./pages/dashboard/dashboard').then((m) => m.Dashboard), title: 'Mi ruta · Forja' },
      { path: 'cursos/:courseSlug', canActivate: [authGuard], loadComponent: () => import('./pages/course/course').then((m) => m.CoursePage) },
      { path: 'cursos/:courseSlug/:lessonSlug', canActivate: [authGuard], loadComponent: () => import('./pages/lesson/lesson').then((m) => m.LessonPage) },
      { path: 'proyectos', canActivate: [authGuard], loadComponent: () => import('./pages/projects/projects').then((m) => m.Projects), title: 'Proyectos · Forja' },
      { path: 'proyectos/:slug', canActivate: [authGuard], loadComponent: () => import('./pages/projects/project-detail').then((m) => m.ProjectDetailPage) },
      { path: 'ranking', canActivate: [authGuard], loadComponent: () => import('./pages/ranking/ranking').then((m) => m.Ranking), title: 'Ranking · Forja' },
      { path: '**', loadComponent: () => import('./pages/not-found').then((m) => m.NotFound), title: 'No encontrado · Forja' },
    ],
  },
];
