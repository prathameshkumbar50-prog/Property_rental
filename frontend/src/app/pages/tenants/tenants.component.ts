import { Component, OnInit } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { TenantService } from '../../services/tenant.service';
import { extractApiError } from '../../services/api-error.util';
import { LeaseResponse, TenantResponse } from '../../models/models';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { AlertBannerComponent } from '../../shared/alert-banner.component';
import { LoadingStateComponent } from '../../shared/loading-state.component';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ModalShellComponent } from '../../shared/modal-shell.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';

@Component({
  selector: 'app-tenants',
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
  templateUrl: './tenants.component.html',
  styleUrl: './tenants.component.css'
})
export class TenantsComponent implements OnInit {
  tenants: TenantResponse[] = [];
  searchTerm = '';

  loading = true;
  saving = false;
  deleting = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;
  modalError: string | null = null;

  formOpen = false;
  editingTenant: TenantResponse | null = null;
  tenantForm: FormGroup;

  detailsOpen = false;
  selectedTenant: TenantResponse | null = null;
  tenantLeases: LeaseResponse[] = [];
  loadingLeases = false;

  confirmOpen = false;
  targetTenant: TenantResponse | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly tenantService: TenantService
  ) {
    this.tenantForm = this.fb.group({
      tenantCode: ['', [Validators.required, Validators.maxLength(30)]],
      fullName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      phone: ['', [Validators.required, Validators.maxLength(25), Validators.pattern(/^[+0-9()\-\s]{7,25}$/)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
      currentAddress: ['', [Validators.required, Validators.maxLength(255)]]
    });
  }

  ngOnInit(): void {
    this.loadTenants();
  }

  loadTenants(): void {
    this.loading = true;
    this.tenantService.getAll(this.searchTerm).subscribe({
      next: (data) => {
        this.tenants = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
        this.loading = false;
      }
    });
  }

  openCreate(): void {
    this.editingTenant = null;
    this.modalError = null;
    this.tenantForm.reset({
      tenantCode: '',
      fullName: '',
      phone: '',
      email: '',
      currentAddress: ''
    });
    this.formOpen = true;
  }

  openEdit(tenant: TenantResponse): void {
    this.editingTenant = tenant;
    this.modalError = null;
    this.tenantForm.reset({
      tenantCode: tenant.tenantCode,
      fullName: tenant.fullName,
      phone: tenant.phone,
      email: tenant.email,
      currentAddress: tenant.currentAddress
    });
    this.formOpen = true;
  }

  closeForm(): void {
    this.formOpen = false;
    this.modalError = null;
  }

  submitForm(): void {
    if (this.tenantForm.invalid) {
      this.tenantForm.markAllAsTouched();
      return;
    }
    this.saving = true;
    this.modalError = null;
    const payload = this.tenantForm.getRawValue();

    const req$ = this.editingTenant
      ? this.tenantService.update(this.editingTenant.tenantId, payload)
      : this.tenantService.create(payload);

    req$.subscribe({
      next: (saved) => {
        this.saving = false;
        this.formOpen = false;
        this.errorMessage = null;
        this.successMessage = this.editingTenant
          ? `Tenant "${saved.fullName}" updated successfully.`
          : `Tenant "${saved.fullName}" registered successfully.`;
        this.loadTenants();
      },
      error: (err) => {
        this.saving = false;
        this.modalError = extractApiError(err);
      }
    });
  }

  viewDetails(tenant: TenantResponse): void {
    this.selectedTenant = tenant;
    this.tenantLeases = [];
    this.detailsOpen = true;
    this.loadingLeases = true;
    this.tenantService.getLeases(tenant.tenantId).subscribe({
      next: (leases) => {
        this.tenantLeases = leases;
        this.loadingLeases = false;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
        this.loadingLeases = false;
      }
    });
  }

  promptDelete(tenant: TenantResponse): void {
    this.targetTenant = tenant;
    this.confirmOpen = true;
  }

  confirmDelete(): void {
    if (!this.targetTenant) return;
    this.deleting = true;
    const target = this.targetTenant;
    this.tenantService.delete(target.tenantId).subscribe({
      next: () => {
        this.deleting = false;
        this.confirmOpen = false;
        this.targetTenant = null;
        this.errorMessage = null;
        this.successMessage = `Tenant "${target.fullName}" deleted successfully.`;
        this.loadTenants();
      },
      error: (err) => {
        this.deleting = false;
        this.confirmOpen = false;
        this.targetTenant = null;
        this.errorMessage = extractApiError(err);
      }
    });
  }

  hasError(field: string): boolean {
    const ctrl = this.tenantForm.get(field);
    return !!(ctrl && ctrl.invalid && (ctrl.dirty || ctrl.touched));
  }
}
