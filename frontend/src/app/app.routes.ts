import { Routes } from '@angular/router';

import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { PropertiesComponent } from './pages/properties/properties.component';
import { UnitsComponent } from './pages/units/units.component';
import { TenantsComponent } from './pages/tenants/tenants.component';
import { LeasesComponent } from './pages/leases/leases.component';
import { MaintenanceComponent } from './pages/maintenance/maintenance.component';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },

  { path: 'dashboard', component: DashboardComponent, title: 'Dashboard — EstateDesk' },

  { path: 'properties', component: PropertiesComponent, title: 'Properties — EstateDesk' },

  { path: 'units', component: UnitsComponent, title: 'Rental Units — EstateDesk' },

  { path: 'tenants', component: TenantsComponent, title: 'Tenants — EstateDesk' },

  { path: 'leases', component: LeasesComponent, title: 'Leases — EstateDesk' },

  { path: 'maintenance-requests', component: MaintenanceComponent, title: 'Maintenance Requests — EstateDesk' },

  { path: '**', redirectTo: 'dashboard' }
];