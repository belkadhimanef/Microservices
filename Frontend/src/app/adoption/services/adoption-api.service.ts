import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  Pet, Page, CreatePetRequest, UpdatePetRequest,
  AdoptionRequest, CreateAdoptionRequest,
  PetStatus, PetType,
} from '../models/adoption.models';

@Injectable({ providedIn: 'root' })
export class AdoptionApiService {

  private readonly http = inject(HttpClient);
  private readonly base = environment.adoptionApiUrl;

  // ── Pets ─────────────────────────────────────────────────────────────────

  /** Browse pets with optional status/type filter and pagination. */
  getPets(status?: PetStatus, type?: PetType, page = 0, size = 9): Observable<Page<Pet>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'createdAt,desc');

    if (status) params = params.set('status', status);
    if (type)   params = params.set('type', type);

    return this.http.get<Page<Pet>>(`${this.base}/api/pets`, { params });
  }

  getPetById(id: number): Observable<Pet> {
    return this.http.get<Pet>(`${this.base}/api/pets/${id}`);
  }

  /** Returns all pets listed by the authenticated shelter. */
  getMyPets(): Observable<Pet[]> {
    return this.http.get<Pet[]>(`${this.base}/api/pets/my`);
  }

  /** Creates a pet listing with an optional image. Uses multipart/form-data. */
  createPet(data: CreatePetRequest, image?: File): Observable<Pet> {
    const form = new FormData();
    form.append('pet', new Blob([JSON.stringify(data)], { type: 'application/json' }));
    if (image) form.append('image', image);
    return this.http.post<Pet>(`${this.base}/api/pets`, form);
  }

  /** Updates a pet listing with optional new image. */
  updatePet(id: number, data: UpdatePetRequest, image?: File): Observable<Pet> {
    const form = new FormData();
    form.append('pet', new Blob([JSON.stringify(data)], { type: 'application/json' }));
    if (image) form.append('image', image);
    return this.http.put<Pet>(`${this.base}/api/pets/${id}`, form);
  }

  deletePet(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/api/pets/${id}`);
  }

  // ── Adoption Requests ─────────────────────────────────────────────────────

  submitRequest(payload: CreateAdoptionRequest): Observable<AdoptionRequest> {
    return this.http.post<AdoptionRequest>(`${this.base}/api/adoption-requests`, payload);
  }

  getMyRequests(): Observable<AdoptionRequest[]> {
    return this.http.get<AdoptionRequest[]>(`${this.base}/api/adoption-requests/my`);
  }

  getRequestsForPet(petId: number): Observable<AdoptionRequest[]> {
    return this.http.get<AdoptionRequest[]>(`${this.base}/api/adoption-requests/pet/${petId}`);
  }

  approveRequest(id: number): Observable<AdoptionRequest> {
    return this.http.patch<AdoptionRequest>(`${this.base}/api/adoption-requests/${id}/approve`, {});
  }

  rejectRequest(id: number): Observable<AdoptionRequest> {
    return this.http.patch<AdoptionRequest>(`${this.base}/api/adoption-requests/${id}/reject`, {});
  }

  deleteRequest(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/api/adoption-requests/${id}`);
  }
}
