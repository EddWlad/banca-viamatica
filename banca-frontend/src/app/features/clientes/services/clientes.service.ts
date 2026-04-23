import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageResponse } from '../../../shared/models/api.model';
import { Cliente, ClientePayload } from '../../../shared/models/cliente.model';

@Injectable({
  providedIn: 'root'
})
export class ClientesService {
  private readonly apiUrl = `${environment.apiBaseUrl}/clientes`;

  constructor(private readonly http: HttpClient) {}

  list(filters: {
    page: number;
    size: number;
    sortBy: string;
    sortDirection: string;
    nombre?: string;
    identificacion?: string;
  }): Observable<ApiResponse<PageResponse<Cliente>>> {
    let params = new HttpParams()
      .set('page', String(filters.page))
      .set('size', String(filters.size))
      .set('sortBy', filters.sortBy)
      .set('sortDirection', filters.sortDirection);

    if (filters.nombre) {
      params = params.set('nombre', filters.nombre);
    }
    if (filters.identificacion) {
      params = params.set('identificacion', filters.identificacion);
    }

    return this.http.get<ApiResponse<PageResponse<Cliente>>>(this.apiUrl, { params });
  }

  create(payload: ClientePayload): Observable<ApiResponse<Cliente>> {
    return this.http.post<ApiResponse<Cliente>>(this.apiUrl, payload);
  }

  update(id: number, payload: ClientePayload): Observable<ApiResponse<Cliente>> {
    return this.http.put<ApiResponse<Cliente>>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<ApiResponse<null>> {
    return this.http.delete<ApiResponse<null>>(`${this.apiUrl}/${id}`);
  }
}
