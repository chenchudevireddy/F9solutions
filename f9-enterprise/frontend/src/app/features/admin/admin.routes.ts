import { Routes } from '@angular/router';

export const ADMIN_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./admin-layout.component').then(m => m.AdminLayoutComponent),
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./components/dashboard/admin-dashboard.component').then(
            m => m.AdminDashboardComponent
          )
      },
      {
        path: 'inquiries',
        loadComponent: () =>
          import('./components/inquiries/inquiries.component').then(
            m => m.InquiriesComponent
          )
      },
      {
        path: 'projects',
        loadComponent: () =>
          import('./components/projects/admin-projects.component').then(
            m => m.AdminProjectsComponent
          )
      },
      {
        path: 'users',
        loadComponent: () =>
          import('./components/users/admin-users.component').then(
            m => m.AdminUsersComponent
          )
      }
    ]
  }
];
