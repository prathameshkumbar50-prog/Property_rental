import { Component, OnInit } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DashboardService } from '../../services/dashboard.service';
import { extractApiError } from '../../services/api-error.util';
import { DashboardResponse } from '../../models/models';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { AlertBannerComponent } from '../../shared/alert-banner.component';
import { LoadingStateComponent } from '../../shared/loading-state.component';
import { EmptyStateComponent } from '../../shared/empty-state.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
    CurrencyPipe,
    DatePipe,
    StatusBadgeComponent,
    AlertBannerComponent,
    LoadingStateComponent,
    EmptyStateComponent
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  dashboard: DashboardResponse | null = null;
  expiryDays = 60;
  loading = true;
  errorMessage: string | null = null;

  constructor(private readonly dashboardService: DashboardService) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    this.errorMessage = null;
    this.dashboardService.getDashboard(this.expiryDays).subscribe({
      next: (data) => {
        this.dashboard = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
        this.loading = false;
      }
    });
  }

  getBarWidth(value: number, total: number): number {
    if (!total || total <= 0) return 0;
    return Math.round((value / total) * 100);
  }
}
