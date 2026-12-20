import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { LeaseRequest, LeaseResponse, LeaseStatus } from '../models/models';

@Injectable({ providedIn: 'root' })
export class LeaseService {
  private readonly baseUrl = `${environment.apiBaseUrl}/leases`;

  constructor(private readonly http: HttpClient) {}

  getAll(filters?: { status?: LeaseStatus | ''; unitId?: number | null; tenantId?: number | null; expiringDays?: number | null }): Observable<LeaseResponse[]> {
    let params = new HttpParams();
    if (filters?.status) {
      params = params.set('status', filters.status);
    }
    if (filters?.unitId) {
      params = params.set('unitId', String(filters.unitId));
    }
    if (filters?.tenantId) {
      params = params.set('tenantId', String(filters.tenantId));
    }
    if (filters?.expiringDays) {
      params = params.set('expiringDays', String(filters.expiringDays));
    }
    return this.http.get<LeaseResponse[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<LeaseResponse> {
    return this.http.get<LeaseResponse>(`${this.baseUrl}/${id}`);
  }

  create(payload: LeaseRequest): Observable<LeaseResponse> {
    return this.http.post<LeaseResponse>(this.baseUrl, payload);
  }

  update(id: number, payload: LeaseRequest): Observable<LeaseResponse> {
    return this.http.put<LeaseResponse>(`${this.baseUrl}/${id}`, payload);
  }

  cancel(id: number): Observable<LeaseResponse> {
    return this.http.delete<LeaseResponse>(`${this.baseUrl}/${id}`);
  }
}
