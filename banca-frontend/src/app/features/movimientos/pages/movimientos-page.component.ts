import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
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
import { Movimiento } from '../../../shared/models/movimiento.model';
import { MovimientosService } from '../services/movimientos.service';
import { MovimientoFormDialogComponent } from '../components/movimiento-form-dialog/movimiento-form-dialog.component';
import { NotificationService } from '../../../core/services/notification.service';
import {
  ConfirmDialogComponent,
  ConfirmDialogData
} from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-movimientos-page',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    CurrencyPipe,
    DatePipe,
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
  templateUrl: './movimientos-page.component.html',
  styleUrl: './movimientos-page.component.scss'
})
export class MovimientosPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);

  readonly displayedColumns = ['fecha', 'numeroCuenta', 'cliente', 'tipo', 'valor', 'saldo', 'estado', 'actions'];
  readonly filtersForm = this.fb.nonNullable.group({
    numeroCuenta: [''],
    tipoMovimiento: ['' as '' | 'CREDITO' | 'DEBITO'],
    fechaDesde: [''],
    fechaHasta: ['']
  });

  dataSource: Movimiento[] = [];
  loading = false;
  pageSize = 10;
  pageIndex = 0;
  totalElements = 0;

  constructor(
    private readonly movimientosService: MovimientosService,
    private readonly dialog: MatDialog,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadMovimientos();
  }

  loadMovimientos(): void {
    const filters = this.filtersForm.getRawValue();
    this.loading = true;
    this.movimientosService
      .list({
        page: this.pageIndex,
        size: this.pageSize,
        sortBy: 'fecha',
        sortDirection: 'desc',
        numeroCuenta: filters.numeroCuenta || undefined,
        tipoMovimiento: filters.tipoMovimiento,
        fechaDesde: filters.fechaDesde || undefined,
        fechaHasta: filters.fechaHasta || undefined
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
    this.loadMovimientos();
  }

  onFilter(): void {
    this.pageIndex = 0;
    this.loadMovimientos();
  }

  clearFilters(): void {
    this.filtersForm.reset({ numeroCuenta: '', tipoMovimiento: '', fechaDesde: '', fechaHasta: '' });
    this.onFilter();
  }

  openCreateDialog(): void {
    const dialogRef = this.dialog.open(MovimientoFormDialogComponent, {
      width: '620px',
      data: { mode: 'create' }
    });
    dialogRef.afterClosed().subscribe((payload) => {
      if (!payload) {
        return;
      }
      this.movimientosService.create(payload).subscribe(() => {
        this.notificationService.success('Movimiento registrado correctamente');
        this.loadMovimientos();
      });
    });
  }

  openEditDialog(movimiento: Movimiento): void {
    const dialogRef = this.dialog.open(MovimientoFormDialogComponent, {
      width: '620px',
      data: { mode: 'edit', movimiento }
    });
    dialogRef.afterClosed().subscribe((payload) => {
      if (!payload) {
        return;
      }
      this.movimientosService.update(movimiento.id, payload).subscribe(() => {
        this.notificationService.success('Movimiento actualizado correctamente');
        this.loadMovimientos();
      });
    });
  }

  openDeleteDialog(movimiento: Movimiento): void {
    const data: ConfirmDialogData = {
      title: 'Eliminar movimiento',
      message: `Se eliminara logicamente el movimiento #${movimiento.id}.`,
      confirmText: 'Eliminar'
    };
    const dialogRef = this.dialog.open(ConfirmDialogComponent, { data });
    dialogRef.afterClosed().subscribe((confirmed: boolean) => {
      if (!confirmed) {
        return;
      }
      this.movimientosService.delete(movimiento.id).subscribe(() => {
        this.notificationService.success('Movimiento eliminado logicamente');
        this.loadMovimientos();
      });
    });
  }
}
