import { StudentSessionService } from './student-session.service';

describe('StudentSessionService', () => {
  let service: StudentSessionService;

  beforeEach(() => {
    service = new StudentSessionService();
  });

  it('stores session data', () => {
    service.setSession('t', 'Test', []);
    expect(service.getToken()).toBe('t');
    expect(service.getTestName()).toBe('Test');
    expect(service.getQuestions().length).toBe(0);
  });

  it('stores result data', () => {
    service.setResult({ score: 1, maxScore: 2, percent: 50, perQuestion: [] });
    expect(service.getResult()?.score).toBe(1);
  });

  it('clears session data', () => {
    service.setSession('t', 'Test', []);
    service.setResult({ score: 1, maxScore: 2, percent: 50, perQuestion: [] });
    service.clear();
    expect(service.getToken()).toBe('');
    expect(service.getQuestions().length).toBe(0);
    expect(service.getResult()).toBeNull();
  });
});
