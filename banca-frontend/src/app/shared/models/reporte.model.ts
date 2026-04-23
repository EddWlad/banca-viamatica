import { TipoCuenta } from './cuenta.model';
import { TipoMovimiento } from './movimiento.model';

export interface ReporteMovimiento {
  fecha: string;
  tipoMovimiento: TipoMovimiento;
  movimiento: number;
  saldoDisponible: number;
}

export interface ReporteCuenta {
  numeroCuenta: string;
  tipoCuenta: TipoCuenta;
  saldoInicial: number;
  saldoActual: number;
  estado: boolean;
  movimientos: ReporteMovimiento[];
  totalCreditos: number;
  totalDebitos: number;
}

export interface ReporteEstadoCuenta {
  clienteId: string;
  clienteNombre: string;
  fechaInicio: string;
  fechaFin: string;
  cuentas: ReporteCuenta[];
  totalCreditos: number;
  totalDebitos: number;
}
