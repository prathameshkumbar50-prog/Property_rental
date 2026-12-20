export type PropertyType =
  | 'APARTMENT'
  | 'HOUSE'
  | 'CONDO'
  | 'TOWNHOUSE'
  | 'DUPLEX'
  | 'STUDIO'
  | 'COMMERCIAL';

export type UnitStatus = 'VACANT' | 'OCCUPIED' | 'INACTIVE';

export type LeaseStatus = 'ACTIVE' | 'EXPIRED' | 'CANCELLED' | 'TERMINATED';

export type MaintenancePriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export type MaintenanceStatus = 'OPEN' | 'ASSIGNED' | 'IN_PROGRESS' | 'RESOLVED';

export interface ApiErrorResponse {
  timestamp?: string;
  status?: number;
  error?: string;
  message?: string;
  path?: string;
  fieldErrors?: Record<string, string>;
}

export interface PropertyRequest {
  propertyCode: string;
  propertyName: string;
  propertyType: PropertyType;
  address: string;
  city: string;
  managerName: string;
  active: boolean;
}

export interface PropertyResponse extends PropertyRequest {
  propertyId: number;
  unitCount: number;
  hasActiveLease: boolean;
}

export interface RentalUnitRequest {
  propertyId: number;
  unitNumber: string;
  floor: number;
  bedrooms: number;
  monthlyRent: number;
  unitStatus?: UnitStatus;
}

export interface RentalUnitResponse {
  unitId: number;
  propertyId: number;
  propertyCode: string;
  propertyName: string;
  unitNumber: string;
  floor: number;
  bedrooms: number;
  monthlyRent: number;
  unitStatus: UnitStatus;
  hasLeaseHistory: boolean;
  hasActiveLease: boolean;
  activeLeaseId: number | null;
}

export interface TenantRequest {
  tenantCode: string;
  fullName: string;
  phone: string;
  email: string;
  currentAddress: string;
}

export interface TenantResponse extends TenantRequest {
  tenantId: number;
  leaseCount: number;
  hasLeaseHistory: boolean;
}

export interface LeaseRequest {
  tenantId: number;
  unitId: number;
  startDate: string;
  endDate: string;
  monthlyRent: number;
  depositAmount: number;
  leaseStatus: LeaseStatus;
}

export interface LeaseResponse {
  leaseId: number;
  tenantId: number;
  tenantCode: string;
  tenantName: string;
  unitId: number;
  unitNumber: string;
  propertyId: number;
  propertyCode: string;
  propertyName: string;
  startDate: string;
  endDate: string;
  monthlyRent: number;
  depositAmount: number;
  leaseStatus: LeaseStatus;
  daysUntilExpiry: number | null;
}

export interface MaintenanceRequestPayload {
  unitId: number;
  tenantId: number;
  requestDate?: string;
  issueCategory: string;
  description: string;
  priority: MaintenancePriority;
  status?: MaintenanceStatus;
  resolutionNotes?: string | null;
}

export interface MaintenanceRequestResponse {
  requestId: number;
  unitId: number;
  unitNumber: string;
  propertyId: number;
  propertyName: string;
  tenantId: number;
  tenantCode: string;
  tenantName: string;
  requestDate: string;
  issueCategory: string;
  description: string;
  priority: MaintenancePriority;
  status: MaintenanceStatus;
  resolutionNotes: string | null;
}

export interface MaintenanceSummary {
  open: number;
  assigned: number;
  inProgress: number;
  resolved: number;
  total: number;
}

export interface DashboardResponse {
  totalProperties: number;
  activeProperties: number;
  totalUnits: number;
  occupiedUnits: number;
  vacantUnits: number;
  inactiveUnits: number;
  occupancyRate: number;
  activeLeases: number;
  expiryWindowDays: number;
  expiringSoonCount: number;
  expiringSoonLeases: LeaseResponse[];
  maintenanceSummary: MaintenanceSummary;
  recentMaintenanceRequests: MaintenanceRequestResponse[];
}

export const PROPERTY_TYPES: PropertyType[] = [
  'APARTMENT', 'HOUSE', 'CONDO', 'TOWNHOUSE', 'DUPLEX', 'STUDIO', 'COMMERCIAL'
];

export const UNIT_STATUSES: UnitStatus[] = ['VACANT', 'OCCUPIED', 'INACTIVE'];

export const LEASE_STATUSES: LeaseStatus[] = ['ACTIVE', 'EXPIRED', 'CANCELLED', 'TERMINATED'];

export const MAINTENANCE_PRIORITIES: MaintenancePriority[] = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];

export const MAINTENANCE_STATUSES: MaintenanceStatus[] = ['OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED'];

export const ISSUE_CATEGORIES: string[] = [
  'Plumbing',
  'Electrical',
  'HVAC / Cooling',
  'Appliance Repair',
  'Carpentry & Doors',
  'Painting & Walls',
  'Pest Control',
  'Security & Locks',
  'Other'
];
