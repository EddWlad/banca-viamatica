export type TipoCuenta = 'AHORRO' | 'CORRIENTE';

export interface Cuenta {
  id: number;
  numeroCuenta: string;
  tipoCuenta: TipoCuenta;
  saldoInicial: number;
  saldoActual: number;
  estado: boolean;
  clienteId: string;
  clienteNombre: string;
}

export interface CuentaPayload {
  numeroCuenta: string;
  tipoCuenta: TipoCuenta;
  saldoInicial: number;
  estado: boolean;
  clienteId: string;
}
