import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { AdminLoginComponent } from './admin-login.component';
import { ApiService } from '../../services/api.service';
import { AdminAuthService } from '../../services/admin-auth.service';

class ApiStub {
  adminLogin = jasmine.createSpy('adminLogin').and.returnValue(of({ token: 't' }));
}

class AuthStub {
  setToken = jasmine.createSpy('setToken');
}

class RouterStub {
  navigate = jasmine.createSpy('navigate');
}

describe('AdminLoginComponent', () => {
  let component: AdminLoginComponent;
  let fixture: ComponentFixture<AdminLoginComponent>;
  let api: ApiStub;
  let auth: AuthStub;
  let router: RouterStub;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminLoginComponent],
      providers: [
        { provide: ApiService, useClass: ApiStub },
        { provide: AdminAuthService, useClass: AuthStub },
        { provide: Router, useClass: RouterStub }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AdminLoginComponent);
    component = fixture.componentInstance;
    api = TestBed.inject(ApiService) as unknown as ApiStub;
    auth = TestBed.inject(AdminAuthService) as unknown as AuthStub;
    router = TestBed.inject(Router) as unknown as RouterStub;
  });

  it('submits admin login', () => {
    component.submit();
    expect(api.adminLogin).toHaveBeenCalled();
    expect(auth.setToken).toHaveBeenCalledWith('t');
    expect(router.navigate).toHaveBeenCalledWith(['/admin/dashboard']);
  });

  it('handles admin login error', () => {
    api.adminLogin.and.returnValue(throwError(() => ({ error: { message: 'bad' } })));
    component.submit();
    expect(component.error).toBe('bad');
  });
});
