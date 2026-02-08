import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { ResultComponent } from './result.component';
import { StudentSessionService } from '../../services/student-session.service';

class SessionStub {
  clear = jasmine.createSpy('clear');
  getResult = jasmine
    .createSpy('getResult')
    .and.returnValue({ score: 1, maxScore: 2, percent: 50, perQuestion: [] });
}

class RouterStub {
  navigate = jasmine.createSpy('navigate');
}

describe('ResultComponent', () => {
  let component: ResultComponent;
  let fixture: ComponentFixture<ResultComponent>;
  let session: SessionStub;
  let router: RouterStub;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ResultComponent],
      providers: [
        { provide: StudentSessionService, useClass: SessionStub },
        { provide: Router, useClass: RouterStub }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ResultComponent);
    component = fixture.componentInstance;
    session = TestBed.inject(StudentSessionService) as unknown as SessionStub;
    router = TestBed.inject(Router) as unknown as RouterStub;
  });

  it('restarts session', () => {
    component.restart();
    expect(session.clear).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/']);
  });
});
