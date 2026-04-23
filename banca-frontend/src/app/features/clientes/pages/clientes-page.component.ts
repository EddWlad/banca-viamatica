import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { finalize } from 'rxjs';
import { CommonModule } from '@angular/common';
import { Cliente } from '../../../shared/models/cliente.model';
import { ClientesService } from '../services/clientes.service';
import { ClienteFormDialogComponent } from '../components/cliente-form-dialog/cliente-form-dialog.component';
import { NotificationService } from '../../../core/services/notification.service';
import {
  ConfirmDialogComponent,
  ConfirmDialogData
} from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-clientes-page',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatTableModule
  ],
  templateUrl: './clientes-page.component.html',
  styleUrl: './clientes-page.component.scss'
})
export class ClientesPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);

  readonly displayedColumns = ['clienteId', 'nombre', 'identificacion', 'telefono', 'estado', 'actions'];
  readonly filtersForm = this.fb.nonNullable.group({
    nombre: [''],
    identificacion: ['']
  });

  dataSource: Cliente[] = [];
  loading = false;
  pageSize = 10;
  pageIndex = 0;
  totalElements = 0;

  constructor(
    private readonly clientesService: ClientesService,
    private readonly dialog: MatDialog,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadClientes();
  }

  loadClientes(): void {
    const filters = this.filtersForm.getRawValue();
    this.loading = true;

    this.clientesService
      .list({
        page: this.pageIndex,
        size: this.pageSize,
        sortBy: 'id',
        sortDirection: 'asc',
        nombre: filters.nombre || undefined,
        identificacion: filters.identificacion || undefined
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
    this.loadClientes();
  }

  onFilter(): void {
    this.pageIndex = 0;
    this.loadClientes();
  }

  clearFilters(): void {
    this.filtersForm.reset({ nombre: '', identificacion: '' });
    this.onFilter();
  }

  openCreateDialog(): void {
    const dialogRef = this.dialog.open(ClienteFormDialogComponent, {
      width: '760px',
      data: { mode: 'create' }
    });

    dialogRef.afterClosed().subscribe((payload) => {
      if (!payload) {
        return;
      }
      this.clientesService.create(payload).subscribe(() => {
        this.notificationService.success('Cliente creado correctamente');
        this.loadClientes();
      });
    });
  }

  openEditDialog(cliente: Cliente): void {
    const dialogRef = this.dialog.open(ClienteFormDialogComponent, {
      width: '760px',
      data: { mode: 'edit', cliente }
    });

    dialogRef.afterClosed().subscribe((payload) => {
      if (!payload) {
        return;
      }
      this.clientesService.update(cliente.id, payload).subscribe(() => {
        this.notificationService.success('Cliente actualizado correctamente');
        this.loadClientes();
      });
    });
  }

  openDeleteDialog(cliente: Cliente): void {
    const data: ConfirmDialogData = {
      title: 'Eliminar cliente',
      message: `Se eliminara logicamente el cliente ${cliente.nombre}.`,
      confirmText: 'Eliminar'
    };
    const dialogRef = this.dialog.open(ConfirmDialogComponent, { data });

    dialogRef.afterClosed().subscribe((confirmed: boolean) => {
      if (!confirmed) {
        return;
      }
      this.clientesService.delete(cliente.id).subscribe(() => {
        this.notificationService.success('Cliente eliminado logicamente');
        this.loadClientes();
      });
    });
  }
}
