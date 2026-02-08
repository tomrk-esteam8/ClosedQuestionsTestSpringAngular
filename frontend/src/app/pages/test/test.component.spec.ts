import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { TestComponent } from './test.component';
import { ApiService } from '../../services/api.service';
import { StudentSessionService } from '../../services/student-session.service';

class ApiStub {
  submitTest = jasmine
    .createSpy('submitTest')
    .and.returnValue(of({ score: 1, maxScore: 1, percent: 100, perQuestion: [] }));
}

class SessionStub {
  getQuestions = jasmine
    .createSpy('getQuestions')
    .and.returnValue([
      { id: 1, text: 'Q', correctCount: 1, options: [{ optionNumber: 1, text: 'A' }] }
    ]);
  getToken = jasmine.createSpy('getToken').and.returnValue('t');
  setResult = jasmine.createSpy('setResult');
  getTestName = jasmine.createSpy('getTestName').and.returnValue('Test');
}

class RouterStub {
  navigate = jasmine.createSpy('navigate');
}

describe('TestComponent', () => {
  let component: TestComponent;
  let fixture: ComponentFixture<TestComponent>;
  let api: ApiStub;
  let session: SessionStub;
  let router: RouterStub;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestComponent],
      providers: [
        { provide: ApiService, useClass: ApiStub },
        { provide: StudentSessionService, useClass: SessionStub },
        { provide: Router, useClass: RouterStub }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(TestComponent);
    component = fixture.componentInstance;
    api = TestBed.inject(ApiService) as unknown as ApiStub;
    session = TestBed.inject(StudentSessionService) as unknown as SessionStub;
    router = TestBed.inject(Router) as unknown as RouterStub;
  });

  it('toggles selections', () => {
    component.toggleOption(1, 1);
    expect(component.isSelected(1, 1)).toBeTrue();
    component.toggleOption(1, 1);
    expect(component.isSelected(1, 1)).toBeFalse();
  });

  it('submits answers', () => {
    component.toggleOption(1, 1);
    component.submit();
    expect(api.submitTest).toHaveBeenCalled();
    expect(session.setResult).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/result']);
  });

  it('handles submit error', () => {
    api.submitTest.and.returnValue(throwError(() => ({ error: { message: 'bad' } })));
    component.submit();
    expect(component.error).toBe('bad');
  });
});
