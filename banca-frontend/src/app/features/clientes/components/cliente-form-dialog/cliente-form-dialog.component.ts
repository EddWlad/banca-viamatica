import { Component, Inject, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatSelectModule } from '@angular/material/select';
import { Cliente, ClientePayload } from '../../../../shared/models/cliente.model';

interface ClienteFormDialogData {
  mode: 'create' | 'edit';
  cliente?: Cliente;
}

@Component({
  selector: 'app-cliente-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSlideToggleModule,
    MatSelectModule
  ],
  templateUrl: './cliente-form-dialog.component.html'
})
export class ClienteFormDialogComponent {
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(120)]],
    genero: ['', [Validators.required, Validators.maxLength(30)]],
    edad: [18, [Validators.required, Validators.min(1), Validators.max(120)]],
    identificacion: ['', [Validators.required, Validators.maxLength(30)]],
    direccion: ['', [Validators.required, Validators.maxLength(200)]],
    telefono: ['', [Validators.required, Validators.maxLength(25)]],
    contrasena: ['', [Validators.required, Validators.maxLength(120)]],
    estado: [true, [Validators.required]]
  });

  constructor(
    private readonly dialogRef: MatDialogRef<ClienteFormDialogComponent>,
    @Inject(MAT_DIALOG_DATA) readonly data: ClienteFormDialogData
  ) {
    if (data.cliente) {
      this.form.patchValue({
        nombre: data.cliente.nombre,
        genero: data.cliente.genero,
        edad: data.cliente.edad,
        identificacion: data.cliente.identificacion,
        direccion: data.cliente.direccion,
        telefono: data.cliente.telefono,
        contrasena: '',
        estado: data.cliente.estado
      });
    }
  }

  get title(): string {
    return this.data.mode === 'create' ? 'Nuevo cliente' : 'Editar cliente';
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue() as ClientePayload);
  }
}
