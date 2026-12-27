import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideHttpClient, withXhr } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  // Without provideRouter the <router-outlet /> in app.html renders nothing and
  // app.routes.ts is dead code — the tickets page is then reachable only from
  // tests, never from a browser.
  //
  // provideZoneChangeDetection is what redraws the page after an HTTP response.
  // Since Angular 21 it is no longer on by default, and TicketsComponent keeps its
  // state in plain fields rather than signals, so without it the tickets load but
  // never appear.
  providers: [
    provideZoneChangeDetection(),
    provideHttpClient(withXhr()),
    provideRouter(routes),
  ],
};
