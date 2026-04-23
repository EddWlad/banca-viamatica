import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageResponse } from '../../../shared/models/api.model';
import { Cuenta, CuentaPayload, TipoCuenta } from '../../../shared/models/cuenta.model';

@Injectable({
  providedIn: 'root'
})
export class CuentasService {
  private readonly apiUrl = `${environment.apiBaseUrl}/cuentas`;

  constructor(private readonly http: HttpClient) {}

  list(filters: {
    page: number;
    size: number;
    sortBy: string;
    sortDirection: string;
    numeroCuenta?: string;
    clienteId?: string;
    tipoCuenta?: TipoCuenta | '';
  }): Observable<ApiResponse<PageResponse<Cuenta>>> {
    let params = new HttpParams()
      .set('page', String(filters.page))
      .set('size', String(filters.size))
      .set('sortBy', filters.sortBy)
      .set('sortDirection', filters.sortDirection);

    if (filters.numeroCuenta) {
      params = params.set('numeroCuenta', filters.numeroCuenta);
    }
    if (filters.clienteId) {
      params = params.set('clienteId', filters.clienteId);
    }
    if (filters.tipoCuenta) {
      params = params.set('tipoCuenta', filters.tipoCuenta);
    }

    return this.http.get<ApiResponse<PageResponse<Cuenta>>>(this.apiUrl, { params });
  }

  create(payload: CuentaPayload): Observable<ApiResponse<Cuenta>> {
    return this.http.post<ApiResponse<Cuenta>>(this.apiUrl, payload);
  }

  update(id: number, payload: CuentaPayload): Observable<ApiResponse<Cuenta>> {
    return this.http.put<ApiResponse<Cuenta>>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<ApiResponse<null>> {
    return this.http.delete<ApiResponse<null>>(`${this.apiUrl}/${id}`);
  }
}
