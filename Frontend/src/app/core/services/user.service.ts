import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { UpdateProfileRequest, UserResponse } from '../models/user.models';
import { AuthService } from './auth.service';

const PHOTO_KEY = 'pc_photo';

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly api = `${environment.apiBaseUrl}/api/users`;

  constructor(private http: HttpClient, private authService: AuthService) {}

  // ── Profile ──────────────────────────────────────────────────────────────

  getMyProfile(): Observable<UserResponse> {
    return this.http.get<UserResponse>(`${this.api}/me`);
  }

  updateMyProfile(payload: UpdateProfileRequest): Observable<UserResponse> {
    return this.http.put<UserResponse>(`${this.api}/me`, payload).pipe(
      tap(res => {
        // Keep the navbar name in sync with the updated profile.
        this.authService.patchUser({
          firstName: res.firstName,
          lastName:  res.lastName,
        });
      }),
    );
  }

  // ── Profile photo (stored locally — backend has no file-upload endpoint) ─

  getPhoto(): string | null {
    if (typeof localStorage === 'undefined') return null;
    return localStorage.getItem(PHOTO_KEY);
  }

  savePhoto(dataUrl: string): void {
    localStorage.setItem(PHOTO_KEY, dataUrl);
  }

  removePhoto(): void {
    localStorage.removeItem(PHOTO_KEY);
  }
}
