import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageResponse } from '../../../shared/models/api.model';
import {
  Movimiento,
  MovimientoPayload,
  MovimientoUpdatePayload,
  TipoMovimiento
} from '../../../shared/models/movimiento.model';

@Injectable({
  providedIn: 'root'
})
export class MovimientosService {
  private readonly apiUrl = `${environment.apiBaseUrl}/movimientos`;

  constructor(private readonly http: HttpClient) {}

  list(filters: {
    page: number;
    size: number;
    sortBy: string;
    sortDirection: string;
    numeroCuenta?: string;
    tipoMovimiento?: TipoMovimiento | '';
    fechaDesde?: string;
    fechaHasta?: string;
  }): Observable<ApiResponse<PageResponse<Movimiento>>> {
    let params = new HttpParams()
      .set('page', String(filters.page))
      .set('size', String(filters.size))
      .set('sortBy', filters.sortBy)
      .set('sortDirection', filters.sortDirection);

    if (filters.numeroCuenta) {
      params = params.set('numeroCuenta', filters.numeroCuenta);
    }
    if (filters.tipoMovimiento) {
      params = params.set('tipoMovimiento', filters.tipoMovimiento);
    }
    if (filters.fechaDesde) {
      params = params.set('fechaDesde', filters.fechaDesde);
    }
    if (filters.fechaHasta) {
      params = params.set('fechaHasta', filters.fechaHasta);
    }

    return this.http.get<ApiResponse<PageResponse<Movimiento>>>(this.apiUrl, { params });
  }

  create(payload: MovimientoPayload): Observable<ApiResponse<Movimiento>> {
    return this.http.post<ApiResponse<Movimiento>>(this.apiUrl, payload);
  }

  update(id: number, payload: MovimientoUpdatePayload): Observable<ApiResponse<Movimiento>> {
    return this.http.put<ApiResponse<Movimiento>>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<ApiResponse<null>> {
    return this.http.delete<ApiResponse<null>>(`${this.apiUrl}/${id}`);
  }
}
