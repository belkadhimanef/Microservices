import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  SignalementResponse,
  CreateSignalementRequest,
  UpdateSignalementRequest,
  SignalementFilter,
  Page,
} from '../models/signalement.models';

/**
 * All HTTP communication with the Lost & Found backend (port 8082).
 * The JWT is attached automatically by the existing jwtInterceptor.
 * Components never call HttpClient directly — everything goes through here.
 */
@Injectable({ providedIn: 'root' })
export class SignalementService {
  private readonly http = inject(HttpClient);
  private readonly api  = `${environment.lostFoundApiUrl}/api/signalements`;

  // ── Reports ──────────────────────────────────────────────────────────

  getAll(filter: SignalementFilter = {}): Observable<Page<SignalementResponse>> {
    let params = new HttpParams();
    if (filter.type)    params = params.set('type',    filter.type);
    if (filter.espece)  params = params.set('espece',  filter.espece);
    if (filter.statut)  params = params.set('statut',  filter.statut);
    if (filter.keyword) params = params.set('keyword', filter.keyword);
    params = params.set('page', filter.page  ?? 0);
    params = params.set('size', filter.size  ?? 9);
    return this.http.get<Page<SignalementResponse>>(this.api, { params });
  }

  getById(id: number): Observable<SignalementResponse> {
    return this.http.get<SignalementResponse>(`${this.api}/${id}`);
  }

  getMyReports(page = 0, size = 9): Observable<Page<SignalementResponse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<SignalementResponse>>(`${this.api}/mes-signalements`, { params });
  }

  create(payload: CreateSignalementRequest): Observable<SignalementResponse> {
    return this.http.post<SignalementResponse>(this.api, payload);
  }

  update(id: number, payload: UpdateSignalementRequest): Observable<SignalementResponse> {
    return this.http.put<SignalementResponse>(`${this.api}/${id}`, payload);
  }

  close(id: number): Observable<SignalementResponse> {
    return this.http.patch<SignalementResponse>(`${this.api}/${id}/close`, {});
  }

  // ── Photos ────────────────────────────────────────────────────────────

  uploadPhoto(signalementId: number, file: File): Observable<unknown> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post(`${this.api}/${signalementId}/photos`, form);
  }

  deletePhoto(photoId: number): Observable<void> {
    return this.http.delete<void>(
      `${environment.lostFoundApiUrl}/api/photos/${photoId}`
    );
  }
}
