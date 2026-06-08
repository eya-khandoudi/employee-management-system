import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/admin.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },

  {
    path: 'login',
    loadComponent: () => import('./features/auth/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/register.component').then((m) => m.RegisterComponent),
  },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent),
    canActivate: [adminGuard],
  },
  {
    path: 'employees',
    loadComponent: () =>
      import('./features/employees/employees.component').then((m) => m.EmployeesComponent),
    canActivate: [adminGuard],
  },
  {
    path: 'departments',
    loadComponent: () =>
      import('./features/departments/departments.component').then((m) => m.DepartmentsComponent),
    canActivate: [adminGuard],
  },
  {
    path: 'admin/leaves',
    loadComponent: () =>
      import('./features/leaves/admin-leaves.component').then((m) => m.AdminLeavesComponent),
    canActivate: [adminGuard],
  },
  {
    path: 'profile',
    loadComponent: () =>
      import('./features/profile/profile.component').then((m) => m.ProfileComponent),
    canActivate: [authGuard],
  },
  {
    path: 'my-leaves',
    loadComponent: () =>
      import('./features/leaves/my-leaves.component').then((m) => m.MyLeavesComponent),
    canActivate: [authGuard],
  },
  { path: '**', redirectTo: 'login' },
];
