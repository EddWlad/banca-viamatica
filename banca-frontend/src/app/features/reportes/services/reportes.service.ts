import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../../shared/models/api.model';
import { ReporteEstadoCuenta } from '../../../shared/models/reporte.model';

@Injectable({
  providedIn: 'root'
})
export class ReportesService {
  private readonly apiUrl = `${environment.apiBaseUrl}/reportes`;

  constructor(private readonly http: HttpClient) {}

  getEstadoCuenta(clienteId: string, fechaInicio: string, fechaFin: string): Observable<ApiResponse<ReporteEstadoCuenta>> {
    const params = new HttpParams()
      .set('clienteId', clienteId)
      .set('fechaInicio', fechaInicio)
      .set('fechaFin', fechaFin);
    return this.http.get<ApiResponse<ReporteEstadoCuenta>>(this.apiUrl, { params });
  }
}
