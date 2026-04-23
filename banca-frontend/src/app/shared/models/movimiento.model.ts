export type TipoMovimiento = 'CREDITO' | 'DEBITO';

export interface Movimiento {
  id: number;
  fecha: string;
  tipoMovimiento: TipoMovimiento;
  valor: number;
  saldo: number;
  estado: boolean;
  numeroCuenta: string;
  clienteId: string;
  clienteNombre: string;
}

export interface MovimientoPayload {
  numeroCuenta: string;
  tipoMovimiento: TipoMovimiento;
  valor: number;
  fecha?: string;
  estado: boolean;
}

export interface MovimientoUpdatePayload {
  tipoMovimiento: TipoMovimiento;
  valor: number;
  fecha?: string;
  estado: boolean;
}
