import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AdminAuthService } from '../../services/admin-auth.service';

@Component({
  selector: 'app-admin-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-login.component.html',
  styleUrls: ['./admin-login.component.css']
})
export class AdminLoginComponent {
  username = '';
  password = '';
  error = '';

  constructor(
    private api: ApiService,
    private auth: AdminAuthService,
    private router: Router
  ) {}

  submit(): void {
    this.error = '';
    this.api.adminLogin({ username: this.username, password: this.password }).subscribe({
      next: (response) => {
        this.auth.setToken(response.token);
        this.router.navigate(['/admin/tests']);
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Login failed.';
      }
    });
  }
}
