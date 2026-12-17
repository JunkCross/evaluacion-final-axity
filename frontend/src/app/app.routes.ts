import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { Login } from './pages/login/login';
import { Layout } from './pages/layout/layout';
import { Customers } from './pages/customers/customers';
import { Vehicles } from './pages/vehicles/vehicles';
import { Rentals } from './pages/rentals/rentals';
import { Reports } from './pages/reports/reports';

export const routes: Routes = [
  { path: 'login', component: Login },
  {
    path: '',
    component: Layout,
    canActivate: [authGuard],
    children: [
      { path: 'clientes', component: Customers },
      { path: 'vehiculos', component: Vehicles },
      { path: 'rentas', component: Rentals },
      { path: 'reportes', component: Reports },
      { path: '', redirectTo: 'rentas', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: '' }
];
