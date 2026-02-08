import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login.component';
import { TestComponent } from './pages/test/test.component';
import { ResultComponent } from './pages/result/result.component';
import { AdminLoginComponent } from './pages/admin/admin-login.component';
import { AdminDashboardComponent } from './pages/admin/admin-dashboard.component';
import { AdminTestsComponent } from './pages/admin/admin-tests.component';
import { AdminTestDetailsComponent } from './pages/admin/admin-test-details.component';

export const appRoutes: Routes = [
  { path: '', component: LoginComponent },
  { path: 'test', component: TestComponent },
  { path: 'result', component: ResultComponent },
  { path: 'admin', component: AdminLoginComponent },
  { path: 'admin/dashboard', redirectTo: 'admin/tests', pathMatch: 'full' },
  { path: 'admin/tests', component: AdminTestsComponent },
  { path: 'admin/tests/:id', component: AdminTestDetailsComponent },
  { path: 'admin/legacy', component: AdminDashboardComponent }
];
