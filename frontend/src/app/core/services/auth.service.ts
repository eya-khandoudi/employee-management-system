import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface AuthResponse {
  token: string;
  email: string;
  role: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly tokenKey = 'ems_token';
  private readonly roleKey = 'ems_role';
  private readonly emailKey = 'ems_email';

  get token(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  get role(): string | null {
    return localStorage.getItem(this.roleKey);
  }

  get email(): string | null {
    return localStorage.getItem(this.emailKey);
  }

  get isLoggedIn(): boolean {
    return !!this.token;
  }

  get isAdmin(): boolean {
    return this.role === 'ADMIN';
  }

  login(body: { email: string; password: string }): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/api/auth/login`, body)
      .pipe(tap((r) => this.setSession(r)));
  }

  register(body: {
    email: string;
    password: string;
    firstName: string;
    lastName: string;
    phone?: string;
    jobTitle?: string;
  }): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/api/auth/register`, body)
      .pipe(tap((r) => this.setSession(r)));
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.roleKey);
    localStorage.removeItem(this.emailKey);
    void this.router.navigate(['/login']);
  }

  private setSession(r: AuthResponse): void {
    localStorage.setItem(this.tokenKey, r.token);
    localStorage.setItem(this.roleKey, r.role);
    localStorage.setItem(this.emailKey, r.email);
  }
}
