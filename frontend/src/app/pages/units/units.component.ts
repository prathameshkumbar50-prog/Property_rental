import { Component, OnInit } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { RentalUnitService } from '../../services/rental-unit.service';
import { PropertyService } from '../../services/property.service';
import { extractApiError } from '../../services/api-error.util';
import { PropertyResponse, RentalUnitResponse, UNIT_STATUSES, UnitStatus } from '../../models/models';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { AlertBannerComponent } from '../../shared/alert-banner.component';
import { LoadingStateComponent } from '../../shared/loading-state.component';
import { EmptyStateComponent } from '../../shared/empty-state.component';
import { ModalShellComponent } from '../../shared/modal-shell.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';

@Component({
  selector: 'app-units',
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
  templateUrl: './units.component.html',
  styleUrl: './units.component.css'
})
export class UnitsComponent implements OnInit {
  units: RentalUnitResponse[] = [];
  properties: PropertyResponse[] = [];
  readonly unitStatuses = UNIT_STATUSES;

  searchTerm = '';
  propertyFilter: number | null = null;
  statusFilter: UnitStatus | '' = '';

  loading = true;
  saving = false;
  deleting = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;
  modalError: string | null = null;

  formOpen = false;
  editingUnit: RentalUnitResponse | null = null;
  unitForm: FormGroup;

  detailsOpen = false;
  selectedUnit: RentalUnitResponse | null = null;

  confirmOpen = false;
  targetUnit: RentalUnitResponse | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly rentalUnitService: RentalUnitService,
    private readonly propertyService: PropertyService
  ) {
    this.unitForm = this.fb.group({
      propertyId: [null, [Validators.required]],
      unitNumber: ['', [Validators.required, Validators.maxLength(30)]],
      floor: [1, [Validators.required, Validators.min(-5), Validators.max(200)]],
      bedrooms: [1, [Validators.required, Validators.min(0), Validators.max(50)]],
      monthlyRent: [null, [Validators.required, Validators.min(0.01)]],
      unitStatus: ['VACANT', [Validators.required]]
    });
  }

  ngOnInit(): void {
    this.loadProperties();
    this.loadUnits();
  }

  loadProperties(): void {
    this.propertyService.getAll().subscribe({
      next: (props) => {
        this.properties = props;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
      }
    });
  }

  loadUnits(): void {
    this.loading = true;
    this.rentalUnitService.getAll({
      propertyId: this.propertyFilter,
      status: this.statusFilter,
      search: this.searchTerm
    }).subscribe({
      next: (data) => {
        this.units = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
        this.loading = false;
      }
    });
  }

  get activeProperties(): PropertyResponse[] {
    return this.properties.filter((p) => p.active);
  }

  get editableStatuses(): UnitStatus[] {
    if (!this.editingUnit) {
      return ['VACANT', 'INACTIVE'];
    }
    if (this.editingUnit.hasActiveLease) {
      return ['OCCUPIED'];
    }
    return ['VACANT', 'INACTIVE'];
  }

  openCreate(): void {
    this.editingUnit = null;
    this.modalError = null;
    const defaultProp = this.activeProperties[0]?.propertyId ?? null;
    this.unitForm.reset({
      propertyId: defaultProp,
      unitNumber: '',
      floor: 1,
      bedrooms: 2,
      monthlyRent: null,
      unitStatus: 'VACANT'
    });
    this.formOpen = true;
  }

  openEdit(unit: RentalUnitResponse): void {
    this.editingUnit = unit;
    this.modalError = null;
    this.unitForm.reset({
      propertyId: unit.propertyId,
      unitNumber: unit.unitNumber,
      floor: unit.floor,
      bedrooms: unit.bedrooms,
      monthlyRent: unit.monthlyRent,
      unitStatus: unit.unitStatus
    });
    this.formOpen = true;
  }

  closeForm(): void {
    this.formOpen = false;
    this.modalError = null;
  }

  submitForm(): void {
    if (this.unitForm.invalid) {
      this.unitForm.markAllAsTouched();
      return;
    }
    this.saving = true;
    this.modalError = null;
    const raw = this.unitForm.getRawValue();
    const payload = {
      propertyId: Number(raw.propertyId),
      unitNumber: String(raw.unitNumber).trim(),
      floor: Number(raw.floor),
      bedrooms: Number(raw.bedrooms),
      monthlyRent: Number(raw.monthlyRent),
      unitStatus: raw.unitStatus as UnitStatus
    };

    const req$ = this.editingUnit
      ? this.rentalUnitService.update(this.editingUnit.unitId, payload)
      : this.rentalUnitService.create(payload);

    req$.subscribe({
      next: (saved) => {
        this.saving = false;
        this.formOpen = false;
        this.errorMessage = null;
        this.successMessage = this.editingUnit
          ? `Rental unit "${saved.unitNumber}" updated successfully.`
          : `Rental unit "${saved.unitNumber}" created successfully.`;
        this.loadUnits();
      },
      error: (err) => {
        this.saving = false;
        this.modalError = extractApiError(err);
      }
    });
  }

  viewDetails(unit: RentalUnitResponse): void {
    this.selectedUnit = unit;
    this.detailsOpen = true;
  }

  deactivateUnit(unit: RentalUnitResponse): void {
    this.rentalUnitService.update(unit.unitId, {
      propertyId: unit.propertyId,
      unitNumber: unit.unitNumber,
      floor: unit.floor,
      bedrooms: unit.bedrooms,
      monthlyRent: unit.monthlyRent,
      unitStatus: 'INACTIVE'
    }).subscribe({
      next: (updated) => {
        this.errorMessage = null;
        this.successMessage = `Rental unit "${updated.unitNumber}" set to Inactive.`;
        this.loadUnits();
      },
      error: (err) => {
        this.errorMessage = extractApiError(err);
      }
    });
  }

  promptDelete(unit: RentalUnitResponse): void {
    this.targetUnit = unit;
    this.confirmOpen = true;
  }

  confirmDelete(): void {
    if (!this.targetUnit) return;
    this.deleting = true;
    const target = this.targetUnit;
    this.rentalUnitService.delete(target.unitId).subscribe({
      next: () => {
        this.deleting = false;
        this.confirmOpen = false;
        this.targetUnit = null;
        this.errorMessage = null;
        this.successMessage = `Rental unit "${target.unitNumber}" deleted successfully.`;
        this.loadUnits();
      },
      error: (err) => {
        this.deleting = false;
        this.confirmOpen = false;
        this.targetUnit = null;
        this.errorMessage = extractApiError(err);
      }
    });
  }

  hasError(field: string): boolean {
    const ctrl = this.unitForm.get(field);
    return !!(ctrl && ctrl.invalid && (ctrl.dirty || ctrl.touched));
  }
}
