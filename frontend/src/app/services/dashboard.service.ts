import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { DashboardResponse } from '../models/models';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly baseUrl = `${environment.apiBaseUrl}/dashboard`;

  constructor(private readonly http: HttpClient) {}

  getDashboard(expiryDays = 60): Observable<DashboardResponse> {
    const params = new HttpParams().set('expiryDays', String(expiryDays));
    return this.http.get<DashboardResponse>(this.baseUrl, { params });
  }
}
