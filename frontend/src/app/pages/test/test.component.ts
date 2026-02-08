import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { StudentSessionService } from '../../services/student-session.service';
import { QuestionSummary } from '../../models';

@Component({
  selector: 'app-test',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './test.component.html',
  styleUrls: ['./test.component.css']
})
export class TestComponent {
  questions: QuestionSummary[] = [];
  selections = new Map<number, number[]>();
  error = '';

  constructor(
    public session: StudentSessionService,
    private api: ApiService,
    private router: Router
  ) {
    this.questions = session.getQuestions();
  }

  toggleOption(questionId: number, optionNumber: number): void {
    const current = new Set(this.selections.get(questionId) ?? []);
    if (current.has(optionNumber)) {
      current.delete(optionNumber);
    } else {
      current.add(optionNumber);
    }
    this.selections.set(questionId, Array.from(current.values()));
  }

  isSelected(questionId: number, optionNumber: number): boolean {
    return (this.selections.get(questionId) ?? []).includes(optionNumber);
  }

  submit(): void {
    this.error = '';
    const token = this.session.getToken();
    const answers = Array.from(this.selections.entries()).map(([questionId, selectedOptions]) => ({
      questionId,
      selectedOptions
    }));
    this.api.submitTest({ token, answers }).subscribe({
      next: (result) => {
        this.session.setResult(result);
        this.router.navigate(['/result']);
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Submission failed.';
      }
    });
  }
}
