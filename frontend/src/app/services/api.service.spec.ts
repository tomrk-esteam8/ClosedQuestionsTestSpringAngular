import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ApiService } from './api.service';

describe('ApiService', () => {
  let service: ApiService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule]
    });
    service = TestBed.inject(ApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('logs in student', () => {
    service
      .loginStudent({
        testPassword: 'pass',
        firstName: 'Jan',
        lastName: 'Kowalski',
        className: '3L',
        email: 'mail@mail.pl'
      })
      .subscribe();

    const req = httpMock.expectOne('/api/public/login');
    expect(req.request.method).toBe('POST');
    req.flush({ token: 't', testName: 'Test', questions: [] });
  });

  it('submits test', () => {
    service.submitTest({ token: 't', answers: [] }).subscribe();
    const req = httpMock.expectOne('/api/public/submit');
    expect(req.request.method).toBe('POST');
    req.flush({ score: 0, maxScore: 0, percent: 0, perQuestion: [] });
  });

  it('logs in admin', () => {
    service.adminLogin({ username: 'admin', password: 'admin' }).subscribe();
    const req = httpMock.expectOne('/api/admin/login');
    expect(req.request.method).toBe('POST');
    req.flush({ token: 't' });
  });

  it('lists tests', () => {
    service.listTests('t').subscribe();
    const req = httpMock.expectOne('/api/admin/tests');
    expect(req.request.headers.get('X-Admin-Token')).toBe('t');
    req.flush([]);
  });

  it('creates test', () => {
    service.createTest('t', { name: 'A', passCode: 'p', email: 'e' }).subscribe();
    const req = httpMock.expectOne('/api/admin/tests');
    expect(req.request.method).toBe('POST');
    req.flush({});
  });

  it('updates test', () => {
    service.updateTest('t', 1, { name: 'A', passCode: 'p', email: 'e' }).subscribe();
    const req = httpMock.expectOne('/api/admin/tests/1');
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });

  it('deletes test', () => {
    service.deleteTest('t', 2).subscribe();
    const req = httpMock.expectOne('/api/admin/tests/2');
    expect(req.request.method).toBe('DELETE');
    req.flush({});
  });

  it('lists questions', () => {
    service.listQuestions('t', 3).subscribe();
    const req = httpMock.expectOne('/api/admin/tests/3/questions');
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('creates question', () => {
    service.createQuestion('t', 3, { text: 'Q', correctCount: 1, options: [] }).subscribe();
    const req = httpMock.expectOne('/api/admin/tests/3/questions');
    expect(req.request.method).toBe('POST');
    req.flush({});
  });

  it('updates question', () => {
    service.updateQuestion('t', 4, { text: 'Q', correctCount: 1, options: [] }).subscribe();
    const req = httpMock.expectOne('/api/admin/questions/4');
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });

  it('deletes question', () => {
    service.deleteQuestion('t', 5).subscribe();
    const req = httpMock.expectOne('/api/admin/questions/5');
    expect(req.request.method).toBe('DELETE');
    req.flush({});
  });

  it('lists results', () => {
    service.listResults('t').subscribe();
    const req = httpMock.expectOne('/api/admin/results');
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('gets result', () => {
    service.getResult('t', 6).subscribe();
    const req = httpMock.expectOne('/api/admin/results/6');
    expect(req.request.method).toBe('GET');
    req.flush({});
  });

  it('deletes result', () => {
    service.deleteResult('t', 7).subscribe();
    const req = httpMock.expectOne('/api/admin/results/7');
    expect(req.request.method).toBe('DELETE');
    req.flush({});
  });
});
