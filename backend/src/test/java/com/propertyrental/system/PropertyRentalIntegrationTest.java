package com.propertyrental.system;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PropertyRentalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long createProperty(String code, String name) throws Exception {
        String body = """
            {
              "propertyCode": "%s",
              "propertyName": "%s",
              "propertyType": "APARTMENT",
              "address": "100 Main Street",
              "city": "Bengaluru",
              "managerName": "Anita Rao",
              "active": true
            }
            """.formatted(code, name);

        MvcResult result = mockMvc.perform(post("/api/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.propertyId").isNumber())
                .andExpect(jsonPath("$.propertyCode").value(code))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("propertyId").asLong();
    }

    private long createUnit(long propertyId, String unitNumber, double rent) throws Exception {
        String body = """
            {
              "propertyId": %d,
              "unitNumber": "%s",
              "floor": 1,
              "bedrooms": 2,
              "monthlyRent": %.2f,
              "unitStatus": "VACANT"
            }
            """.formatted(propertyId, unitNumber, rent);

        MvcResult result = mockMvc.perform(post("/api/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.unitId").isNumber())
                .andExpect(jsonPath("$.unitNumber").value(unitNumber))
                .andExpect(jsonPath("$.unitStatus").value("VACANT"))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("unitId").asLong();
    }

    private long createTenant(String code, String fullName, String email) throws Exception {
        String body = """
            {
              "tenantCode": "%s",
              "fullName": "%s",
              "phone": "+91 9876543210",
              "email": "%s",
              "currentAddress": "22 Residency Road, Bengaluru"
            }
            """.formatted(code, fullName, email);

        MvcResult result = mockMvc.perform(post("/api/tenants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tenantId").isNumber())
                .andExpect(jsonPath("$.tenantCode").value(code))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("tenantId").asLong();
    }

    @Test
    void fullEndToEndWorkflow_coversAllSevenProjectScenarios() throws Exception {
        // TEST 1: Create property and rental units
        long propId = createProperty("PROP-101", "Greenwood Residency");
        long unitA101 = createUnit(propId, "A101", 25000.00);
        long unitA102 = createUnit(propId, "A102", 28000.00);

        // TEST 2: Register tenants
        long tenant1 = createTenant("TEN-001", "Rahul Sharma", "rahul.sharma@example.com");
        long tenant2 = createTenant("TEN-002", "Meera Nair", "meera.nair@example.com");

        // TEST 3: Create an active lease (expiring in 20 days to verify dashboard expiring soon)
        LocalDate start = LocalDate.now().minusMonths(1);
        LocalDate end = LocalDate.now().plusDays(20);
        String leaseBody = """
            {
              "tenantId": %d,
              "unitId": %d,
              "startDate": "%s",
              "endDate": "%s",
              "monthlyRent": 25000.00,
              "depositAmount": 50000.00,
              "leaseStatus": "ACTIVE"
            }
            """.formatted(tenant1, unitA101, start, end);

        MvcResult leaseRes = mockMvc.perform(post("/api/leases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leaseBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.leaseStatus").value("ACTIVE"))
                .andReturn();
        long leaseId = objectMapper.readTree(leaseRes.getResponse().getContentAsString()).get("leaseId").asLong();

        // Rental unit A101 must automatically become OCCUPIED
        mockMvc.perform(get("/api/units/" + unitA101))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitStatus").value("OCCUPIED"))
                .andExpect(jsonPath("$.hasActiveLease").value(true));

        // TEST 4: Attempt an overlapping active lease on A101 -> must return 409 Conflict
        String overlappingBody = """
            {
              "tenantId": %d,
              "unitId": %d,
              "startDate": "%s",
              "endDate": "%s",
              "monthlyRent": 26000.00,
              "depositAmount": 52000.00,
              "leaseStatus": "ACTIVE"
            }
            """.formatted(tenant2, unitA101, LocalDate.now(), LocalDate.now().plusDays(10));

        mockMvc.perform(post("/api/leases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overlappingBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("overlapping active lease")));

        // TEST 5: Create maintenance request -> starts OPEN
        String maintCreate = """
            {
              "unitId": %d,
              "tenantId": %d,
              "issueCategory": "Plumbing",
              "description": "Kitchen sink faucet is leaking continuously.",
              "priority": "HIGH"
            }
            """.formatted(unitA101, tenant1);

        MvcResult maintRes = mockMvc.perform(post("/api/maintenance-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintCreate))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn();
        long reqId = objectMapper.readTree(maintRes.getResponse().getContentAsString()).get("requestId").asLong();

        // Reject jumping directly from OPEN to RESOLVED
        mockMvc.perform(put("/api/maintenance-requests/" + reqId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "unitId": %d,
                              "tenantId": %d,
                              "issueCategory": "Plumbing",
                              "description": "Kitchen sink faucet is leaking continuously.",
                              "priority": "HIGH",
                              "status": "RESOLVED",
                              "resolutionNotes": "Attempted shortcut"
                            }
                            """.formatted(unitA101, tenant1)))
                .andExpect(status().isConflict());

        // TEST 6: Valid maintenance status workflow OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED
        mockMvc.perform(put("/api/maintenance-requests/" + reqId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "unitId": %d,
                              "tenantId": %d,
                              "issueCategory": "Plumbing",
                              "description": "Kitchen sink faucet is leaking continuously.",
                              "priority": "HIGH",
                              "status": "ASSIGNED"
                            }
                            """.formatted(unitA101, tenant1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        mockMvc.perform(put("/api/maintenance-requests/" + reqId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "unitId": %d,
                              "tenantId": %d,
                              "issueCategory": "Plumbing",
                              "description": "Kitchen sink faucet is leaking continuously.",
                              "priority": "HIGH",
                              "status": "IN_PROGRESS"
                            }
                            """.formatted(unitA101, tenant1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Reject RESOLVED without resolution notes
        mockMvc.perform(put("/api/maintenance-requests/" + reqId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "unitId": %d,
                              "tenantId": %d,
                              "issueCategory": "Plumbing",
                              "description": "Kitchen sink faucet is leaking continuously.",
                              "priority": "HIGH",
                              "status": "RESOLVED"
                            }
                            """.formatted(unitA101, tenant1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Resolution notes")));

        // Complete RESOLVED with resolution notes
        mockMvc.perform(put("/api/maintenance-requests/" + reqId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "unitId": %d,
                              "tenantId": %d,
                              "issueCategory": "Plumbing",
                              "description": "Kitchen sink faucet is leaking continuously.",
                              "priority": "HIGH",
                              "status": "RESOLVED",
                              "resolutionNotes": "Replaced washer and tested for leaks."
                            }
                            """.formatted(unitA101, tenant1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolutionNotes").value("Replaced washer and tested for leaks."));

        // TEST 7: Dashboard statistics match live DB state
        mockMvc.perform(get("/api/dashboard?expiryDays=60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProperties").value(1))
                .andExpect(jsonPath("$.totalUnits").value(2))
                .andExpect(jsonPath("$.occupiedUnits").value(1))
                .andExpect(jsonPath("$.vacantUnits").value(1))
                .andExpect(jsonPath("$.occupancyRate").value(50.0))
                .andExpect(jsonPath("$.activeLeases").value(1))
                .andExpect(jsonPath("$.expiringSoonCount").value(1))
                .andExpect(jsonPath("$.maintenanceSummary.resolved").value(1))
                .andExpect(jsonPath("$.maintenanceSummary.total").value(1));

        // Cancel lease -> unit A101 becomes VACANT again, history preserved
        mockMvc.perform(delete("/api/leases/" + leaseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leaseStatus").value("CANCELLED"));

        mockMvc.perform(get("/api/units/" + unitA101))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitStatus").value("VACANT"))
                .andExpect(jsonPath("$.hasLeaseHistory").value(true))
                .andExpect(jsonPath("$.hasActiveLease").value(false));

        // Delete restrictions: cannot hard-delete tenant or unit with lease history
        mockMvc.perform(delete("/api/tenants/" + tenant1))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("lease history")));

        mockMvc.perform(delete("/api/units/" + unitA101))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("lease history")));

        // Delete unit WITHOUT lease history succeeds with 204
        mockMvc.perform(delete("/api/units/" + unitA102))
                .andExpect(status().isNoContent());

        // Delete tenant WITHOUT lease history succeeds with 204
        mockMvc.perform(delete("/api/tenants/" + tenant2))
                .andExpect(status().isNoContent());
    }

    @Test
    void overlapRuleMatchesExact2027SpecificationExample() throws Exception {
        long propId = createProperty("PROP-202", "Skyline Towers");
        long unitId = createUnit(propId, "A101", 30000.00);
        long t1 = createTenant("TEN-101", "Arjun Mehta", "arjun@example.com");
        long t2 = createTenant("TEN-102", "Priya Kapoor", "priya@example.com");

        // Existing: 01-01-2027 to 31-12-2027
        mockMvc.perform(post("/api/leases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "tenantId": %d,
                              "unitId": %d,
                              "startDate": "2027-01-01",
                              "endDate": "2027-12-31",
                              "monthlyRent": 30000.00,
                              "depositAmount": 60000.00,
                              "leaseStatus": "ACTIVE"
                            }
                            """.formatted(t1, unitId)))
                .andExpect(status().isCreated());

        // Attempted: 01-06-2027 to 30-06-2027 -> MUST BE REJECTED
        mockMvc.perform(post("/api/leases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "tenantId": %d,
                              "unitId": %d,
                              "startDate": "2027-06-01",
                              "endDate": "2027-06-30",
                              "monthlyRent": 30000.00,
                              "depositAmount": 60000.00,
                              "leaseStatus": "ACTIVE"
                            }
                            """.formatted(t2, unitId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.path").value("/api/leases"));

        // Non-overlapping: 01-01-2028 to 31-12-2028 -> MUST SUCCEED
        mockMvc.perform(post("/api/leases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "tenantId": %d,
                              "unitId": %d,
                              "startDate": "2028-01-01",
                              "endDate": "2028-12-31",
                              "monthlyRent": 32000.00,
                              "depositAmount": 64000.00,
                              "leaseStatus": "ACTIVE"
                            }
                            """.formatted(t2, unitId)))
                .andExpect(status().isCreated());
    }

    @Test
    void validationAndErrorHandling_returnsStructuredJsonErrors() throws Exception {
        // Invalid property payload
        mockMvc.perform(post("/api/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.propertyCode").exists())
                .andExpect(jsonPath("$.fieldErrors.propertyName").exists());

        // Invalid email on tenant
        mockMvc.perform(post("/api/tenants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "tenantCode": "TEN-BAD",
                              "fullName": "Bad Email User",
                              "phone": "9876543210",
                              "email": "not-an-email",
                              "currentAddress": "123 Street"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        // Duplicate property code
        createProperty("PROP-DUP", "First Property");
        mockMvc.perform(post("/api/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "propertyCode": "PROP-DUP",
                              "propertyName": "Second Property",
                              "propertyType": "HOUSE",
                              "address": "200 Oak Ave",
                              "city": "Pune",
                              "managerName": "Vikram Singh"
                            }
                            """))
                .andExpect(status().isConflict());

        // 404 Not Found
        mockMvc.perform(get("/api/properties/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/properties/99999"));

        // Invalid lease date range (endDate before startDate)
        long propId = createProperty("PROP-DATE", "Date Check Villa");
        long unitId = createUnit(propId, "V101", 15000.00);
        long tenantId = createTenant("TEN-DATE", "Kiran Rao", "kiran@example.com");

        mockMvc.perform(post("/api/leases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "tenantId": %d,
                              "unitId": %d,
                              "startDate": "2027-06-30",
                              "endDate": "2027-06-01",
                              "monthlyRent": 15000.00,
                              "depositAmount": 30000.00,
                              "leaseStatus": "ACTIVE"
                            }
                            """.formatted(tenantId, unitId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("end date")));
    }

    @Test
    void propertySoftDeactivatesWhenUnitsExistWithoutActiveLeases() throws Exception {
        long propId = createProperty("PROP-SOFT", "Harbor View");
        createUnit(propId, "H101", 20000.00);

        MvcResult res = mockMvc.perform(delete("/api/properties/" + propId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andReturn();

        JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
        assert node.get("unitCount").asInt() == 1;
    }
}
