import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MaintenanceRequestService } from '../../services/maintenance-request.service';
import { RentalUnitService } from '../../services/rental-unit.service';
import { TenantService } from '../../services/tenant.service';
import { extractApiError } from '../../services/api-error.util';
import {
  ISSUE_CATEGORIES,
  MAINTENANCE_PRIORITIES,
  MAINTENANCE_STATUSES,
  MaintenancePriority,
  MaintenanceRequestResponse,
  MaintenanceStatus,
  RentalUnitResponse,
  TenantResponse
} from '../../models/models';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { AlertBannerComponent } from '../../shared/alert-banner.component';
import { LoadingStateComponent } from '../../shared/loading-state.component';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ModalShellComponent } from '../../shared/modal-shell.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';

const ALLOWED_STATUS_OPTIONS: Record<MaintenanceStatus, MaintenanceStatus[]> = {
  OPEN: ['OPEN', 'ASSIGNED', 'IN_PROGRESS'],
  ASSIGNED: ['ASSIGNED', 'IN_PROGRESS', 'RESOLVED'],
  IN_PROGRESS: ['IN_PROGRESS', 'ASSIGNED', 'RESOLVED'],
  RESOLVED: ['RESOLVED']
};

@Component({
  selector: 'app-maintenance',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    DatePipe,
    StatusBadgeComponent,
    AlertBannerComponent,
    LoadingStateComponent,
    EmptyStateComponent,
    ModalShellComponent,
    ConfirmDialogComponent
  ],
  templateUrl: './maintenance.component.html',
  styleUrl: './maintenance.component.css'
})
export class MaintenanceComponent implements OnInit {
  requests: MaintenanceRequestResponse[] = [];
  units: RentalUnitResponse[] = [];
  tenants: TenantResponse[] = [];

  readonly statuses = MAINTENANCE_STATUSES;
  readonly priorities = MAINTENANCE_PRIORITIES;
  readonly categories = ISSUE_CATEGORIES;

  statusFilter: MaintenanceStatus | '' = '';
  priorityFilter: MaintenancePriority | '' = '';

  loading = true;
  saving = false;
  deleting = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;
  modalError: string | null = null;

  formOpen = false;
  editingRequest: MaintenanceRequestResponse | null = null;
  maintenanceForm: FormGroup;

  detailsOpen = false;
  selectedRequest: MaintenanceRequestResponse | null = null;

