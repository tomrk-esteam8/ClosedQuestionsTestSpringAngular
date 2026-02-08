import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, convertToParamMap } from '@angular/router';
import { of } from 'rxjs';
import { AdminTestDetailsComponent } from './admin-test-details.component';
import { ApiService } from '../../services/api.service';
import { AdminAuthService } from '../../services/admin-auth.service';

class ApiStub {
  listTests = jasmine.createSpy('listTests').and.returnValue(of([{ id: 1, name: 'T', passCode: 'p', email: 'e' }]));
  listQuestions = jasmine.createSpy('listQuestions').and.returnValue(of([]));
  createQuestion = jasmine.createSpy('createQuestion').and.returnValue(of({}));
  updateQuestion = jasmine.createSpy('updateQuestion').and.returnValue(of({}));
  deleteQuestion = jasmine.createSpy('deleteQuestion').and.returnValue(of({}));
}

class AuthStub {
  getToken = jasmine.createSpy('getToken').and.returnValue('t');
}

class RouterStub {
  navigate = jasmine.createSpy('navigate');
}

describe('AdminTestDetailsComponent', () => {
  let component: AdminTestDetailsComponent;
  let fixture: ComponentFixture<AdminTestDetailsComponent>;
  let api: ApiStub;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminTestDetailsComponent],
      providers: [
        { provide: ApiService, useClass: ApiStub },
        { provide: AdminAuthService, useClass: AuthStub },
        { provide: Router, useClass: RouterStub },
        {
          provide: ActivatedRoute,
          useValue: { paramMap: of(convertToParamMap({ id: '1' })) }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AdminTestDetailsComponent);
    component = fixture.componentInstance;
    api = TestBed.inject(ApiService) as unknown as ApiStub;
    fixture.detectChanges();
  });

  it('creates question when form is valid', () => {
    component.formMode = 'create';
    component.form = {
      text: 'Q',
      correctCount: 1,
      options: [
        { text: 'A', correct: true },
        { text: 'B', correct: false },
        { text: 'C', correct: false },
        { text: 'D', correct: false }
      ]
    };
    component.submitForm();
    expect(api.createQuestion).toHaveBeenCalled();
  });

  it('updates question when editing and form is valid', () => {
    component.formMode = 'edit';
    component.editQuestionId = 10;
    component.form = {
      text: 'Q',
      correctCount: 1,
      options: [
        { text: 'A', correct: true },
        { text: 'B', correct: false },
        { text: 'C', correct: false },
        { text: 'D', correct: false }
      ]
    };
    component.submitForm();
    expect(api.updateQuestion).toHaveBeenCalledWith('t', 10, component.form, undefined);
  });

  it('blocks submit when form is invalid', () => {
    component.formMode = 'create';
    component.form = {
      text: '',
      correctCount: 1,
      options: [
        { text: '', correct: false },
        { text: '', correct: false },
        { text: '', correct: false },
        { text: '', correct: false }
      ]
    };
    component.submitForm();
    expect(api.createQuestion).not.toHaveBeenCalled();
    expect(component.formErrorSummary.length).toBeGreaterThan(0);
  });

  it('deletes question when confirmed', () => {
    component.deleteTarget = {
      id: 3,
      text: 'Q',
      correctCount: 1,
      options: []
    };
    component.confirmDelete();
    expect(api.deleteQuestion).toHaveBeenCalledWith('t', 3);
  });
});
