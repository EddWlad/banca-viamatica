import { Component, Inject, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { Movimiento, MovimientoPayload, MovimientoUpdatePayload } from '../../../../shared/models/movimiento.model';

interface MovimientoDialogData {
  mode: 'create' | 'edit';
  movimiento?: Movimiento;
}

@Component({
  selector: 'app-movimiento-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule,
    MatSlideToggleModule
  ],
  templateUrl: './movimiento-form-dialog.component.html'
})
export class MovimientoFormDialogComponent {
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.nonNullable.group({
    numeroCuenta: ['', [Validators.required, Validators.maxLength(40)]],
    tipoMovimiento: ['DEBITO' as 'CREDITO' | 'DEBITO', [Validators.required]],
    valor: [0, [Validators.required, Validators.min(0.01)]],
    fecha: [''],
    estado: [true, [Validators.required]]
  });

  constructor(
    private readonly dialogRef: MatDialogRef<MovimientoFormDialogComponent>,
    @Inject(MAT_DIALOG_DATA) readonly data: MovimientoDialogData
  ) {
    if (data.movimiento) {
      const date = new Date(data.movimiento.fecha);
      const dateIso = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(
        date.getDate()
      ).padStart(2, '0')}T${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;

      this.form.patchValue({
        numeroCuenta: data.movimiento.numeroCuenta,
        tipoMovimiento: data.movimiento.tipoMovimiento,
        valor: Math.abs(Number(data.movimiento.valor)),
        fecha: dateIso,
        estado: data.movimiento.estado
      });
      this.form.controls.numeroCuenta.disable();
      return;
    }

    this.form.patchValue({
      fecha: this.toDateTimeLocalInput(new Date())
    });
  }

  get title(): string {
    return this.data.mode === 'create' ? 'Nuevo movimiento' : 'Editar movimiento';
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    if (this.data.mode === 'create') {
      const payload: MovimientoPayload = {
        numeroCuenta: raw.numeroCuenta,
        tipoMovimiento: raw.tipoMovimiento,
        valor: Number(raw.valor),
        fecha: raw.fecha || undefined,
        estado: raw.estado
      };
      this.dialogRef.close(payload);
      return;
    }

    const payload: MovimientoUpdatePayload = {
      tipoMovimiento: raw.tipoMovimiento,
      valor: Number(raw.valor),
      fecha: raw.fecha || undefined,
      estado: raw.estado
    };
    this.dialogRef.close(payload);
  }

  private toDateTimeLocalInput(date: Date): string {
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(
      2,
      '0'
    )}T${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
  }
}
