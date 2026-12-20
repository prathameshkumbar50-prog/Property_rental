import { Component, OnInit } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import {
  AbstractControl,
  FormBuilder,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';
import { LeaseService } from '../../services/lease.service';
import { RentalUnitService } from '../../services/rental-unit.service';
import { TenantService } from '../../services/tenant.service';
import { extractApiError } from '../../services/api-error.util';
import {
  LEASE_STATUSES,
  LeaseResponse,
  LeaseStatus,
  RentalUnitResponse,
  TenantResponse
} from '../../models/models';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { AlertBannerComponent } from '../../shared/alert-banner.component';
import { LoadingStateComponent } from '../../shared/loading-state.component';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ModalShellComponent } from '../../shared/modal-shell.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';

function dateRangeValidator(group: AbstractControl): ValidationErrors | null {
  const start = group.get('startDate')?.value;
  const end = group.get('endDate')?.value;
  if (start && end && end < start) {
    return { dateRangeInvalid: true };
  }
  return null;
}

@Component({
  selector: 'app-leases',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    CurrencyPipe,
    DatePipe,
    StatusBadgeComponent,
    AlertBannerComponent,
    LoadingStateComponent,
    EmptyStateComponent,
    ModalShellComponent,
    ConfirmDialogComponent
  ],
  templateUrl: './leases.component.html',
  styleUrl: './leases.component.css'
})
export class LeasesComponent implements OnInit {
  leases: LeaseResponse[] = [];
  units: RentalUnitResponse[] = [];
  tenants: TenantResponse[] = [];
  readonly leaseStatuses = LEASE_STATUSES;

  statusFilter: LeaseStatus | '' = '';
  unitFilter: number | null = null;
  expiringOnly = false;

  loading = true;
  saving = false;
  cancelling = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;
  modalError: string | null = null;

  formOpen = false;
  editingLease: LeaseResponse | null = null;
  leaseForm: FormGroup;

  detailsOpen = false;
  selectedLease: LeaseResponse | null = null;

