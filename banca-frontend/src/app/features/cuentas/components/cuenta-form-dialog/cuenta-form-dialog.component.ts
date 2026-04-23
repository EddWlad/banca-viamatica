import { Component, Inject, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatSelectModule } from '@angular/material/select';
import { Cliente } from '../../../../shared/models/cliente.model';
import { Cuenta, CuentaPayload } from '../../../../shared/models/cuenta.model';

interface CuentaDialogData {
  mode: 'create' | 'edit';
  cuenta?: Cuenta;
  clientes: Cliente[];
}

@Component({
  selector: 'app-cuenta-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSlideToggleModule,
    MatSelectModule
  ],
  templateUrl: './cuenta-form-dialog.component.html'
})
export class CuentaFormDialogComponent {
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.nonNullable.group({
    numeroCuenta: ['', [Validators.required, Validators.maxLength(40)]],
    tipoCuenta: ['AHORRO' as 'AHORRO' | 'CORRIENTE', [Validators.required]],
    saldoInicial: [0, [Validators.required, Validators.min(0)]],
    estado: [true, [Validators.required]],
    clienteId: ['', [Validators.required, Validators.maxLength(50)]]
  });

  constructor(
    private readonly dialogRef: MatDialogRef<CuentaFormDialogComponent>,
    @Inject(MAT_DIALOG_DATA) readonly data: CuentaDialogData
  ) {
    if (data.cuenta) {
      this.form.patchValue({
        numeroCuenta: data.cuenta.numeroCuenta,
        tipoCuenta: data.cuenta.tipoCuenta,
        saldoInicial: Number(data.cuenta.saldoInicial),
        estado: data.cuenta.estado,
        clienteId: data.cuenta.clienteId
      });
    }
  }

  get title(): string {
    return this.data.mode === 'create' ? 'Nueva cuenta' : 'Editar cuenta';
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const payload = this.form.getRawValue() as CuentaPayload;
    this.dialogRef.close(payload);
  }
}
