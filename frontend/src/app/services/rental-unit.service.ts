import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { RentalUnitRequest, RentalUnitResponse, UnitStatus } from '../models/models';

@Injectable({ providedIn: 'root' })
export class RentalUnitService {
  private readonly baseUrl = `${environment.apiBaseUrl}/units`;

  constructor(private readonly http: HttpClient) {}

  getAll(filters?: { propertyId?: number | null; status?: UnitStatus | ''; search?: string }): Observable<RentalUnitResponse[]> {
    let params = new HttpParams();
    if (filters?.propertyId) {
      params = params.set('propertyId', String(filters.propertyId));
    }
    if (filters?.status) {
      params = params.set('status', filters.status);
    }
    if (filters?.search && filters.search.trim().length > 0) {
      params = params.set('search', filters.search.trim());
    }
    return this.http.get<RentalUnitResponse[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<RentalUnitResponse> {
    return this.http.get<RentalUnitResponse>(`${this.baseUrl}/${id}`);
  }

  create(payload: RentalUnitRequest): Observable<RentalUnitResponse> {
    return this.http.post<RentalUnitResponse>(this.baseUrl, payload);
  }

  update(id: number, payload: RentalUnitRequest): Observable<RentalUnitResponse> {
    return this.http.put<RentalUnitResponse>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
