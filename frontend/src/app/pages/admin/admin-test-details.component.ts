import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AdminAuthService } from '../../services/admin-auth.service';
import { AdminQuestionSummary, TestSummary } from '../../models';

type QuestionFormMode = 'create' | 'edit';

type QuestionOptionForm = { text: string; correct: boolean };

@Component({
  selector: 'app-admin-test-details',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-test-details.component.html',
  styleUrls: ['./admin-test-details.component.css']
})
export class AdminTestDetailsComponent implements OnInit {
  testId = 0;
  test: TestSummary | null = null;
  questions: AdminQuestionSummary[] = [];
  error = '';

  isFormOpen = false;
  isDeleteOpen = false;
  formMode: QuestionFormMode = 'create';

  form = {
    text: '',
    correctCount: 1,
    options: [
      { text: '', correct: false },
      { text: '', correct: false },
      { text: '', correct: false },
      { text: '', correct: false }
    ] as QuestionOptionForm[]
  };
  editQuestionId: number | null = null;
  imageFile?: File;
  deleteTarget: AdminQuestionSummary | null = null;
  formErrors = {
    text: '',
    correctCount: '',
    options: ['', '', '', ''],
    correctOptions: ''
  };
  formErrorSummary: string[] = [];

  constructor(
    private api: ApiService,
    private auth: AdminAuthService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const rawId = params.get('id');
      this.testId = rawId ? Number(rawId) : 0;
      if (!this.testId) {
        this.error = 'Invalid test id.';
        return;
      }
      this.loadTest();
      this.loadQuestions();
    });
  }

  loadTest(): void {
    this.api.listTests(this.auth.getToken()).subscribe({
      next: (tests) => {
        this.test = tests.find((entry) => entry.id === this.testId) ?? null;
        if (!this.test) {
          this.error = 'Test not found.';
        }
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to load test.';
      }
    });
  }

  loadQuestions(): void {
    this.error = '';
    this.api.listQuestions(this.auth.getToken(), this.testId).subscribe({
      next: (questions) => {
        this.questions = questions;
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to load questions.';
      }
    });
  }

  backToTests(): void {
    this.router.navigate(['/admin/tests']);
  }

  openCreate(): void {
    this.formMode = 'create';
    this.editQuestionId = null;
    this.form = {
      text: '',
      correctCount: 1,
      options: [
        { text: '', correct: false },
        { text: '', correct: false },
        { text: '', correct: false },
        { text: '', correct: false }
      ]
    };
    this.imageFile = undefined;
    this.clearFormErrors();
    this.isFormOpen = true;
  }

  openEdit(question: AdminQuestionSummary, event: Event): void {
    event.stopPropagation();
    this.formMode = 'edit';
    this.editQuestionId = question.id;
    this.form = {
      text: question.text,
      correctCount: question.correctCount,
      options: this.mapOptions(question)
    };
    this.imageFile = undefined;
    this.clearFormErrors();
    this.isFormOpen = true;
  }

  mapOptions(question: AdminQuestionSummary): QuestionOptionForm[] {
    const options: QuestionOptionForm[] = [
      { text: '', correct: false },
      { text: '', correct: false },
      { text: '', correct: false },
      { text: '', correct: false }
    ];
    question.options.forEach((option) => {
      const index = option.optionNumber - 1;
      if (index >= 0 && index < options.length) {
        options[index] = { text: option.text, correct: option.correct };
      }
    });
    return options;
  }

  closeForm(): void {
    this.isFormOpen = false;
  }

  submitForm(): void {
    if (!this.validateForm()) {
      return;
    }
    if (this.formMode === 'create') {
      this.createQuestion();
      return;
    }
    if (!this.editQuestionId) {
      this.error = 'Select a question to edit.';
      return;
    }
    this.updateQuestion(this.editQuestionId);
  }

  createQuestion(): void {
    this.api
      .createQuestion(this.auth.getToken(), this.testId, this.form, this.imageFile)
      .subscribe({
        next: () => {
          this.isFormOpen = false;
          this.loadQuestions();
        },
        error: (err) => {
          this.formErrorSummary = [err?.error?.message ?? 'Failed to create question.'];
        }
      });
  }

  updateQuestion(questionId: number): void {
    this.api
      .updateQuestion(this.auth.getToken(), questionId, this.form, this.imageFile)
      .subscribe({
        next: () => {
          this.isFormOpen = false;
          this.loadQuestions();
        },
        error: (err) => {
          this.formErrorSummary = [err?.error?.message ?? 'Failed to update question.'];
        }
      });
  }

  openDelete(question: AdminQuestionSummary, event: Event): void {
    event.stopPropagation();
    this.deleteTarget = question;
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
    this.api.deleteQuestion(this.auth.getToken(), this.deleteTarget.id).subscribe({
      next: () => {
        this.closeDelete();
        this.loadQuestions();
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Failed to delete question.';
      }
    });
  }

  onImageChange(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.imageFile = target.files?.[0];
  }

  validateForm(): boolean {
    const errors = {
      text: '',
      correctCount: '',
      options: ['', '', '', ''],
      correctOptions: ''
    };
    const summary: string[] = [];
    if (!this.form.text.trim()) {
      errors.text = 'Question text is required.';
      summary.push(errors.text);
    }

    const maxOptions = this.form.options.length;
    const correctCount = Number(this.form.correctCount);
    if (!Number.isInteger(correctCount) || correctCount < 1) {
      errors.correctCount = 'Correct count must be at least 1.';
      summary.push(errors.correctCount);
    } else if (correctCount > maxOptions) {
      errors.correctCount = 'Correct count cannot exceed number of options.';
      summary.push(errors.correctCount);
    }

    this.form.options.forEach((option, index) => {
      if (!option.text.trim()) {
        errors.options[index] = `Option ${index + 1} is required.`;
        summary.push(errors.options[index]);
      }
    });

    const correctSelected = this.form.options.filter((option) => option.correct).length;
    if (correctSelected < correctCount) {
      errors.correctOptions = 'Mark enough correct options to match the correct count.';
      summary.push(errors.correctOptions);
    }

    this.formErrors = errors;
    this.formErrorSummary = summary;
    return summary.length === 0;
  }

  clearFormErrors(): void {
    this.formErrors = {
      text: '',
      correctCount: '',
      options: ['', '', '', ''],
      correctOptions: ''
    };
    this.formErrorSummary = [];
  }
}
