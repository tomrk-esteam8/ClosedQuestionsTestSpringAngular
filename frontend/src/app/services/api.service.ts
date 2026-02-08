import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AdminQuestionSummary,
  ResultDetails,
  ResultSummary,
  StudentLoginResponse,
  SubmitTestResponse,
  TestSummary
} from '../models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly baseUrl = '/api';

  constructor(private http: HttpClient) {}

  loginStudent(payload: {
    testPassword: string;
    firstName: string;
    lastName: string;
    className: string;
    email: string;
  }): Observable<StudentLoginResponse> {
    return this.http.post<StudentLoginResponse>(`${this.baseUrl}/public/login`, payload);
  }

  submitTest(payload: {
    token: string;
    answers: { questionId: number; selectedOptions: number[] }[];
  }): Observable<SubmitTestResponse> {
    return this.http.post<SubmitTestResponse>(`${this.baseUrl}/public/submit`, payload);
  }

  adminLogin(payload: { username: string; password: string }): Observable<{ token: string }> {
    return this.http.post<{ token: string }>(`${this.baseUrl}/admin/login`, payload);
  }

  listTests(token: string): Observable<TestSummary[]> {
    return this.http.get<TestSummary[]>(`${this.baseUrl}/admin/tests`, {
      headers: { 'X-Admin-Token': token }
    });
  }

  createTest(
    token: string,
    payload: { name: string; passCode: string; email: string }
  ): Observable<TestSummary> {
    return this.http.post<TestSummary>(`${this.baseUrl}/admin/tests`, payload, {
      headers: { 'X-Admin-Token': token }
    });
  }

  updateTest(
    token: string,
    id: number,
    payload: { name: string; passCode: string; email: string }
  ): Observable<TestSummary> {
    return this.http.put<TestSummary>(`${this.baseUrl}/admin/tests/${id}`, payload, {
      headers: { 'X-Admin-Token': token }
    });
  }

  deleteTest(token: string, id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/admin/tests/${id}`, {
      headers: { 'X-Admin-Token': token }
    });
  }

  listQuestions(token: string, testId: number): Observable<AdminQuestionSummary[]> {
    return this.http.get<AdminQuestionSummary[]>(
      `${this.baseUrl}/admin/tests/${testId}/questions`,
      {
        headers: { 'X-Admin-Token': token }
      }
    );
  }

  createQuestion(
    token: string,
    testId: number,
    payload: { text: string; correctCount: number; options: { text: string; correct: boolean }[] },
    image?: File
  ): Observable<AdminQuestionSummary> {
    return this.http.post<AdminQuestionSummary>(
      `${this.baseUrl}/admin/tests/${testId}/questions`,
      this.buildQuestionFormData(payload, image),
      { headers: { 'X-Admin-Token': token } }
    );
  }

  updateQuestion(
    token: string,
    questionId: number,
    payload: { text: string; correctCount: number; options: { text: string; correct: boolean }[] },
    image?: File
  ): Observable<AdminQuestionSummary> {
    return this.http.put<AdminQuestionSummary>(
      `${this.baseUrl}/admin/questions/${questionId}`,
      this.buildQuestionFormData(payload, image),
      { headers: { 'X-Admin-Token': token } }
    );
  }

  deleteQuestion(token: string, questionId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/admin/questions/${questionId}`, {
      headers: { 'X-Admin-Token': token }
    });
  }

  listResults(token: string, testId?: number): Observable<ResultSummary[]> {
    let params = new HttpParams();
    if (testId) {
      params = params.set('testId', String(testId));
    }
    return this.http.get<ResultSummary[]>(`${this.baseUrl}/admin/results`, {
      headers: { 'X-Admin-Token': token },
      params
    });
  }

  getResult(token: string, id: number): Observable<ResultDetails> {
    return this.http.get<ResultDetails>(`${this.baseUrl}/admin/results/${id}`, {
      headers: { 'X-Admin-Token': token }
    });
  }

  deleteResult(token: string, id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/admin/results/${id}`, {
      headers: { 'X-Admin-Token': token }
    });
  }

  private buildQuestionFormData(
    payload: { text: string; correctCount: number; options: { text: string; correct: boolean }[] },
    image?: File
  ): FormData {
    const form = new FormData();
    form.append('payload', new Blob([JSON.stringify(payload)], { type: 'application/json' }));
    if (image) {
      form.append('image', image);
    }
    return form;
  }
}
