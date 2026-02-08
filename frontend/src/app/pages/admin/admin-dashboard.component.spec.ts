import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { AdminDashboardComponent } from './admin-dashboard.component';
import { ApiService } from '../../services/api.service';
import { AdminAuthService } from '../../services/admin-auth.service';

class ApiStub {
  listTests = jasmine
    .createSpy('listTests')
    .and.returnValue(of([{ id: 1, name: 'Test', passCode: 'p', email: 'e' }]));
  listQuestions = jasmine.createSpy('listQuestions').and.returnValue(of([]));
  createTest = jasmine.createSpy('createTest').and.returnValue(of({}));
  updateTest = jasmine.createSpy('updateTest').and.returnValue(of({}));
  deleteTest = jasmine.createSpy('deleteTest').and.returnValue(of({}));
  createQuestion = jasmine.createSpy('createQuestion').and.returnValue(of({}));
  updateQuestion = jasmine.createSpy('updateQuestion').and.returnValue(of({}));
  deleteQuestion = jasmine.createSpy('deleteQuestion').and.returnValue(of({}));
  listResults = jasmine.createSpy('listResults').and.returnValue(of([]));
  getResult = jasmine.createSpy('getResult').and.returnValue(
    of({
      id: 1,
      testName: 'Test',
      studentName: 'Jan',
      className: '3L',
      email: 'mail@mail.pl',
      externalIp: '1.1.1.1',
      internalIp: '2.2.2.2',
      startedAt: 'now',
      finishedAt: 'now',
      score: 1,
      maxScore: 1,
      percent: 100,
      perQuestion: []
    })
  );
  deleteResult = jasmine.createSpy('deleteResult').and.returnValue(of({}));
}

class AuthStub {
  getToken = jasmine.createSpy('getToken').and.returnValue('t');
}

describe('AdminDashboardComponent', () => {
  let component: AdminDashboardComponent;
  let fixture: ComponentFixture<AdminDashboardComponent>;
  let api: ApiStub;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminDashboardComponent],
      providers: [
        { provide: ApiService, useClass: ApiStub },
        { provide: AdminAuthService, useClass: AuthStub }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AdminDashboardComponent);
    component = fixture.componentInstance;
    api = TestBed.inject(ApiService) as unknown as ApiStub;
  });

  it('loads tests on init', () => {
    component.ngOnInit();
    expect(api.listTests).toHaveBeenCalled();
    expect(component.tests.length).toBe(1);
  });

  it('selects test and loads questions', () => {
    component.selectTest(1);
    expect(api.listQuestions).toHaveBeenCalled();
  });

  it('creates test', () => {
    component.createTest();
    expect(api.createTest).toHaveBeenCalled();
  });

  it('deletes test', () => {
    component.deleteTest(1);
    expect(api.deleteTest).toHaveBeenCalled();
  });

  it('updates test', () => {
    component.editTest = { id: 1, name: 'A', passCode: 'p', email: 'e' };
    component.updateTest();
    expect(api.updateTest).toHaveBeenCalled();
  });

  it('handles missing test update', () => {
    component.editTest = { id: 0, name: '', passCode: '', email: '' };
    component.updateTest();
    expect(component.error).toBe('Select a test to update.');
  });

  it('creates question', () => {
    component.selectedTestId = 1;
    component.createQuestion();
    expect(api.createQuestion).toHaveBeenCalled();
  });

  it('starts edit question', () => {
    component.startEditQuestion({
      id: 9,
      text: 'Q',
      correctCount: 1,
      options: [{ optionNumber: 1, text: 'A', correct: true }]
    });
    expect(component.editQuestion.id).toBe(9);
  });

  it('updates question', () => {
    component.editQuestion = {
      id: 9,
      text: 'Q',
      correctCount: 1,
      options: [{ text: 'A', correct: true }]
    };
    component.updateQuestion();
    expect(api.updateQuestion).toHaveBeenCalled();
  });

  it('handles missing question update', () => {
    component.editQuestion = { id: 0, text: '', correctCount: 1, options: [] };
    component.updateQuestion();
    expect(component.error).toBe('Select a question to update.');
  });

  it('handles missing test for question', () => {
    component.selectedTestId = null;
    component.createQuestion();
    expect(component.error).toBe('Select a test first.');
  });

  it('deletes question', () => {
    component.deleteQuestion(2);
    expect(api.deleteQuestion).toHaveBeenCalled();
  });

  it('loads results', () => {
    component.loadResults();
    expect(api.listResults).toHaveBeenCalled();
  });

  it('views result', () => {
    component.viewResult(1);
    expect(api.getResult).toHaveBeenCalled();
  });

  it('deletes result', () => {
    component.deleteResult(1);
    expect(api.deleteResult).toHaveBeenCalled();
  });

  it('updates error on failure', () => {
    api.listTests.and.returnValue(throwError(() => ({ error: { message: 'bad' } })));
    component.loadTests();
    expect(component.error).toBe('bad');
  });

  it('stores selected image', () => {
    const event = {
      target: {
        files: [new File(['data'], 'photo.jpg', { type: 'image/jpeg' })]
      }
    } as unknown as Event;
    component.onImageChange(event);
    expect(component.newImage).toBeDefined();
  });

  it('stores edit image', () => {
    const event = {
      target: {
        files: [new File(['data'], 'photo.jpg', { type: 'image/jpeg' })]
      }
    } as unknown as Event;
    component.onEditImageChange(event);
    expect(component.editImage).toBeDefined();
  });
});
