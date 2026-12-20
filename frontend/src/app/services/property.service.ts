import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PropertyRequest, PropertyResponse, RentalUnitResponse } from '../models/models';

@Injectable({ providedIn: 'root' })
export class PropertyService {
  private readonly baseUrl = `${environment.apiBaseUrl}/properties`;

  constructor(private readonly http: HttpClient) {}

  getAll(search?: string, active?: boolean | null): Observable<PropertyResponse[]> {
    let params = new HttpParams();
    if (search && search.trim().length > 0) {
      params = params.set('search', search.trim());
    }
    if (active !== null && active !== undefined) {
      params = params.set('active', String(active));
    }
    return this.http.get<PropertyResponse[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<PropertyResponse> {
    return this.http.get<PropertyResponse>(`${this.baseUrl}/${id}`);
  }

  getUnitsByProperty(id: number): Observable<RentalUnitResponse[]> {
    return this.http.get<RentalUnitResponse[]>(`${this.baseUrl}/${id}/units`);
  }

  create(payload: PropertyRequest): Observable<PropertyResponse> {
    return this.http.post<PropertyResponse>(this.baseUrl, payload);
  }

  update(id: number, payload: PropertyRequest): Observable<PropertyResponse> {
    return this.http.put<PropertyResponse>(`${this.baseUrl}/${id}`, payload);
  }

  deleteOrDeactivate(id: number): Observable<PropertyResponse | null> {
    return this.http.delete<PropertyResponse | null>(`${this.baseUrl}/${id}`);
  }
}
