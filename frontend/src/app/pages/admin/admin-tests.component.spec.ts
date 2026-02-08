import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { AdminTestsComponent } from './admin-tests.component';
import { ApiService } from '../../services/api.service';
import { AdminAuthService } from '../../services/admin-auth.service';

class ApiStub {
  listTests = jasmine.createSpy('listTests').and.returnValue(of([]));
  createTest = jasmine.createSpy('createTest').and.returnValue(of({}));
  updateTest = jasmine.createSpy('updateTest').and.returnValue(of({}));
  deleteTest = jasmine.createSpy('deleteTest').and.returnValue(of({}));
}

class AuthStub {
  getToken = jasmine.createSpy('getToken').and.returnValue('t');
}

class RouterStub {
  navigate = jasmine.createSpy('navigate');
}

describe('AdminTestsComponent', () => {
  let component: AdminTestsComponent;
  let fixture: ComponentFixture<AdminTestsComponent>;
  let api: ApiStub;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminTestsComponent],
      providers: [
        { provide: ApiService, useClass: ApiStub },
        { provide: AdminAuthService, useClass: AuthStub },
        { provide: Router, useClass: RouterStub }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AdminTestsComponent);
    component = fixture.componentInstance;
    api = TestBed.inject(ApiService) as unknown as ApiStub;
    fixture.detectChanges();
  });

  it('creates test when form is valid', () => {
    component.formMode = 'create';
    component.form = { name: 'Test', passCode: 'code', email: 'mail@example.com' };
    component.submitForm();
    expect(api.createTest).toHaveBeenCalled();
  });

  it('updates test when editing and form is valid', () => {
    component.formMode = 'edit';
    component.activeTest = { id: 1, name: 'A', passCode: 'p', email: 'e' };
    component.form = { name: 'B', passCode: 'p2', email: 'mail@example.com' };
    component.submitForm();
    expect(api.updateTest).toHaveBeenCalledWith('t', 1, component.form);
  });

  it('blocks submit when form is invalid', () => {
    component.formMode = 'create';
    component.form = { name: '', passCode: '', email: '' };
    component.submitForm();
    expect(api.createTest).not.toHaveBeenCalled();
    expect(component.formErrorSummary.length).toBeGreaterThan(0);
  });

  it('deletes test when confirmed', () => {
    component.deleteTarget = { id: 4, name: 'Del', passCode: 'p', email: 'e' };
    component.confirmDelete();
    expect(api.deleteTest).toHaveBeenCalledWith('t', 4);
  });
});
