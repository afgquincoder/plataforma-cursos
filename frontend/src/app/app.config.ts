import { provideHttpClient, withInterceptors, withXsrfConfiguration } from '@angular/common/http';
import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter, withComponentInputBinding, withInMemoryScrolling } from '@angular/router';

import { routes } from './app.routes';
import { Auth } from './core/auth';
import { sessionInterceptor, wakeUpRetryInterceptor } from './core/http-errors';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(
      routes,
      withComponentInputBinding(),
      withInMemoryScrolling({ scrollPositionRestoration: 'top', anchorScrolling: 'enabled' }),
    ),
    // Angular lee la cookie XSRF-TOKEN y envía el encabezado X-XSRF-TOKEN (protección CSRF de Spring Security).
    provideHttpClient(
      withXsrfConfiguration({ cookieName: 'XSRF-TOKEN', headerName: 'X-XSRF-TOKEN' }),
      withInterceptors([wakeUpRetryInterceptor, sessionInterceptor]),
    ),
    provideAppInitializer(() => inject(Auth).init()),
  ],
};
