import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  template: `
    <div class="empty-box">
      <div class="empty-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" width="26" height="26" fill="none" stroke="currentColor" stroke-width="1.6">
          <rect x="3" y="4" width="18" height="16" rx="2"/>
          <path d="M3 10h18M8 15h4"/>
        </svg>
      </div>
      <div class="empty-title">{{ title }}</div>
      @if (message) {
        <p class="empty-message">{{ message }}</p>
      }
      <ng-content></ng-content>
    </div>
  `,
  styles: [`
    .empty-box {
      text-align: center;
      padding: 3rem 1.25rem;
      color: var(--text-muted);
    }
    .empty-icon {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 48px;
      height: 48px;
      border-radius: 12px;
      background: #f1f5f9;
      color: #64748b;
      margin-bottom: 0.8rem;
    }
    .empty-title {
      font-size: 0.95rem;
      font-weight: 600;
      color: var(--text-primary);
    }
    .empty-message {
      margin: 0.3rem auto 0;
      max-width: 380px;
      font-size: 0.85rem;
      color: var(--text-muted);
    }
  `]
})
export class EmptyStateComponent {
  @Input() title = 'No records found';
  @Input() message = '';
}
