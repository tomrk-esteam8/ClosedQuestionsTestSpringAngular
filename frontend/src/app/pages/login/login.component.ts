import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { StudentSessionService } from '../../services/student-session.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  testPassword = '';
  firstName = '';
  lastName = '';
  className = '';
  email = '';
  error = '';

  constructor(
    private api: ApiService,
    private session: StudentSessionService,
    private router: Router
  ) {}

  submit(): void {
    this.error = '';
    this.api
      .loginStudent({
        testPassword: this.testPassword,
        firstName: this.firstName,
        lastName: this.lastName,
        className: this.className,
        email: this.email
      })
      .subscribe({
        next: (response) => {
          this.session.setSession(response.token, response.testName, response.questions);
          this.router.navigate(['/test']);
        },
        error: (err) => {
          this.error = err?.error?.message ?? 'Login failed.';
        }
      });
  }
}
