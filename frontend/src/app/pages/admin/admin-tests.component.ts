import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AdminAuthService } from '../../services/admin-auth.service';
import { TestSummary } from '../../models';

type TestFormMode = 'create' | 'edit';

@Component({
  selector: 'app-admin-tests',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-tests.component.html',
  styleUrls: ['./admin-tests.component.css']
})
export class AdminTestsComponent implements OnInit {
  tests: TestSummary[] = [];
  error = '';

  isFormOpen = false;
  isDeleteOpen = false;
  formMode: TestFormMode = 'create';

  form = { name: '', passCode: '', email: '' };
  activeTest: TestSummary | null = null;
  deleteTarget: TestSummary | null = null;
  formErrors = { name: '', passCode: '', email: '' };
  formErrorSummary: string[] = [];

  constructor(
    private api: ApiService,
    private auth: AdminAuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadTests();
  }

  loadTests(): void {
    this.error = '';
    this.api.listTests(this.auth.getToken()).subscribe({
      next: (tests) => {
        this.tests = tests;
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to load tests.';
      }
    });
  }

  openCreate(): void {
    this.formMode = 'create';
    this.form = { name: '', passCode: '', email: '' };
    this.activeTest = null;
    this.clearFormErrors();
    this.isFormOpen = true;
  }

  openEdit(test: TestSummary, event: Event): void {
    event.stopPropagation();
    this.formMode = 'edit';
    this.activeTest = test;
    this.form = {
      name: test.name,
      passCode: test.passCode,
      email: test.email
    };
    this.clearFormErrors();
    this.isFormOpen = true;
  }

  closeForm(): void {
    this.isFormOpen = false;
  }

  submitForm(): void {
    if (!this.validateForm()) {
      return;
    }
    if (this.formMode === 'create') {
      this.createTest();
      return;
    }
    if (!this.activeTest) {
      this.error = 'Select a test to edit.';
      return;
    }
    this.updateTest(this.activeTest.id);
  }

  createTest(): void {
    this.api.createTest(this.auth.getToken(), this.form).subscribe({
      next: () => {
        this.isFormOpen = false;
        this.loadTests();
      },
      error: (err) => {
        this.formErrorSummary = [err?.error?.message ?? 'Failed to create test.'];
      }
    });
  }

  updateTest(testId: number): void {
    this.api.updateTest(this.auth.getToken(), testId, this.form).subscribe({
      next: () => {
        this.isFormOpen = false;
        this.loadTests();
      },
      error: (err) => {
        this.formErrorSummary = [err?.error?.message ?? 'Failed to update test.'];
      }
    });
  }

  openDelete(test: TestSummary, event: Event): void {
    event.stopPropagation();
    this.deleteTarget = test;
    this.isDeleteOpen = true;
  }

  closeDelete(): void {
    this.isDeleteOpen = false;
    this.deleteTarget = null;
  }

  confirmDelete(): void {
    if (!this.deleteTarget) {
      return;
    }
    const id = this.deleteTarget.id;
    this.api.deleteTest(this.auth.getToken(), id).subscribe({
      next: () => {
        this.closeDelete();
        this.loadTests();
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to delete test.';
      }
    });
  }

  goToDetails(testId: number): void {
    this.router.navigate(['/admin/tests', testId]);
  }

  openDetails(test: TestSummary, event: Event): void {
    event.stopPropagation();
    this.goToDetails(test.id);
  }

  validateForm(): boolean {
    const errors = { name: '', passCode: '', email: '' };
    const summary: string[] = [];
    if (!this.form.name.trim()) {
      errors.name = 'Name is required.';
      summary.push(errors.name);
    }
    if (!this.form.passCode.trim()) {
      errors.passCode = 'Pass code is required.';
      summary.push(errors.passCode);
    }
    if (!this.form.email.trim()) {
      errors.email = 'Email is required.';
      summary.push(errors.email);
    } else if (!this.isEmailValid(this.form.email)) {
      errors.email = 'Email is invalid.';
      summary.push(errors.email);
    }
    this.formErrors = errors;
    this.formErrorSummary = summary;
    return summary.length === 0;
  }

  clearFormErrors(): void {
    this.formErrors = { name: '', passCode: '', email: '' };
    this.formErrorSummary = [];
  }

  isEmailValid(email: string): boolean {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());
  }
}
