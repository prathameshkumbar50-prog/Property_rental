import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  MaintenancePriority,
  MaintenanceRequestPayload,
  MaintenanceRequestResponse,
  MaintenanceStatus
} from '../models/models';

@Injectable({ providedIn: 'root' })
export class MaintenanceRequestService {
  private readonly baseUrl = `${environment.apiBaseUrl}/maintenance-requests`;

  constructor(private readonly http: HttpClient) {}

  getAll(filters?: { status?: MaintenanceStatus | ''; priority?: MaintenancePriority | ''; unitId?: number | null; tenantId?: number | null }): Observable<MaintenanceRequestResponse[]> {
    let params = new HttpParams();
    if (filters?.status) {
      params = params.set('status', filters.status);
    }
    if (filters?.priority) {
      params = params.set('priority', filters.priority);
    }
    if (filters?.unitId) {
      params = params.set('unitId', String(filters.unitId));
    }
    if (filters?.tenantId) {
      params = params.set('tenantId', String(filters.tenantId));
    }
    return this.http.get<MaintenanceRequestResponse[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<MaintenanceRequestResponse> {
    return this.http.get<MaintenanceRequestResponse>(`${this.baseUrl}/${id}`);
  }

  create(payload: MaintenanceRequestPayload): Observable<MaintenanceRequestResponse> {
    return this.http.post<MaintenanceRequestResponse>(this.baseUrl, payload);
  }

  update(id: number, payload: MaintenanceRequestPayload): Observable<MaintenanceRequestResponse> {
    return this.http.put<MaintenanceRequestResponse>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
