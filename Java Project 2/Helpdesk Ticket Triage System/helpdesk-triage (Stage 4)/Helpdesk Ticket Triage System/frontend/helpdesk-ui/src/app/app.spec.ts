import { provideLocationMocks } from '@angular/common/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { NgZone } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';

import { App } from './app';
import { appConfig } from './app.config';
import { environment } from '../environments/environment';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      // App's template contains <router-outlet />, which needs router context
      // even in a shell test. Empty routes are enough here.
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render the app title in the header', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('helpdesk-ui');
  });

  it('should provide a router outlet for the routed pages', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('router-outlet')).not.toBeNull();
  });
});

// Starts the whole app the way main.ts does and checks what is on the page. TestBed is
// avoided on purpose: it redraws the page on its own, so it hides a missing
// provideZoneChangeDetection() or ChangeDetectionStrategy.Eager. Without either one the
// tickets arrive but the page stays on "Loading…".
describe('App started like main.ts', () => {
  it('shows the tickets on the page once they have loaded', async () => {
    const page = document.body.appendChild(document.createElement('app-root'));
    const app = await bootstrapApplication(App, {
      providers: [...appConfig.providers, provideLocationMocks(), provideHttpClientTesting()],
    });

    try {
      const http = app.injector.get(HttpTestingController);
      const url = `${environment.apiBaseUrl}/api/tickets`;

      // The router opens the first page just after startup. (whenStable() cannot be used
      // here: it would wait for the ticket request, which has not been answered yet.)
      await new Promise((resolve) => setTimeout(resolve));
      expect(page.textContent).toContain('Loading…');

      // A browser delivers the response inside Angular's zone; the test backend does not.
      app.injector.get(NgZone).run(() =>
        http.expectOne(url).flush([
          { id: 1, title: 'Printer offline', description: '', priority: 'HIGH', status: 'NEW' },
        ]),
      );
      await app.whenStable();

      expect(page.querySelector('li')?.textContent).toContain('Printer offline');
      expect(page.textContent).not.toContain('Loading…');
    } finally {
      app.destroy();
      page.remove();
    }
  });
});
