import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatCardModule } from '@angular/material/card';

@Component({
  selector: 'app-main-layout',
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
    MatCardModule
  ],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.scss'
})
export class MainLayoutComponent {
  readonly navItems = [
    { path: '/clientes', label: 'Clientes', icon: 'group' },
    { path: '/cuentas', label: 'Cuentas', icon: 'account_balance_wallet' },
    { path: '/movimientos', label: 'Movimientos', icon: 'compare_arrows' },
    { path: '/reportes', label: 'Reportes', icon: 'summarize' }
  ];
}
