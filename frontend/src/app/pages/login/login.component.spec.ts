import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { LoginComponent } from './login.component';
import { ApiService } from '../../services/api.service';
import { StudentSessionService } from '../../services/student-session.service';

class ApiStub {
  loginStudent = jasmine
    .createSpy('loginStudent')
    .and.returnValue(of({ token: 't', testName: 'Test', questions: [] }));
}

class SessionStub {
  setSession = jasmine.createSpy('setSession');
}

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let api: ApiStub;
  let session: SessionStub;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginComponent, RouterTestingModule],
      providers: [
        { provide: ApiService, useClass: ApiStub },
        { provide: StudentSessionService, useClass: SessionStub }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    api = TestBed.inject(ApiService) as unknown as ApiStub;
    session = TestBed.inject(StudentSessionService) as unknown as SessionStub;
    router = TestBed.inject(Router);
    spyOn(router, 'navigate');
  });

  it('submits login', () => {
    component.submit();
    expect(api.loginStudent).toHaveBeenCalled();
    expect(session.setSession).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/test']);
  });

  it('handles login error', () => {
    api.loginStudent.and.returnValue(throwError(() => ({ error: { message: 'bad' } })));
    component.submit();
    expect(component.error).toBe('bad');
  });
});
