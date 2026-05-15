import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/admin.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  {
    path: 'home',
    loadComponent: () =>
      import('./pages/home-redirect/home-redirect.component').then((m) => m.HomeRedirectComponent),
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./pages/register/register.component').then((m) => m.RegisterComponent),
  },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./pages/dashboard/dashboard.component').then((m) => m.DashboardComponent),
    canActivate: [adminGuard],
  },
  {
    path: 'employees',
    loadComponent: () =>
      import('./pages/employees/employees.component').then((m) => m.EmployeesComponent),
    canActivate: [adminGuard],
  },
  {
    path: 'departments',
    loadComponent: () =>
      import('./pages/departments/departments.component').then((m) => m.DepartmentsComponent),
    canActivate: [adminGuard],
  },
  {
    path: 'admin/leaves',
    loadComponent: () =>
      import('./pages/admin-leaves/admin-leaves.component').then((m) => m.AdminLeavesComponent),
    canActivate: [adminGuard],
  },
  {
    path: 'profile',
    loadComponent: () => import('./pages/profile/profile.component').then((m) => m.ProfileComponent),
    canActivate: [authGuard],
  },
  {
    path: 'my-leaves',
    loadComponent: () =>
      import('./pages/my-leaves/my-leaves.component').then((m) => m.MyLeavesComponent),
    canActivate: [authGuard],
  },
  { path: '**', redirectTo: 'home' },
];
