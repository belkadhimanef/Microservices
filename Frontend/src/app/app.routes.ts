import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { shelterGuard } from './features/adoption/guards/shelter.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'lost-found',
    pathMatch: 'full',
  },

  // ── Auth ──────────────────────────────────────────────────────────────
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login.component').then(m => m.LoginComponent),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/register/register.component').then(m => m.RegisterComponent),
  },

  // ── Profile ───────────────────────────────────────────────────────────
  {
    path: 'profile',
    loadComponent: () =>
      import('./features/profile/profile.component').then(m => m.ProfileComponent),
    canActivate: [authGuard],
  },

  // ── Lost & Found ──────────────────────────────────────────────────────
  {
    path: 'lost-found',
    loadComponent: () =>
      import('./features/lost-found/pages/lost-found-home/lost-found-home.component')
        .then(m => m.LostFoundHomeComponent),
  },
  {
    path: 'lost-found/create',
    loadComponent: () =>
      import('./features/lost-found/pages/create-report/create-report.component')
        .then(m => m.CreateReportComponent),
    canActivate: [authGuard],
  },
  {
    path: 'lost-found/my-reports',
    loadComponent: () =>
      import('./features/lost-found/pages/my-reports/my-reports.component')
        .then(m => m.MyReportsComponent),
    canActivate: [authGuard],
  },
  {
    path: 'lost-found/edit/:id',
    loadComponent: () =>
      import('./features/lost-found/pages/edit-report/edit-report.component')
        .then(m => m.EditReportComponent),
    canActivate: [authGuard],
  },
  {
    path: 'lost-found/:id',
    loadComponent: () =>
      import('./features/lost-found/pages/report-detail/report-detail.component')
        .then(m => m.ReportDetailComponent),
  },

  // ── Adoption ──────────────────────────────────────────────────────────
  {
    path: 'adoption',
    loadComponent: () =>
      import('./features/adoption/pages/pet-list/pet-list.component')
        .then(m => m.PetListComponent),
    canActivate: [authGuard],
  },
  {
    path: 'adoption/my-requests',
    loadComponent: () =>
      import('./features/adoption/pages/my-requests/my-requests.component')
        .then(m => m.MyRequestsComponent),
    canActivate: [authGuard],
  },
  {
    path: 'adoption/shelter/my-pets',
    loadComponent: () =>
      import('./features/adoption/pages/my-pets/my-pets.component')
        .then(m => m.MyPetsComponent),
    canActivate: [authGuard, shelterGuard],
  },
  {
    path: 'adoption/shelter/new',
    loadComponent: () =>
      import('./features/adoption/pages/pet-form/pet-form.component')
        .then(m => m.PetFormComponent),
    canActivate: [authGuard, shelterGuard],
  },
  {
    path: 'adoption/shelter/edit/:id',
    loadComponent: () =>
      import('./features/adoption/pages/pet-form/pet-form.component')
        .then(m => m.PetFormComponent),
    canActivate: [authGuard, shelterGuard],
  },
  {
    path: 'adoption/shelter/requests/:petId',
    loadComponent: () =>
      import('./features/adoption/pages/pet-requests/pet-requests.component')
        .then(m => m.PetRequestsComponent),
    canActivate: [authGuard, shelterGuard],
  },
  {
    // Must come last among adoption routes — matches /adoption/:id
    path: 'adoption/:id',
    loadComponent: () =>
      import('./features/adoption/pages/pet-detail/pet-detail.component')
        .then(m => m.PetDetailComponent),
    canActivate: [authGuard],
  },

  // ── Fallback ──────────────────────────────────────────────────────────
  {
    path: '**',
    redirectTo: 'lost-found',
  },
];
