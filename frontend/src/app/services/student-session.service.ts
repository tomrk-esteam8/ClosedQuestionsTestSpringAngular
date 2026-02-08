import { Injectable } from '@angular/core';
import { QuestionSummary, SubmitTestResponse } from '../models';

@Injectable({ providedIn: 'root' })
export class StudentSessionService {
  private token = '';
  private testName = '';
  private questions: QuestionSummary[] = [];
  private result: SubmitTestResponse | null = null;

  setSession(token: string, testName: string, questions: QuestionSummary[]): void {
    this.token = token;
    this.testName = testName;
    this.questions = questions;
  }

  setResult(result: SubmitTestResponse): void {
    this.result = result;
  }

  getToken(): string {
    return this.token;
  }

  getTestName(): string {
    return this.testName;
  }

  getQuestions(): QuestionSummary[] {
    return this.questions;
  }

  getResult(): SubmitTestResponse | null {
    return this.result;
  }

  clear(): void {
    this.token = '';
    this.testName = '';
    this.questions = [];
    this.result = null;
  }
}
