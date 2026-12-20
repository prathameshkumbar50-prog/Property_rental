import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { LeaseResponse, TenantRequest, TenantResponse } from '../models/models';

@Injectable({ providedIn: 'root' })
export class TenantService {
  private readonly baseUrl = `${environment.apiBaseUrl}/tenants`;

  constructor(private readonly http: HttpClient) {}

  getAll(search?: string): Observable<TenantResponse[]> {
    let params = new HttpParams();
    if (search && search.trim().length > 0) {
      params = params.set('search', search.trim());
    }
    return this.http.get<TenantResponse[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<TenantResponse> {
    return this.http.get<TenantResponse>(`${this.baseUrl}/${id}`);
  }

  getLeases(id: number): Observable<LeaseResponse[]> {
    return this.http.get<LeaseResponse[]>(`${this.baseUrl}/${id}/leases`);
  }

  create(payload: TenantRequest): Observable<TenantResponse> {
    return this.http.post<TenantResponse>(this.baseUrl, payload);
  }

  update(id: number, payload: TenantRequest): Observable<TenantResponse> {
    return this.http.put<TenantResponse>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
