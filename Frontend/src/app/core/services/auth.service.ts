import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, LoginRequest, RegisterRequest } from '../models/auth.models';

const TOKEN_KEY = 'pc_token';
const USER_KEY  = 'pc_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = `${environment.apiBaseUrl}/api/auth`;

  // Reactive state — components read these signals instead of localStorage directly.
  private _token = signal<string | null>(this.loadToken());
  private _user   = signal<AuthResponse | null>(this.loadUser());

  /** True when a valid token is stored. */
  readonly isLoggedIn = computed(() => this._token() !== null);

  /** The full auth payload (token, userId, role, name…). */
  readonly currentUser = computed(() => this._user());

  constructor(private http: HttpClient, private router: Router) {}

  // ── API calls ────────────────────────────────────────────────────────────

  register(payload: RegisterRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.api}/register`, payload)
      .pipe(tap(res => this.persist(res)));
  }

  login(payload: LoginRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.api}/login`, payload)
      .pipe(tap(res => this.persist(res)));
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this._token.set(null);
    this._user.set(null);
    this.router.navigate(['/login']);
  }

  /** Called by the interceptor — returns the raw JWT string. */
  getToken(): string | null {
    return this._token();
  }

  /** Called by UserService after a profile update to keep the display name fresh. */
  patchUser(partial: Partial<AuthResponse>): void {
    const updated = { ...this._user()!, ...partial };
    localStorage.setItem(USER_KEY, JSON.stringify(updated));
    this._user.set(updated);
  }

  // ── Persistence helpers ──────────────────────────────────────────────────

  private persist(res: AuthResponse): void {
    localStorage.setItem(TOKEN_KEY, res.token);
    localStorage.setItem(USER_KEY,  JSON.stringify(res));
    this._token.set(res.token);
    this._user.set(res);
  }

  private loadToken(): string | null {
    if (typeof localStorage === 'undefined') return null; // SSR guard
    return localStorage.getItem(TOKEN_KEY);
  }

  private loadUser(): AuthResponse | null {
    if (typeof localStorage === 'undefined') return null; // SSR guard
    const raw = localStorage.getItem(USER_KEY);
    return raw ? (JSON.parse(raw) as AuthResponse) : null;
  }
}
