import { Routes } from '@angular/router';
import { authGuard } from '../core/guards/auth.guard';
import { shelterGuard } from './guards/shelter.guard';

export const adoptionRoutes: Routes = [
  {
    // Public pet browsing (requires login)
    path: '',
    loadComponent: () =>
      import('./pets/pet-list/pet-list.component').then(m => m.PetListComponent),
    canActivate: [authGuard],
  },
  {
    // Single pet detail + adoption request form
    path: ':id',
    loadComponent: () =>
      import('./pets/pet-detail/pet-detail.component').then(m => m.PetDetailComponent),
    canActivate: [authGuard],
  },
  {
    // User: view own adoption requests
    path: 'my/requests',
    loadComponent: () =>
      import('./requests/my-requests/my-requests.component').then(m => m.MyRequestsComponent),
    canActivate: [authGuard],
  },
  {
    // Shelter: view own pet listings
    path: 'shelter/my-pets',
    loadComponent: () =>
      import('./pets/my-pets/my-pets.component').then(m => m.MyPetsComponent),
    canActivate: [authGuard, shelterGuard],
  },
  {
    // Shelter: create new pet listing
    path: 'shelter/new',
    loadComponent: () =>
      import('./pets/pet-form/pet-form.component').then(m => m.PetFormComponent),
    canActivate: [authGuard, shelterGuard],
  },
  {
    // Shelter: edit existing pet
    path: 'shelter/edit/:id',
    loadComponent: () =>
      import('./pets/pet-form/pet-form.component').then(m => m.PetFormComponent),
    canActivate: [authGuard, shelterGuard],
  },
  {
    // Shelter: view all requests for one of their pets
    path: 'shelter/requests/:petId',
    loadComponent: () =>
      import('./requests/pet-requests/pet-requests.component').then(m => m.PetRequestsComponent),
    canActivate: [authGuard, shelterGuard],
  },
];
