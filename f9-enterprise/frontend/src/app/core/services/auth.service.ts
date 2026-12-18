import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap, catchError, throwError, switchMap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { User, AuthResponse, LoginRequest, RegisterRequest, ApiResponse } from '../models/auth.models';
import { TokenService } from './token.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private api = environment.apiUrl;
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  readonly currentUser$ = this.currentUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
    private router: Router
  ) {}

  loadCurrentUser(): Observable<ApiResponse<User>> {
    const token = this.tokenService.getAccessToken();
    if (!token || this.tokenService.isTokenExpired(token)) {
      return new Observable(obs => obs.complete());
    }
    return this.http.get<ApiResponse<User>>(`${this.api}/auth/me`).pipe(
      tap(res => { if (res.data) this.currentUserSubject.next(res.data); }),
      catchError(() => { this.tokenService.clearTokens(); return throwError(() => new Error('Session expired')); })
    );
  }

  login(req: LoginRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.api}/auth/login`, req).pipe(
      tap(res => { if (res.data) this.handleAuthSuccess(res.data); })
    );
  }

  register(req: RegisterRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.api}/auth/register`, req).pipe(
      tap(res => { if (res.data) this.handleAuthSuccess(res.data); })
    );
  }

  loginWithGoogle(): void {
    window.location.href = environment.googleAuthUrl;
  }

  loginWithGithub(): void {
    window.location.href = environment.githubAuthUrl;
  }

  handleOAuthCallback(token: string, refreshToken: string): Observable<ApiResponse<User>> {
    this.tokenService.setTokens(token, refreshToken);
    return this.http.get<ApiResponse<User>>(`${this.api}/auth/me`).pipe(
      tap(res => { if (res.data) this.currentUserSubject.next(res.data); })
    );
  }

  refreshToken(): Observable<ApiResponse<AuthResponse>> {
    const refreshToken = this.tokenService.getRefreshToken();
    return this.http.post<ApiResponse<AuthResponse>>(`${this.api}/auth/refresh`, { refreshToken }).pipe(
      tap(res => { if (res.data) this.tokenService.setTokens(res.data.accessToken, res.data.refreshToken); })
    );
  }

  logout(): void {
    const refreshToken = this.tokenService.getRefreshToken();
    this.http.post(`${this.api}/auth/logout`, { refreshToken }).subscribe({ error: () => {} });
    this.tokenService.clearTokens();
    this.currentUserSubject.next(null);
    this.router.navigate(['/auth/login']);
  }

  isAuthenticated(): boolean {
    return !!this.tokenService.getAccessToken() && !this.tokenService.isTokenExpired();
  }

  isAdmin(): boolean {
    return this.currentUserSubject.value?.role === 'ADMIN';
  }

  get currentUser(): User | null {
    return this.currentUserSubject.value;
  }

  private handleAuthSuccess(data: AuthResponse): void {
    this.tokenService.setTokens(data.accessToken, data.refreshToken);
    this.currentUserSubject.next(data.user);
  }
}
