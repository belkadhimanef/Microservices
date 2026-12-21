import { RenderMode, ServerRoute } from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [
  // These pages use localStorage and live API calls — render them in the browser.
  { path: 'login',    renderMode: RenderMode.Client },
  { path: 'register', renderMode: RenderMode.Client },
  { path: 'profile',  renderMode: RenderMode.Client },
  { path: '**',       renderMode: RenderMode.Client },
];
