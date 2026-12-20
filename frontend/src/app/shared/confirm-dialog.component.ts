import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ModalShellComponent } from './modal-shell.component';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [CommonModule, ModalShellComponent],
  template: `
    <app-modal-shell [open]="open" [title]="title" size="narrow" (close)="cancel.emit()">
      <p class="confirm-message">{{ message }}</p>
      <div class="form-actions">
        <button type="button" class="btn btn-secondary" [disabled]="busy" (click)="cancel.emit()">
          {{ cancelLabel }}
        </button>
        <button
          type="button"
          class="btn"
          [ngClass]="danger ? 'btn-danger' : 'btn-primary'"
          [disabled]="busy"
          (click)="confirm.emit()"
        >
          {{ busy ? 'Processing...' : confirmLabel }}
        </button>
      </div>
    </app-modal-shell>
  `,
  styles: [`
    .confirm-message {
      font-size: 0.925rem;
      color: var(--text-secondary);
      line-height: 1.55;
    }
  `]
})
export class ConfirmDialogComponent {
  @Input() open = false;
  @Input() title = 'Confirm Action';
  @Input() message = 'Are you sure you want to continue?';
  @Input() confirmLabel = 'Confirm';
  @Input() cancelLabel = 'Cancel';
  @Input() danger = true;
  @Input() busy = false;
  @Output() confirm = new EventEmitter<void>();
  @Output() cancel = new EventEmitter<void>();
}
