package com.propertyrental.system.dto;

import java.util.List;

public class DashboardResponse {

    private long totalProperties;
    private long activeProperties;
    private long totalUnits;
    private long occupiedUnits;
    private long vacantUnits;
    private long inactiveUnits;
    private double occupancyRate;
    private long activeLeases;
    private int expiryWindowDays;
    private long expiringSoonCount;
    private List<LeaseResponse> expiringSoonLeases;
    private MaintenanceSummary maintenanceSummary;
    private List<MaintenanceRequestResponse> recentMaintenanceRequests;

    public static class MaintenanceSummary {
        private long open;
        private long assigned;
        private long inProgress;
        private long resolved;
        private long total;

        public MaintenanceSummary() {}

        public MaintenanceSummary(long open, long assigned, long inProgress, long resolved) {
            this.open = open;
            this.assigned = assigned;
            this.inProgress = inProgress;
            this.resolved = resolved;
            this.total = open + assigned + inProgress + resolved;
        }

        public long getOpen() { return open; }
        public void setOpen(long open) { this.open = open; }
        public long getAssigned() { return assigned; }
        public void setAssigned(long assigned) { this.assigned = assigned; }
        public long getInProgress() { return inProgress; }
        public void setInProgress(long inProgress) { this.inProgress = inProgress; }
        public long getResolved() { return resolved; }
        public void setResolved(long resolved) { this.resolved = resolved; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
    }

    public long getTotalProperties() { return totalProperties; }
    public void setTotalProperties(long totalProperties) { this.totalProperties = totalProperties; }
    public long getActiveProperties() { return activeProperties; }
    public void setActiveProperties(long activeProperties) { this.activeProperties = activeProperties; }
    public long getTotalUnits() { return totalUnits; }
    public void setTotalUnits(long totalUnits) { this.totalUnits = totalUnits; }
    public long getOccupiedUnits() { return occupiedUnits; }
    public void setOccupiedUnits(long occupiedUnits) { this.occupiedUnits = occupiedUnits; }
    public long getVacantUnits() { return vacantUnits; }
    public void setVacantUnits(long vacantUnits) { this.vacantUnits = vacantUnits; }
    public long getInactiveUnits() { return inactiveUnits; }
    public void setInactiveUnits(long inactiveUnits) { this.inactiveUnits = inactiveUnits; }
    public double getOccupancyRate() { return occupancyRate; }
    public void setOccupancyRate(double occupancyRate) { this.occupancyRate = occupancyRate; }
    public long getActiveLeases() { return activeLeases; }
    public void setActiveLeases(long activeLeases) { this.activeLeases = activeLeases; }
    public int getExpiryWindowDays() { return expiryWindowDays; }
    public void setExpiryWindowDays(int expiryWindowDays) { this.expiryWindowDays = expiryWindowDays; }
    public long getExpiringSoonCount() { return expiringSoonCount; }
    public void setExpiringSoonCount(long expiringSoonCount) { this.expiringSoonCount = expiringSoonCount; }
    public List<LeaseResponse> getExpiringSoonLeases() { return expiringSoonLeases; }
    public void setExpiringSoonLeases(List<LeaseResponse> expiringSoonLeases) { this.expiringSoonLeases = expiringSoonLeases; }
    public MaintenanceSummary getMaintenanceSummary() { return maintenanceSummary; }
    public void setMaintenanceSummary(MaintenanceSummary maintenanceSummary) { this.maintenanceSummary = maintenanceSummary; }
    public List<MaintenanceRequestResponse> getRecentMaintenanceRequests() { return recentMaintenanceRequests; }
    public void setRecentMaintenanceRequests(List<MaintenanceRequestResponse> recentMaintenanceRequests) { this.recentMaintenanceRequests = recentMaintenanceRequests; }
}
