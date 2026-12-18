import { Routes } from '@angular/router';
import { loadRemoteModule } from '@angular-architects/native-federation';

import { LoginComponent } from './pages/login/login.component';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    component: LoginComponent
  },
  {
    path: '',
    redirectTo: 'monitoring',
    pathMatch: 'full'
  },
  {
    path: 'monitoring',
    canActivate: [authGuard],
    loadChildren: () =>
      loadRemoteModule('monitoring', './Routes')
        .then(m => m.routes)
  },
  {
    path: 'investigations',
    canActivate: [authGuard],
    loadChildren: () =>
      loadRemoteModule('investigation', './Routes')
        .then(m => m.routes)
  },
  {
    path: '**',
    redirectTo: 'monitoring'
  }
];
