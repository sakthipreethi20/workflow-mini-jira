
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login')
        .then(m => m.Login)
  },
  {
  path: 'dashboard',
  canActivate: [authGuard],
  loadComponent: () =>
    import('./layout/main-layout/main-layout')
      .then(m => m.MainLayout)
},
  

{
  path: 'projects',
  canActivate: [authGuard],
  loadComponent: () =>
    import('./features/projects/projects').then(m => m.Projects)
},
{
    path: '**',
    redirectTo: 'login'
  }

];
