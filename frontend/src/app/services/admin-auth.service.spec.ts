import { AdminAuthService } from './admin-auth.service';

describe('AdminAuthService', () => {
  let service: AdminAuthService;

  beforeEach(() => {
    service = new AdminAuthService();
    localStorage.clear();
  });

  it('sets and gets token', () => {
    service.setToken('abc');
    expect(service.getToken()).toBe('abc');
  });

  it('clears token', () => {
    service.setToken('abc');
    service.clearToken();
    expect(service.getToken()).toBe('');
  });
});