  confirmOpen = false;
  targetRequest: MaintenanceRequestResponse | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly maintenanceService: MaintenanceRequestService,
    private readonly rentalUnitService: RentalUnitService,
    private readonly tenantService: TenantService
  ) {
    this.maintenanceForm = this.fb.group({
      unitId: [null, [Validators.required]],
      tenantId: [null, [Validators.required]],
      requestDate: [''],
      issueCategory: ['Plumbing', [Validators.required, Validators.maxLength(80)]],
      priority: ['MEDIUM', [Validators.required]],
      status: ['OPEN', [Validators.required]],
      description: ['', [Validators.required, Validators.maxLength(1000)]],
      resolutionNotes: ['', [Validators.maxLength(1000)]]
    });
  }

  ngOnInit(): void {
    this.loadReferenceData();
    this.loadRequests();
  }

  loadReferenceData(): void {
    this.rentalUnitService.getAll().subscribe({
      next: (u) => { this.units = u; },
      error: (err) => { this.errorMessage = extractApiError(err); }
    });
    this.tenantService.getAll().subscribe({
      next: (t) => { this.tenants = t; },
      error: (err) => { this.errorMessage = extractApiError(err); }
    });
  }

  loadRequests(): void {
    this.loading = true;
    this.maintenanceService.getAll({
      status: this.statusFilter,
      priority: this.priorityFilter
    }).subscribe({
      next: (data) => {
        this.requests = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
        this.loading = false;
      }
    });
  }

  get availableStatuses(): MaintenanceStatus[] {
    if (!this.editingRequest) {
      return ['OPEN'];
    }
    return ALLOWED_STATUS_OPTIONS[this.editingRequest.status];
  }

  get notesRequired(): boolean {
    return this.maintenanceForm.get('status')?.value === 'RESOLVED';
  }

  formatStatusLabel(status: string): string {
    if (status === 'IN_PROGRESS') return 'In Progress';
    return status.charAt(0) + status.slice(1).toLowerCase();
  }

  openCreate(): void {
    this.editingRequest = null;
    this.modalError = null;
    const today = new Date().toISOString().slice(0, 10);
    this.maintenanceForm.reset({
      unitId: this.units[0]?.unitId ?? null,
      tenantId: this.tenants[0]?.tenantId ?? null,
      requestDate: today,
      issueCategory: 'Plumbing',
      priority: 'MEDIUM',
      status: 'OPEN',
      description: '',
      resolutionNotes: ''
    });
    this.formOpen = true;
  }

  openEdit(req: MaintenanceRequestResponse): void {
    this.editingRequest = req;
    this.modalError = null;
    this.maintenanceForm.reset({
      unitId: req.unitId,
      tenantId: req.tenantId,
      requestDate: req.requestDate,
      issueCategory: req.issueCategory,
      priority: req.priority,
      status: req.status,
      description: req.description,
      resolutionNotes: req.resolutionNotes ?? ''
    });
    this.formOpen = true;
  }

  closeForm(): void {
    this.formOpen = false;
    this.modalError = null;
  }

  submitForm(): void {
    if (this.maintenanceForm.invalid) {
      this.maintenanceForm.markAllAsTouched();
      return;
    }
    const raw = this.maintenanceForm.getRawValue();
    if (raw.status === 'RESOLVED' && (!raw.resolutionNotes || !String(raw.resolutionNotes).trim())) {
      this.modalError = 'Resolution notes are required when marking a maintenance request as Resolved.';
      return;
    }

    this.saving = true;
    this.modalError = null;
    const payload = {
      unitId: Number(raw.unitId),
      tenantId: Number(raw.tenantId),
      requestDate: raw.requestDate || undefined,
      issueCategory: String(raw.issueCategory).trim(),
      priority: raw.priority as MaintenancePriority,
      status: raw.status as MaintenanceStatus,
      description: String(raw.description).trim(),
      resolutionNotes: raw.resolutionNotes ? String(raw.resolutionNotes).trim() : null
    };

    const req$ = this.editingRequest
      ? this.maintenanceService.update(this.editingRequest.requestId, payload)
      : this.maintenanceService.create(payload);

    req$.subscribe({
      next: (saved) => {
        this.saving = false;
        this.formOpen = false;
        this.errorMessage = null;
        this.successMessage = this.editingRequest
          ? `Maintenance request #${saved.requestId} updated to ${this.formatStatusLabel(saved.status)}.`
          : `Maintenance request #${saved.requestId} created with status Open.`;
        this.loadRequests();
      },
      error: (err) => {
        this.saving = false;
        this.modalError = extractApiError(err);
      }
    });
  }

  viewDetails(req: MaintenanceRequestResponse): void {
    this.selectedRequest = req;
    this.detailsOpen = true;
  }

  promptDelete(req: MaintenanceRequestResponse): void {
    this.targetRequest = req;
    this.confirmOpen = true;
  }

  confirmDelete(): void {
    if (!this.targetRequest) return;
    this.deleting = true;
    const target = this.targetRequest;
    this.maintenanceService.delete(target.requestId).subscribe({
      next: () => {
        this.deleting = false;
        this.confirmOpen = false;
        this.targetRequest = null;
        this.errorMessage = null;
        this.successMessage = `Maintenance request #${target.requestId} deleted successfully.`;
        this.loadRequests();
      },
      error: (err) => {
        this.deleting = false;
        this.confirmOpen = false;
        this.targetRequest = null;
        this.errorMessage = extractApiError(err);
      }
    });
  }

  hasError(field: string): boolean {
    const ctrl = this.maintenanceForm.get(field);
    return !!(ctrl && ctrl.invalid && (ctrl.dirty || ctrl.touched));
  }
}
