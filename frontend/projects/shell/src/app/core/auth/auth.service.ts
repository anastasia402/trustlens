import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';

import { API_URL } from '../config/api.config';
import {
  LoginRequest,
  LoginResponse,
  User
} from './auth.models';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly tokenKey = 'trustlens_token';
  private readonly userKey = 'trustlens_user';
  private readonly expiryKey = 'trustlens_expiry';

  private readonly currentUser = signal<User | null>(
    this.restoreUser()
  );

  readonly user = this.currentUser.asReadonly();

  login(credentials: LoginRequest) {
    return this.http.post<LoginResponse>(
      `${API_URL}/auth/login`,
      credentials
    ).pipe(
      tap(response => this.saveSession(response))
    );
  }

  getToken(): string | null {
    const expiry = Number(
      sessionStorage.getItem(this.expiryKey)
    );

    if (Date.now() >= expiry) {
      return null;
    }

    return sessionStorage.getItem(this.tokenKey);
  }

  isAuthenticated(): boolean {
    return this.getToken() !== null;
  }

  logout(): void {
    sessionStorage.removeItem(this.tokenKey);
    sessionStorage.removeItem(this.userKey);
    sessionStorage.removeItem(this.expiryKey);

    this.currentUser.set(null);

    this.router.navigate(['/login']);
  }

  private saveSession(response: LoginResponse): void {
    const user: User = {
      id: response.userId,
      email: response.email,
      firstName: response.firstName,
      lastName: response.lastName,
      role: response.role
    };

    sessionStorage.setItem(
      this.tokenKey,
      response.accessToken
    );

    sessionStorage.setItem(
      this.userKey,
      JSON.stringify(user)
    );

    sessionStorage.setItem(
      this.expiryKey,
      String(Date.now() + response.expiresIn * 1000)
    );

    this.currentUser.set(user);
  }

  private restoreUser(): User | null {
    if (!this.isAuthenticated()) {
      return null;
    }

    const storedUser = sessionStorage.getItem(this.userKey);

    try {
      return storedUser ? JSON.parse(storedUser) : null;
    } catch {
      return null;
    }
  }
}
