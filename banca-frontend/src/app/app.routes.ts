import { Routes } from '@angular/router';
import { MainLayoutComponent } from './layouts/main-layout/main-layout.component';

export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'clientes' },
      {
        path: 'clientes',
        loadComponent: () =>
          import('./features/clientes/pages/clientes-page.component').then((m) => m.ClientesPageComponent)
      },
      {
        path: 'cuentas',
        loadComponent: () =>
          import('./features/cuentas/pages/cuentas-page.component').then((m) => m.CuentasPageComponent)
      },
      {
        path: 'movimientos',
        loadComponent: () =>
          import('./features/movimientos/pages/movimientos-page.component').then((m) => m.MovimientosPageComponent)
      },
      {
        path: 'reportes',
        loadComponent: () =>
          import('./features/reportes/pages/reportes-page.component').then((m) => m.ReportesPageComponent)
      }
    ]
  },
  { path: '**', redirectTo: '' }
];
