import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { Cliente } from '../../../shared/models/cliente.model';
import { Cuenta } from '../../../shared/models/cuenta.model';
import { ClientesService } from '../../clientes/services/clientes.service';
import { CuentasService } from '../services/cuentas.service';
import { CuentaFormDialogComponent } from '../components/cuenta-form-dialog/cuenta-form-dialog.component';
import { NotificationService } from '../../../core/services/notification.service';
import {
  ConfirmDialogComponent,
  ConfirmDialogData
} from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-cuentas-page',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    CurrencyPipe,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatSelectModule,
    MatTableModule
  ],
  templateUrl: './cuentas-page.component.html',
  styleUrl: './cuentas-page.component.scss'
})
export class CuentasPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);

  readonly displayedColumns = [
    'numeroCuenta',
    'tipoCuenta',
    'cliente',
    'saldoInicial',
    'saldoActual',
    'estado',
    'actions'
  ];

  readonly filtersForm = this.fb.nonNullable.group({
    numeroCuenta: [''],
    clienteId: [''],
    tipoCuenta: ['' as '' | 'AHORRO' | 'CORRIENTE']
  });

  dataSource: Cuenta[] = [];
  clientesCatalog: Cliente[] = [];
  loading = false;
  pageSize = 10;
  pageIndex = 0;
  totalElements = 0;

  constructor(
    private readonly clientesService: ClientesService,
    private readonly cuentasService: CuentasService,
    private readonly dialog: MatDialog,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadClientesCatalog();
    this.loadCuentas();
  }

  loadClientesCatalog(): void {
    this.clientesService
      .list({
        page: 0,
        size: 500,
        sortBy: 'nombre',
        sortDirection: 'asc'
      })
      .subscribe({
        next: (response) => {
          this.clientesCatalog = response.data.content;
        },
        error: () => {
          this.clientesCatalog = [];
        }
      });
  }

  loadCuentas(): void {
    const filters = this.filtersForm.getRawValue();
    this.loading = true;
    this.cuentasService
      .list({
        page: this.pageIndex,
        size: this.pageSize,
        sortBy: 'id',
        sortDirection: 'asc',
        numeroCuenta: filters.numeroCuenta || undefined,
        clienteId: filters.clienteId || undefined,
        tipoCuenta: filters.tipoCuenta
      })
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: (response) => {
          this.dataSource = response.data.content;
          this.totalElements = response.data.totalElements;
        },
        error: () => {
          this.dataSource = [];
          this.totalElements = 0;
        }
      });
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadCuentas();
  }

  onFilter(): void {
    this.pageIndex = 0;
    this.loadCuentas();
  }

  clearFilters(): void {
    this.filtersForm.reset({ numeroCuenta: '', clienteId: '', tipoCuenta: '' });
    this.onFilter();
  }

  openCreateDialog(): void {
    const dialogRef = this.dialog.open(CuentaFormDialogComponent, {
      width: '640px',
      data: { mode: 'create', clientes: this.clientesCatalog }
    });

    dialogRef.afterClosed().subscribe((payload) => {
      if (!payload) {
        return;
      }
      this.cuentasService.create(payload).subscribe(() => {
        this.notificationService.success('Cuenta creada correctamente');
        this.loadCuentas();
      });
    });
  }

  openEditDialog(cuenta: Cuenta): void {
    const dialogRef = this.dialog.open(CuentaFormDialogComponent, {
      width: '640px',
      data: { mode: 'edit', cuenta, clientes: this.clientesCatalog }
    });

    dialogRef.afterClosed().subscribe((payload) => {
      if (!payload) {
        return;
      }
      this.cuentasService.update(cuenta.id, payload).subscribe(() => {
        this.notificationService.success('Cuenta actualizada correctamente');
        this.loadCuentas();
      });
    });
  }

  openDeleteDialog(cuenta: Cuenta): void {
    const data: ConfirmDialogData = {
      title: 'Eliminar cuenta',
      message: `Se eliminara logicamente la cuenta ${cuenta.numeroCuenta}.`,
      confirmText: 'Eliminar'
    };
    const dialogRef = this.dialog.open(ConfirmDialogComponent, { data });
    dialogRef.afterClosed().subscribe((confirmed: boolean) => {
      if (!confirmed) {
        return;
      }
      this.cuentasService.delete(cuenta.id).subscribe(() => {
        this.notificationService.success('Cuenta eliminada logicamente');
        this.loadCuentas();
      });
    });
  }
}
