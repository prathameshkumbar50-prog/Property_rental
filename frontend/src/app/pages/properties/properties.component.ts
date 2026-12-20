import { Component, OnInit } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { PropertyService } from '../../services/property.service';
import { extractApiError } from '../../services/api-error.util';
import { PROPERTY_TYPES, PropertyResponse, RentalUnitResponse } from '../../models/models';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { AlertBannerComponent } from '../../shared/alert-banner.component';
import { LoadingStateComponent } from '../../shared/loading-state.component';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ModalShellComponent } from '../../shared/modal-shell.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';

@Component({
  selector: 'app-properties',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    CurrencyPipe,
    StatusBadgeComponent,
    AlertBannerComponent,
    LoadingStateComponent,
    EmptyStateComponent,
    ModalShellComponent,
    ConfirmDialogComponent
  ],
  templateUrl: './properties.component.html',
  styleUrl: './properties.component.css'
})
export class PropertiesComponent implements OnInit {
  properties: PropertyResponse[] = [];
  readonly propertyTypes = PROPERTY_TYPES;

  searchTerm = '';
  activeFilter: 'ALL' | 'ACTIVE' | 'INACTIVE' = 'ALL';

  loading = true;
  saving = false;
  deleting = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;
  modalError: string | null = null;

  formOpen = false;
  editingProperty: PropertyResponse | null = null;
  propertyForm: FormGroup;

  detailsOpen = false;
  selectedProperty: PropertyResponse | null = null;
  propertyUnits: RentalUnitResponse[] = [];
  loadingUnits = false;

  confirmOpen = false;
  targetProperty: PropertyResponse | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly propertyService: PropertyService
  ) {
    this.propertyForm = this.fb.group({
      propertyCode: ['', [Validators.required, Validators.maxLength(30)]],
      propertyName: ['', [Validators.required, Validators.maxLength(120)]],
      propertyType: ['APARTMENT', [Validators.required]],
      address: ['', [Validators.required, Validators.maxLength(255)]],
      city: ['', [Validators.required, Validators.maxLength(100)]],
      managerName: ['', [Validators.required, Validators.maxLength(100)]],
      active: [true]
    });
  }

  ngOnInit(): void {
    this.loadProperties();
  }

  loadProperties(): void {
    this.loading = true;
    const activeParam = this.activeFilter === 'ALL' ? null : this.activeFilter === 'ACTIVE';
    this.propertyService.getAll(this.searchTerm, activeParam).subscribe({
      next: (data) => {
        this.properties = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
        this.loading = false;
      }
    });
  }

  openCreate(): void {
    this.editingProperty = null;
    this.modalError = null;
    this.propertyForm.reset({
      propertyCode: '',
      propertyName: '',
      propertyType: 'APARTMENT',
      address: '',
      city: '',
      managerName: '',
      active: true
    });
    this.formOpen = true;
  }

  openEdit(property: PropertyResponse): void {
    this.editingProperty = property;
    this.modalError = null;
    this.propertyForm.reset({
      propertyCode: property.propertyCode,
      propertyName: property.propertyName,
      propertyType: property.propertyType,
      address: property.address,
      city: property.city,
      managerName: property.managerName,
      active: property.active
    });
    this.formOpen = true;
  }

  closeForm(): void {
    this.formOpen = false;
    this.modalError = null;
  }

  submitForm(): void {
    if (this.propertyForm.invalid) {
      this.propertyForm.markAllAsTouched();
      return;
    }
    this.saving = true;
    this.modalError = null;
    const payload = this.propertyForm.getRawValue();

    const request$ = this.editingProperty
      ? this.propertyService.update(this.editingProperty.propertyId, payload)
      : this.propertyService.create(payload);

    request$.subscribe({
      next: (saved) => {
        this.saving = false;
        this.formOpen = false;
        this.errorMessage = null;
        this.successMessage = this.editingProperty
          ? `Property "${saved.propertyName}" updated successfully.`
          : `Property "${saved.propertyName}" created successfully.`;
        this.loadProperties();
      },
      error: (err) => {
        this.saving = false;
        this.modalError = extractApiError(err);
      }
    });
  }

  viewDetails(property: PropertyResponse): void {
    this.selectedProperty = property;
    this.propertyUnits = [];
    this.detailsOpen = true;
    this.loadingUnits = true;
    this.propertyService.getUnitsByProperty(property.propertyId).subscribe({
      next: (units) => {
        this.propertyUnits = units;
        this.loadingUnits = false;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
        this.loadingUnits = false;
      }
    });
  }

  promptDelete(property: PropertyResponse): void {
    this.targetProperty = property;
    this.confirmOpen = true;
  }

  confirmDelete(): void {
    if (!this.targetProperty) return;
    this.deleting = true;
    const target = this.targetProperty;
    this.propertyService.deleteOrDeactivate(target.propertyId).subscribe({
      next: (deactivated) => {
        this.deleting = false;
        this.confirmOpen = false;
        this.targetProperty = null;
        this.errorMessage = null;
        this.successMessage = deactivated
          ? `Property "${target.propertyName}" has rental units, so it was deactivated instead of deleted.`
          : `Property "${target.propertyName}" deleted successfully.`;
        this.loadProperties();
      },
      error: (err) => {
        this.deleting = false;
        this.confirmOpen = false;
        this.targetProperty = null;
        this.errorMessage = extractApiError(err);
      }
    });
  }

  hasError(field: string): boolean {
    const ctrl = this.propertyForm.get(field);
    return !!(ctrl && ctrl.invalid && (ctrl.dirty || ctrl.touched));
  }
}
