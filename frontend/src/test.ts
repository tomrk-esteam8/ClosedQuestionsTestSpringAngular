import 'zone.js/testing';
import { getTestBed } from '@angular/core/testing';
import {
  BrowserDynamicTestingModule,
  platformBrowserDynamicTesting
} from '@angular/platform-browser-dynamic/testing';

import './app/services/admin-auth.service.spec';
import './app/services/api.service.spec';
import './app/services/student-session.service.spec';
import './app/pages/login/login.component.spec';
import './app/pages/admin/admin-login.component.spec';
import './app/pages/admin/admin-dashboard.component.spec';
import './app/pages/admin/admin-tests.component.spec';
import './app/pages/admin/admin-test-details.component.spec';
import './app/pages/test/test.component.spec';
import './app/pages/result/result.component.spec';

getTestBed().initTestEnvironment(BrowserDynamicTestingModule, platformBrowserDynamicTesting());
