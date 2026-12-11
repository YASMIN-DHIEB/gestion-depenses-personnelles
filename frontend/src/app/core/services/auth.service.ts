import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable, switchMap, tap } from 'rxjs';
import { Account, Credentials } from '../models/auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  readonly currentUser = signal<Account | null>(null);

  me(): Observable<Account> {
    return this.http
      .get<Account>('/api/auth/me')
      .pipe(tap((account) => this.currentUser.set(account)));
  }

  login(credentials: Credentials): Observable<Account> {
    return this.getCsrfToken().pipe(
      switchMap(() => this.http.post<Account>('/api/auth/login', credentials)),
      tap((account) => this.currentUser.set(account)),
    );
  }

  register(credentials: Credentials): Observable<Account> {
    return this.getCsrfToken().pipe(
      switchMap(() => this.http.post<Account>('/api/auth/register', credentials)),
      switchMap(() => this.http.post<Account>('/api/auth/login', credentials)),
      tap((account) => this.currentUser.set(account)),
    );
  }

  logout(): Observable<void> {
    return this.http.post<void>('/api/auth/logout', {}).pipe(tap(() => this.currentUser.set(null)));
  }

  private getCsrfToken(): Observable<{ token: string }> {
    return this.http.get<{ token: string }>('/api/auth/csrf');
  }
}

export function getAuthErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const message = error.error?.message;
    if (typeof message === 'string' && message.trim()) return message;
    if (error.status === 0) return 'Impossible de joindre le serveur.';
  }
  return 'La demande d’authentification a échoué.';
}
