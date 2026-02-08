import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { AdminAuthService } from '../../services/admin-auth.service';
import { AdminQuestionSummary, ResultDetails, ResultSummary, TestSummary } from '../../models';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  tests: TestSummary[] = [];
  selectedTestId: number | null = null;
  selectedTest: TestSummary | null = null;
  questions: AdminQuestionSummary[] = [];
  results: ResultSummary[] = [];
  resultDetails: ResultDetails | null = null;
  error = '';

  newTest = { name: '', passCode: '', email: '' };
  editTest = { id: 0, name: '', passCode: '', email: '' };
  newQuestion = {
    text: '',
    correctCount: 1,
    options: [
      { text: '', correct: false },
      { text: '', correct: false },
      { text: '', correct: false },
      { text: '', correct: false }
    ]
  };
  newImage?: File;
  editQuestion = {
    id: 0,
    text: '',
    correctCount: 1,
    options: [] as { text: string; correct: boolean }[]
  };
  editImage?: File;

  constructor(
    private api: ApiService,
    private auth: AdminAuthService
  ) {}

  ngOnInit(): void {
    this.loadTests();
    this.loadResults();
  }

  loadTests(): void {
    this.api.listTests(this.auth.getToken()).subscribe({
      next: (tests) => {
        this.tests = tests;
        if (!this.selectedTestId && tests.length > 0) {
          this.selectTest(tests[0].id);
        }
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to load tests.';
      }
    });
  }

  selectTest(testId: number): void {
    this.selectedTestId = testId;
    this.selectedTest = this.tests.find((test) => test.id === testId) ?? null;
    if (this.selectedTest) {
      this.editTest = {
        id: this.selectedTest.id,
        name: this.selectedTest.name,
        passCode: this.selectedTest.passCode,
        email: this.selectedTest.email
      };
    }
    this.loadQuestions();
  }

  loadQuestions(): void {
    if (!this.selectedTestId) {
      this.questions = [];
      return;
    }
    this.api.listQuestions(this.auth.getToken(), this.selectedTestId).subscribe({
      next: (questions) => {
        this.questions = questions;
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to load questions.';
      }
    });
  }

  createTest(): void {
    this.api.createTest(this.auth.getToken(), this.newTest).subscribe({
      next: () => {
        this.newTest = { name: '', passCode: '', email: '' };
        this.loadTests();
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to create test.';
      }
    });
  }

  updateTest(): void {
    if (!this.editTest.id) {
      this.error = 'Select a test to update.';
      return;
    }
    this.api.updateTest(this.auth.getToken(), this.editTest.id, this.editTest).subscribe({
      next: () => this.loadTests(),
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to update test.';
      }
    });
  }

  deleteTest(testId: number): void {
    this.api.deleteTest(this.auth.getToken(), testId).subscribe({
      next: () => {
        if (this.selectedTestId === testId) {
          this.selectedTestId = null;
          this.questions = [];
        }
        this.loadTests();
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to delete test.';
      }
    });
  }

  createQuestion(): void {
    if (!this.selectedTestId) {
      this.error = 'Select a test first.';
      return;
    }
    this.api
      .createQuestion(this.auth.getToken(), this.selectedTestId, this.newQuestion, this.newImage)
      .subscribe({
        next: () => {
          this.newQuestion.text = '';
          this.newQuestion.correctCount = 1;
          this.newQuestion.options.forEach((option) => {
            option.text = '';
            option.correct = false;
          });
          this.newImage = undefined;
          this.loadQuestions();
        },
        error: (err) => {
          this.error = err?.error?.message ?? 'Failed to create question.';
        }
      });
  }

  startEditQuestion(question: AdminQuestionSummary): void {
    this.editQuestion = {
      id: question.id,
      text: question.text,
      correctCount: question.correctCount,
      options: question.options.map((option) => ({ text: option.text, correct: option.correct }))
    };
  }

  updateQuestion(): void {
    if (!this.editQuestion.id) {
      this.error = 'Select a question to update.';
      return;
    }
    this.api
      .updateQuestion(this.auth.getToken(), this.editQuestion.id, this.editQuestion, this.editImage)
      .subscribe({
        next: () => {
          this.editQuestion = { id: 0, text: '', correctCount: 1, options: [] };
          this.editImage = undefined;
          this.loadQuestions();
        },
        error: (err) => {
          this.error = err?.error?.message ?? 'Failed to update question.';
        }
      });
  }

  deleteQuestion(questionId: number): void {
    this.api.deleteQuestion(this.auth.getToken(), questionId).subscribe({
      next: () => this.loadQuestions(),
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to delete question.';
      }
    });
  }

  loadResults(): void {
    const testId = this.selectedTestId ?? undefined;
    this.api.listResults(this.auth.getToken(), testId).subscribe({
      next: (results) => {
        this.results = results;
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to load results.';
      }
    });
  }

  viewResult(resultId: number): void {
    this.api.getResult(this.auth.getToken(), resultId).subscribe({
      next: (details) => {
        this.resultDetails = details;
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to load result.';
      }
    });
  }

  deleteResult(resultId: number): void {
    this.api.deleteResult(this.auth.getToken(), resultId).subscribe({
      next: () => {
        this.resultDetails = null;
        this.loadResults();
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to delete result.';
      }
    });
  }

  onImageChange(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.newImage = target.files?.[0];
  }

  onEditImageChange(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.editImage = target.files?.[0];
  }
}
