import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-alert-banner',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (message) {
      <div class="alert" [ngClass]="'alert-' + type" [attr.role]="type === 'error' ? 'alert' : 'status'">
        <span class="alert-text">{{ message }}</span>
        <button type="button" class="alert-close" (click)="dismiss.emit()" aria-label="Dismiss message">&times;</button>
      </div>
    }
  `,
  styles: [`
    .alert {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 0.75rem;
      padding: 0.75rem 1rem;
      border-radius: var(--radius-sm);
      border: 1px solid transparent;
      font-size: 0.875rem;
      font-weight: 500;
      margin-bottom: 1rem;
    }
    .alert-success { background: var(--success-bg); color: var(--success); border-color: var(--success-border); }
    .alert-error   { background: var(--danger-bg);  color: var(--danger);  border-color: var(--danger-border); }
    .alert-info    { background: var(--info-bg);    color: var(--info);    border-color: var(--info-border); }
    .alert-close {
      border: none;
      background: transparent;
      color: inherit;
      font-size: 1.2rem;
      line-height: 1;
      cursor: pointer;
      padding: 0 0.25rem;
    }
  `]
})
export class AlertBannerComponent {
  @Input() message: string | null = null;
  @Input() type: 'success' | 'error' | 'info' = 'info';
  @Output() dismiss = new EventEmitter<void>();
}
