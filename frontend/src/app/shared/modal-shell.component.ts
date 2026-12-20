import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-modal-shell',
  standalone: true,
  imports: [CommonModule],
  template: `
    <dialog
      #dialogEl
      class="app-dialog"
      [class.dialog-wide]="size === 'wide'"
      [class.dialog-narrow]="size === 'narrow'"
      (cancel)="onCancel($event)"
      (click)="onBackdropClick($event)"
    >
      <div class="dialog-header">
        <h2 class="dialog-title">{{ title }}</h2>
        <button type="button" class="dialog-close" (click)="close.emit()" aria-label="Close dialog">
          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"/>
            <line x1="6" y1="6" x2="18" y2="18"/>
          </svg>
        </button>
      </div>
      <div class="dialog-body">
        <ng-content></ng-content>
      </div>
    </dialog>
  `
})
export class ModalShellComponent implements AfterViewInit, OnChanges {
  @Input() open = false;
  @Input() title = '';
  @Input() size: 'default' | 'wide' | 'narrow' = 'default';
  @Output() close = new EventEmitter<void>();

  @ViewChild('dialogEl') private dialogRef?: ElementRef<HTMLDialogElement>;

  ngAfterViewInit(): void {
    this.syncDialogState();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['open']) {
      this.syncDialogState();
    }
  }

  onCancel(event: Event): void {
    event.preventDefault();
    this.close.emit();
  }

  onBackdropClick(event: MouseEvent): void {
    const dialog = this.dialogRef?.nativeElement;
    if (dialog && event.target === dialog) {
      this.close.emit();
    }
  }

  private syncDialogState(): void {
    const dialog = this.dialogRef?.nativeElement;
    if (!dialog) return;

    if (this.open && !dialog.open) {
      dialog.showModal();
    } else if (!this.open && dialog.open) {
      dialog.close();
    }
  }
}
