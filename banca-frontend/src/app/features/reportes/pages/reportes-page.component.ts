import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { Cliente } from '../../../shared/models/cliente.model';
import { ReporteEstadoCuenta } from '../../../shared/models/reporte.model';
import { ClientesService } from '../../clientes/services/clientes.service';
import { ReportesService } from '../services/reportes.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-reportes-page',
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
    MatProgressBarModule,
    MatSelectModule,
    MatTableModule
  ],
  templateUrl: './reportes-page.component.html',
  styleUrl: './reportes-page.component.scss'
})
export class ReportesPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly currentDate = this.toDateInput(new Date());

  readonly filterForm = this.fb.nonNullable.group({
    clienteId: ['', [Validators.required]],
    fechaInicio: [this.currentDate, [Validators.required]],
    fechaFin: [this.currentDate, [Validators.required]]
  });

  loading = false;
  reporte: ReporteEstadoCuenta | null = null;
  clientesCatalog: Cliente[] = [];

  constructor(
    private readonly clientesService: ClientesService,
    private readonly reportesService: ReportesService,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadClientesCatalog();
  }

  generateReport(): void {
    if (this.filterForm.invalid) {
      this.filterForm.markAllAsTouched();
      return;
    }
    const { clienteId, fechaInicio, fechaFin } = this.filterForm.getRawValue();
    this.loading = true;
    this.reportesService
      .getEstadoCuenta(clienteId, fechaInicio, fechaFin)
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: (response) => {
          this.reporte = response.data;
          this.notificationService.success('Reporte generado correctamente');
        },
        error: () => {
          this.reporte = null;
        }
      });
  }

  private loadClientesCatalog(): void {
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

  private toDateInput(date: Date): string {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(
      2,
      '0'
    )}`;
  }
}
