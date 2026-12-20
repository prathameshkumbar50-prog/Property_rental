import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

const LABELS: Record<string, string> = {
  ACTIVE: 'Active',
  INACTIVE: 'Inactive',
  VACANT: 'Vacant',
  OCCUPIED: 'Occupied',
  EXPIRED: 'Expired',
  CANCELLED: 'Cancelled',
  TERMINATED: 'Terminated',
  OPEN: 'Open',
  ASSIGNED: 'Assigned',
  IN_PROGRESS: 'In Progress',
  RESOLVED: 'Resolved',
  LOW: 'Low',
  MEDIUM: 'Medium',
  HIGH: 'High',
  URGENT: 'Urgent',
  APARTMENT: 'Apartment',
  HOUSE: 'House',
  CONDO: 'Condo',
  TOWNHOUSE: 'Townhouse',
  DUPLEX: 'Duplex',
  STUDIO: 'Studio',
  COMMERCIAL: 'Commercial'
};

@Component({
  selector: 'app-status-badge',
  standalone: true,
  imports: [CommonModule],
  template: `
    <span class="badge" [ngClass]="variantClass">
      <span class="dot" aria-hidden="true"></span>
      {{ displayLabel }}
    </span>
  `,
  styles: [`
    .badge {
      display: inline-flex;
      align-items: center;
      gap: 0.38rem;
      padding: 0.2rem 0.6rem;
      border-radius: 999px;
      font-size: 0.75rem;
      font-weight: 600;
      border: 1px solid transparent;
      white-space: nowrap;
      line-height: 1.3;
    }
    .dot {
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: currentColor;
    }
    .v-success { background: var(--success-bg); color: var(--success); border-color: var(--success-border); }
    .v-warning { background: var(--warning-bg); color: var(--warning); border-color: var(--warning-border); }
    .v-danger  { background: var(--danger-bg);  color: var(--danger);  border-color: var(--danger-border); }
    .v-info    { background: var(--info-bg);    color: var(--info);    border-color: var(--info-border); }
    .v-purple  { background: var(--purple-bg);  color: var(--purple);  border-color: var(--purple-border); }
    .v-neutral { background: #f1f5f9; color: #475569; border-color: #cbd5e1; }
  `]
})
export class StatusBadgeComponent {
  @Input({ required: true }) value = '';

  get displayLabel(): string {
    return LABELS[this.value] ?? this.value;
  }

  get variantClass(): string {
    switch (this.value) {
      case 'ACTIVE':
      case 'VACANT':
      case 'RESOLVED':
        return 'v-success';
      case 'OCCUPIED':
      case 'IN_PROGRESS':
        return 'v-info';
      case 'ASSIGNED':
        return 'v-purple';
      case 'OPEN':
      case 'MEDIUM':
      case 'HIGH':
      case 'EXPIRED':
        return 'v-warning';
      case 'URGENT':
      case 'CANCELLED':
      case 'TERMINATED':
        return 'v-danger';
      case 'INACTIVE':
      case 'LOW':
      default:
        return 'v-neutral';
    }
  }
}
