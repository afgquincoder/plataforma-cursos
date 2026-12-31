// Contratos de la API (deben coincidir con los DTO del backend).

export interface SessionUser {
  id: number;
  name: string;
  email: string;
  role: string;
  /** Fecha ISO desde la que toca volver a escribir la contraseña (la sesión sigue abierta). */
  passwordDueAt: string;
}

export interface CourseSummary {
  id: number;
  slug: string;
  title: string;
  summary: string;
  phase: string;
  icon: string | null;
  available: boolean;
  totalLessons: number;
  completedLessons: number;
}

export interface LessonSummary {
  id: number;
  slug: string;
  title: string;
  summary: string;
  minutes: number;
  activities: number;
  completed: boolean;
}

export interface CourseDetail {
  course: CourseSummary;
  lessons: LessonSummary[];
}

export interface Question {
  prompt: string;
  options: string[];
}

export type Block =
  | { type: 'markdown'; id: string; content: string }
  | { type: 'quiz'; id: string; title?: string; points?: number; questions: Question[] }
  | {
      type: 'codigo';
      id: string;
      title?: string;
      points?: number;
      language: string;
      prompt: string;
      starter?: string;
      expectedOutput?: string;
      hints?: string[];
    }
  | { type: 'caso'; id: string; title?: string; points?: number; prompt: string; minWords?: number }
  | { type: 'diagrama'; id: string; title?: string; points?: number; prompt: string; starter?: string }
  | { type: 'salida'; id: string; title?: string; points?: number; prompt: string; steps?: string[] };

export type ActivityBlock = Exclude<Block, { type: 'markdown' }>;

export interface BlockProgress {
  passed: boolean;
  bestScore: number;
  attempts: number;
  lastAnswer: string | null;
  lastFeedback: string | null;
}

export interface LessonRef {
  courseSlug: string;
  lessonSlug: string;
  title: string;
}

export interface LessonDetail {
  id: number;
  slug: string;
  title: string;
  summary: string;
  minutes: number;
  courseSlug: string;
  courseTitle: string;
  position: number;
  totalInCourse: number;
  blocks: Block[];
  progress: Record<string, BlockProgress>;
  completed: boolean;
  previous: LessonRef | null;
  next: LessonRef | null;
}

export interface QuestionResult {
  index: number;
  correct: boolean;
  correctAnswer: number;
  explanation: string | null;
}

export interface ActivityResult {
  score: number;
  passed: boolean;
  pointsEarned: number;
  lessonCompleted: boolean;
  summary: string;
  strengths: string[];
  improvements: string[];
  nextStep: string | null;
  questions: QuestionResult[] | null;
}

export interface AiFeedback {
  score: number;
  summary: string;
  strengths: string[];
  improvements: string[];
  nextStep: string | null;
}

/** Lugar de la ruta que cita el asistente. Sin lección si el curso aún no está publicado. */
export interface AssistantReference {
  relation: 'SEEN' | 'AHEAD' | 'RELATED';
  phase: string;
  courseSlug: string;
  courseTitle: string;
  available: boolean;
  lessonSlug?: string;
  lessonTitle?: string;
  lessonPosition?: number;
}

export interface AssistantReply {
  answer: string;
  references: AssistantReference[];
}

export interface AssistantTurn {
  fromStudent: boolean;
  text: string;
}

export interface RecentActivity {
  activityRef: string;
  type: string;
  score: number;
  passed: boolean;
  at: string;
}

export interface Stats {
  points: number;
  currentStreak: number;
  longestStreak: number;
  activeToday: boolean;
  completedLessons: number;
  totalLessons: number;
  recent: RecentActivity[];
  continueWith: LessonRef | null;
}

export interface Milestone {
  id: string;
  title: string;
  description: string;
  deliverables: string[];
  points: number | null;
}

export interface Project {
  slug: string;
  title: string;
  tagline: string;
  description: string;
  domain: string;
  difficulty: string;
  weeks: number;
  stack: string[];
  skills: string[];
  milestones: Milestone[];
}

export interface ProjectSummary {
  project: Project;
  started: boolean;
  milestonesPassed: number;
}

export interface ProjectDetail {
  project: Project;
  started: boolean;
  repoUrl: string | null;
  progress: Record<string, BlockProgress>;
}

export interface PublicCourse {
  slug: string;
  title: string;
  summary: string;
  phase: string;
  icon: string | null;
  available: boolean;
  lessons: number;
}

export interface LeaderRow {
  name: string;
  points: number;
}

/** Error de la API en formato Problem Details (RFC 9457). */
export interface Problem {
  status: number;
  detail?: string;
  errors?: Record<string, string>;
}
