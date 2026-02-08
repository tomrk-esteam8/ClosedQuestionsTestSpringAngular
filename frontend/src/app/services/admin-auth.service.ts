import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AdminAuthService {
  private readonly key = 'admin-token';

  setToken(token: string): void {
    localStorage.setItem(this.key, token);
  }

  getToken(): string {
    return localStorage.getItem(this.key) ?? '';
  }

  clearToken(): void {
    localStorage.removeItem(this.key);
  }
}
