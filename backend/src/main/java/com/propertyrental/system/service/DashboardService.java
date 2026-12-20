package com.propertyrental.system.service;

import com.propertyrental.system.dto.DashboardResponse;
import com.propertyrental.system.dto.LeaseResponse;
import com.propertyrental.system.dto.MaintenanceRequestResponse;
import com.propertyrental.system.entity.LeaseStatus;
import com.propertyrental.system.entity.MaintenanceStatus;
import com.propertyrental.system.entity.UnitStatus;
import com.propertyrental.system.repository.LeaseRepository;
import com.propertyrental.system.repository.MaintenanceRequestRepository;
import com.propertyrental.system.repository.PropertyRepository;
import com.propertyrental.system.repository.RentalUnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final PropertyRepository propertyRepository;
    private final RentalUnitRepository rentalUnitRepository;
    private final LeaseRepository leaseRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final LeaseService leaseService;
    private final MaintenanceRequestService maintenanceRequestService;

    public DashboardService(PropertyRepository propertyRepository,
                            RentalUnitRepository rentalUnitRepository,
                            LeaseRepository leaseRepository,
                            MaintenanceRequestRepository maintenanceRequestRepository,
                            LeaseService leaseService,
                            MaintenanceRequestService maintenanceRequestService) {
        this.propertyRepository = propertyRepository;
        this.rentalUnitRepository = rentalUnitRepository;
        this.leaseRepository = leaseRepository;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
        this.leaseService = leaseService;
        this.maintenanceRequestService = maintenanceRequestService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(int expiryDays) {
        int window = expiryDays > 0 ? Math.min(expiryDays, 365) : 60;

        long totalProperties = propertyRepository.count();
        long activeProperties = propertyRepository.countByActiveTrue();

        long occupiedUnits = rentalUnitRepository.countByUnitStatus(UnitStatus.OCCUPIED);
        long vacantUnits = rentalUnitRepository.countByUnitStatus(UnitStatus.VACANT);
        long inactiveUnits = rentalUnitRepository.countByUnitStatus(UnitStatus.INACTIVE);
        long totalUnits = occupiedUnits + vacantUnits + inactiveUnits;
        long activeInventory = occupiedUnits + vacantUnits;
        double occupancyRate = activeInventory > 0
                ? Math.round((occupiedUnits * 1000.0) / activeInventory) / 10.0
                : 0.0;

        long activeLeases = leaseRepository.countByLeaseStatus(LeaseStatus.ACTIVE);
        LocalDate today = LocalDate.now();
        List<LeaseResponse> expiringSoon = leaseRepository
                .findExpiringActiveLeases(today, today.plusDays(window)).stream()
                .map(leaseService::toResponse)
                .toList();

        long open = maintenanceRequestRepository.countByStatus(MaintenanceStatus.OPEN);
        long assigned = maintenanceRequestRepository.countByStatus(MaintenanceStatus.ASSIGNED);
        long inProgress = maintenanceRequestRepository.countByStatus(MaintenanceStatus.IN_PROGRESS);
        long resolved = maintenanceRequestRepository.countByStatus(MaintenanceStatus.RESOLVED);

        List<MaintenanceRequestResponse> recentMaintenance = maintenanceRequestRepository
                .findAllWithDetails().stream()
                .limit(5)
                .map(maintenanceRequestService::toResponse)
                .toList();

        DashboardResponse response = new DashboardResponse();
        response.setTotalProperties(totalProperties);
        response.setActiveProperties(activeProperties);
        response.setTotalUnits(totalUnits);
        response.setOccupiedUnits(occupiedUnits);
        response.setVacantUnits(vacantUnits);
        response.setInactiveUnits(inactiveUnits);
        response.setOccupancyRate(occupancyRate);
        response.setActiveLeases(activeLeases);
        response.setExpiryWindowDays(window);
        response.setExpiringSoonCount(expiringSoon.size());
        response.setExpiringSoonLeases(expiringSoon);
        response.setMaintenanceSummary(new DashboardResponse.MaintenanceSummary(open, assigned, inProgress, resolved));
        response.setRecentMaintenanceRequests(recentMaintenance);
        return response;
    }
}