  confirmOpen = false;
  targetLease: LeaseResponse | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly leaseService: LeaseService,
    private readonly rentalUnitService: RentalUnitService,
    private readonly tenantService: TenantService
  ) {
    this.leaseForm = this.fb.group(
      {
        tenantId: [null, [Validators.required]],
        unitId: [null, [Validators.required]],
        startDate: ['', [Validators.required]],
        endDate: ['', [Validators.required]],
        monthlyRent: [null, [Validators.required, Validators.min(0.01)]],
        depositAmount: [0, [Validators.required, Validators.min(0)]],
        leaseStatus: ['ACTIVE', [Validators.required]]
      },
      { validators: dateRangeValidator }
    );
  }

  ngOnInit(): void {
    this.loadReferenceData();
    this.loadLeases();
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

  loadLeases(): void {
    this.loading = true;
    this.leaseService.getAll({
      status: this.statusFilter,
      unitId: this.unitFilter,
      expiringDays: this.expiringOnly ? 60 : null
    }).subscribe({
      next: (data) => {
        this.leases = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
        this.loading = false;
      }
    });
  }

  onUnitSelected(): void {
    if (this.editingLease) return;
    const unitId = Number(this.leaseForm.get('unitId')?.value);
    const unit = this.units.find((u) => u.unitId === unitId);
    if (unit) {
      this.leaseForm.patchValue({
        monthlyRent: unit.monthlyRent,
        depositAmount: unit.monthlyRent * 2
      });
    }
  }

  get potentialOverlapWarning(): string | null {
    const raw = this.leaseForm.getRawValue();
    if (!raw.unitId || !raw.startDate || !raw.endDate || raw.leaseStatus !== 'ACTIVE') {
      return null;
    }
    const unitId = Number(raw.unitId);
    const excludeId = this.editingLease?.leaseId ?? null;
    const conflict = this.leases.find(
      (l) =>
        l.unitId === unitId &&
        l.leaseStatus === 'ACTIVE' &&
        l.leaseId !== excludeId &&
        l.startDate <= raw.endDate &&
        l.endDate >= raw.startDate
    );
    if (!conflict) return null;
    return `Heads up: Unit ${conflict.unitNumber} already has an active lease (#${conflict.leaseId}: ${conflict.startDate} to ${conflict.endDate}). Submitting will be rejected by the backend overlap rule.`;
  }

  get editableStatuses(): LeaseStatus[] {
    if (!this.editingLease) return ['ACTIVE'];
    if (this.editingLease.leaseStatus === 'ACTIVE') {
      return ['ACTIVE', 'EXPIRED', 'CANCELLED', 'TERMINATED'];
    }
    return [this.editingLease.leaseStatus];
  }

  openCreate(): void {
    this.editingLease = null;
    this.modalError = null;
    const today = new Date().toISOString().slice(0, 10);
    const nextYear = new Date();
    nextYear.setFullYear(nextYear.getFullYear() + 1);
    const endDefault = nextYear.toISOString().slice(0, 10);

    this.leaseForm.reset({
      tenantId: this.tenants[0]?.tenantId ?? null,
      unitId: null,
      startDate: today,
      endDate: endDefault,
      monthlyRent: null,
      depositAmount: 0,
      leaseStatus: 'ACTIVE'
    });
    this.formOpen = true;
  }

  openEdit(lease: LeaseResponse): void {
    this.editingLease = lease;
    this.modalError = null;
    this.leaseForm.reset({
      tenantId: lease.tenantId,
      unitId: lease.unitId,
      startDate: lease.startDate,
      endDate: lease.endDate,
      monthlyRent: lease.monthlyRent,
      depositAmount: lease.depositAmount,
      leaseStatus: lease.leaseStatus
    });
    this.formOpen = true;
  }

  closeForm(): void {
    this.formOpen = false;
    this.modalError = null;
  }

  submitForm(): void {
    if (this.leaseForm.invalid) {
      this.leaseForm.markAllAsTouched();
      return;
    }
    this.saving = true;
    this.modalError = null;
    const raw = this.leaseForm.getRawValue();
    const payload = {
      tenantId: Number(raw.tenantId),
      unitId: Number(raw.unitId),
      startDate: raw.startDate,
      endDate: raw.endDate,
      monthlyRent: Number(raw.monthlyRent),
      depositAmount: Number(raw.depositAmount),
      leaseStatus: raw.leaseStatus as LeaseStatus
    };

    const req$ = this.editingLease
      ? this.leaseService.update(this.editingLease.leaseId, payload)
      : this.leaseService.create(payload);

    req$.subscribe({
      next: (saved) => {
        this.saving = false;
        this.formOpen = false;
        this.errorMessage = null;
        this.successMessage = this.editingLease
          ? `Lease #${saved.leaseId} updated successfully.`
          : `Lease #${saved.leaseId} created for Unit ${saved.unitNumber}. Unit status synchronized.`;
        this.loadLeases();
        this.loadReferenceData();
      },
      error: (err) => {
        this.saving = false;
        this.modalError = extractApiError(err);
      }
    });
  }

  viewDetails(lease: LeaseResponse): void {
    this.selectedLease = lease;
    this.detailsOpen = true;
  }

  promptCancel(lease: LeaseResponse): void {
    this.targetLease = lease;
    this.confirmOpen = true;
  }

  confirmCancel(): void {
    if (!this.targetLease) return;
    this.cancelling = true;
    const target = this.targetLease;
    this.leaseService.cancel(target.leaseId).subscribe({
      next: (cancelled) => {
        this.cancelling = false;
        this.confirmOpen = false;
        this.targetLease = null;
        this.errorMessage = null;
        this.successMessage = `Lease #${cancelled.leaseId} cancelled. Unit ${cancelled.unitNumber} occupancy updated.`;
        this.loadLeases();
        this.loadReferenceData();
      },
      error: (err) => {
        this.cancelling = false;
        this.confirmOpen = false;
        this.targetLease = null;
        this.errorMessage = extractApiError(err);
      }
    });
  }

  hasError(field: string): boolean {
    const ctrl = this.leaseForm.get(field);
    return !!(ctrl && ctrl.invalid && (ctrl.dirty || ctrl.touched));
  }
}
