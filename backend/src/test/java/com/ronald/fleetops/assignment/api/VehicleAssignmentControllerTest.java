package com.ronald.fleetops.assignment.api;

import com.ronald.fleetops.assignment.application.service.VehicleAssignmentService;
import com.ronald.fleetops.assignment.domain.VehicleAssignment;
import com.ronald.fleetops.assignment.infrastructure.persistence.jpa.SpringDataVehicleAssignmentJpaRepository;
import org.springframework.test.web.servlet.ResultActions;

import com.ronald.fleetops.vehicle.application.service.VehicleService;
import com.ronald.fleetops.vehicle.domain.Vehicle;
import com.ronald.fleetops.vehicle.domain.VehicleType;
import com.ronald.fleetops.vehicle.domain.FuelType;
import com.ronald.fleetops.vehicle.domain.VehicleStatus;
import com.ronald.fleetops.vehicle.infrastructure.persistence.jpa.SpringDataVehicleJpaRepository;

import com.ronald.fleetops.driver.application.service.DriverService;
import com.ronald.fleetops.driver.domain.Driver;
import com.ronald.fleetops.driver.infrastructure.persistence.jpa.SpringDataDriverJpaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class VehicleAssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private DriverService driverService;

    @Autowired
    private VehicleAssignmentService assignmentService;

    @Autowired
    private SpringDataVehicleAssignmentJpaRepository assignmentJpaRepository;

    @Autowired
    private SpringDataVehicleJpaRepository vehicleJpaRepository;

    @Autowired
    private SpringDataDriverJpaRepository driverJpaRepository;

    @BeforeEach
    public void cleanDatabase() {
        assignmentJpaRepository.deleteAll();
        vehicleJpaRepository.deleteAll();
        driverJpaRepository.deleteAll();
    }

    @Test
    public void shouldReturnEmptyAssignmentHistory()
            throws Exception {

        mockMvc.perform(
                        get("/api/v1/assignments")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    public void shouldCreateAssignment()
            throws Exception {

        Vehicle vehicle = new Vehicle(
                "ASSIGN-VIN-001",
                "ASSIGN-PLATE-001",
                "Toyota",
                "Corolla",
                2020,
                50000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle);

        Driver driver = driverService.registerDriver(
                new Driver(
                        "Ronald",
                        "Taylor",
                        "ASSIGN-LICENSE-001"
                )
        );

        String json = """
                {
                    "vehicleId": "%s",
                    "driverId": "%s",
                    "startedAt": "2026-12-17T10:00:00Z"
                }
                """.formatted(
                vehicle.getId(),
                driver.getId()
        );

        mockMvc.perform(
                        post("/api/v1/assignments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.vehicleId")
                        .value(vehicle.getId().toString()))
                .andExpect(jsonPath("$.driverId")
                        .value(driver.getId().toString()))
                .andExpect(jsonPath("$.startedAt")
                        .value("2026-12-17T10:00:00Z"))
                .andExpect(jsonPath("$.endedAt").doesNotExist());

        assertEquals(1L, assignmentJpaRepository.count());

        mockMvc.perform(
                        get("/api/v1/vehicles/{id}", vehicle.getId())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value(VehicleStatus.ASSIGNED.name()));
    }

    @Test
    public void shouldEndAssignment()
            throws Exception {

        Vehicle vehicle = new Vehicle(
                "END-VIN-001",
                "END-PLATE-001",
                "Toyota",
                "Corolla",
                2020,
                50000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle);

        Driver driver = driverService.registerDriver(
                new Driver(
                        "Alex",
                        "Martin",
                        "END-LICENSE-001"
                )
        );

        VehicleAssignment assignment =
                assignmentService.startAssignment(
                        vehicle.getId(),
                        driver.getId(),
                        Instant.parse("2026-12-17T10:00:00Z")
                );

        String json = """
                {
                    "endedAt": "2026-12-17T17:00:00Z"
                }
                """;

        mockMvc.perform(
                        patch(
                                "/api/v1/assignments/{id}/end",
                                assignment.getId()
                        )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(assignment.getId().toString()))
                .andExpect(jsonPath("$.vehicleId")
                        .value(vehicle.getId().toString()))
                .andExpect(jsonPath("$.driverId")
                        .value(driver.getId().toString()))
                .andExpect(jsonPath("$.startedAt")
                        .value("2026-12-17T10:00:00Z"))
                .andExpect(jsonPath("$.endedAt")
                        .value("2026-12-17T17:00:00Z"));

        VehicleAssignment savedAssignment =
                assignmentService.getAssignmentHistory().get(0);

        assertEquals(
                Instant.parse("2026-12-17T17:00:00Z"),
                savedAssignment.getEndedAt().orElseThrow()
        );

        mockMvc.perform(
                        get("/api/v1/vehicles/{id}", vehicle.getId())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value(VehicleStatus.AVAILABLE.name()));
    }

    @Test
    public void shouldReturnAssignmentHistory()
            throws Exception {

        Vehicle vehicle = new Vehicle(
                "HISTORY-VIN-001",
                "HISTORY-PLATE-001",
                "Honda",
                "Civic",
                2022,
                30000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle);

        Driver driver = driverService.registerDriver(
                new Driver(
                        "Paul",
                        "Martin",
                        "HISTORY-LICENSE-001"
                )
        );

        VehicleAssignment assignment =
                assignmentService.startAssignment(
                        vehicle.getId(),
                        driver.getId(),
                        Instant.parse("2026-12-17T10:00:00Z")
                );

        mockMvc.perform(
                        get("/api/v1/assignments")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id")
                        .value(assignment.getId().toString()))
                .andExpect(jsonPath("$[0].vehicleId")
                        .value(vehicle.getId().toString()))
                .andExpect(jsonPath("$[0].driverId")
                        .value(driver.getId().toString()))
                .andExpect(jsonPath("$[0].startedAt")
                        .value("2026-12-17T10:00:00Z"))
                .andExpect(jsonPath("$[0].endedAt")
                        .doesNotExist());
    }

    @Test
    public void shouldReturnNotFoundWhenVehicleDoesNotExist()
            throws Exception {

        Driver driver = driverService.registerDriver(
                new Driver(
                        "Paul",
                        "Martin",
                        "NOTFOUND-LICENSE-001"
                )
        );

        UUID unknownVehicleId = UUID.randomUUID();

        String json = """
            {
                "vehicleId": "%s",
                "driverId": "%s",
                "startedAt": "2026-12-17T10:00:00Z"
            }
            """.formatted(
                unknownVehicleId,
                driver.getId()
        );

        ResultActions result = mockMvc.perform(
                        post("/api/v1/assignments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(
                        "Vehicle not found with id " + unknownVehicleId))
                .andExpect(jsonPath("$.path")
                        .value("/api/v1/assignments"));

        assertErrorResponse(result);
    }

    @Test
    public void shouldReturnNotFoundWhenDriverDoesNotExist()
            throws Exception {

        Vehicle vehicle = new Vehicle(
                "UNKNOWN-DRIVER-VIN-001",
                "UNKNOWN-DRIVER-PLATE-001",
                "Toyota",
                "Corolla",
                2020,
                50000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle);

        UUID unknownDriverId = UUID.randomUUID();

        String json = """
                {
                    "vehicleId": "%s",
                    "driverId": "%s",
                    "startedAt": "2026-12-17T10:00:00Z"
                }
                """.formatted(
                vehicle.getId(),
                unknownDriverId
        );

        ResultActions result = mockMvc.perform(
                        post("/api/v1/assignments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(
                        "Driver not found with id " + unknownDriverId))
                .andExpect(jsonPath("$.path")
                        .value("/api/v1/assignments"));

        assertErrorResponse(result);
    }

    @Test
    public void shouldReturnNotFoundWhenAssignmentDoesNotExist()
            throws Exception {

        UUID unknownAssignmentId = UUID.randomUUID();

        String json = """
                {
                    "endedAt": "2026-12-17T17:00:00Z"
                }
                """;

        ResultActions result = mockMvc.perform(
                        patch(
                                "/api/v1/assignments/{id}/end",
                                unknownAssignmentId
                        )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value(
                        "/api/v1/assignments/"
                                + unknownAssignmentId + "/end"));

        assertErrorResponse(result);
    }

    @Test
    public void shouldReturnConflictWhenVehicleAlreadyAssigned()
            throws Exception {

        Vehicle vehicle = new Vehicle(
                "CONFLICT-VIN-001",
                "CONFLICT-PLATE-001",
                "Toyota",
                "Corolla",
                2020,
                50000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle);

        Driver driver1 = driverService.registerDriver(
                new Driver(
                        "Alex",
                        "Martin",
                        "CONFLICT-LICENSE-001"
                )
        );

        Driver driver2 = driverService.registerDriver(
                new Driver(
                        "Paul",
                        "Robert",
                        "CONFLICT-LICENSE-002"
                )
        );

        assignmentService.startAssignment(
                vehicle.getId(),
                driver1.getId(),
                Instant.parse("2026-12-17T10:00:00Z")
        );

        String json = """
                {
                    "vehicleId": "%s",
                    "driverId": "%s",
                    "startedAt": "2026-12-17T11:00:00Z"
                }
                """.formatted(
                vehicle.getId(),
                driver2.getId()
        );

        ResultActions result = mockMvc.perform(
                        post("/api/v1/assignments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(
                        "Vehicle already has an active assignment"))
                .andExpect(jsonPath("$.path")
                        .value("/api/v1/assignments"));

        assertErrorResponse(result);

        assertEquals(1L, assignmentJpaRepository.count());
    }

    @Test
    public void shouldReturnConflictWhenDriverAlreadyAssigned()
            throws Exception {

        Vehicle vehicle1 = new Vehicle(
                "DRIVER-CONFLICT-VIN-001",
                "DRIVER-CONFLICT-PLATE-001",
                "Toyota",
                "Corolla",
                2020,
                50000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        Vehicle vehicle2 = new Vehicle(
                "DRIVER-CONFLICT-VIN-002",
                "DRIVER-CONFLICT-PLATE-002",
                "Honda",
                "Civic",
                2022,
                30000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle1);
        vehicleService.registerVehicle(vehicle2);

        Driver driver = driverService.registerDriver(
                new Driver(
                        "Alex",
                        "Martin",
                        "DRIVER-CONFLICT-LICENSE-001"
                )
        );

        assignmentService.startAssignment(
                vehicle1.getId(),
                driver.getId(),
                Instant.parse("2026-12-17T10:00:00Z")
        );

        String json = """
                {
                    "vehicleId": "%s",
                    "driverId": "%s",
                    "startedAt": "2026-12-17T11:00:00Z"
                }
                """.formatted(
                vehicle2.getId(),
                driver.getId()
        );

        ResultActions result = mockMvc.perform(
                        post("/api/v1/assignments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(
                        "Driver already has an active assignment"))
                .andExpect(jsonPath("$.path")
                        .value("/api/v1/assignments"));

        assertErrorResponse(result);

        assertEquals(1L, assignmentJpaRepository.count());
    }

    @Test
    public void shouldReturnConflictWhenDriverIsInactive()
            throws Exception {

        Vehicle vehicle = new Vehicle(
                "INACTIVE-VIN-001",
                "INACTIVE-PLATE-001",
                "Toyota",
                "Corolla",
                2020,
                50000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle);

        Driver driver = driverService.registerDriver(
                new Driver(
                        "Alex",
                        "Martin",
                        "INACTIVE-LICENSE-001"
                )
        );

        driverService.deactivateDriver(driver.getId());

        String json = """
                {
                    "vehicleId": "%s",
                    "driverId": "%s",
                    "startedAt": "2026-12-17T10:00:00Z"
                }
                """.formatted(
                vehicle.getId(),
                driver.getId()
        );

        ResultActions result = mockMvc.perform(
                        post("/api/v1/assignments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(
                        "Inactive drivers cannot be assigned to vehicles"))
                .andExpect(jsonPath("$.path")
                        .value("/api/v1/assignments"));

        assertErrorResponse(result);

        assertEquals(0L, assignmentJpaRepository.count());
    }

    @Test
    public void shouldReturnConflictWhenAssignmentAlreadyEnded()
            throws Exception {

        Vehicle vehicle = new Vehicle(
                "ALREADY-ENDED-VIN-001",
                "ALREADY-ENDED-PLATE-001",
                "Toyota",
                "Corolla",
                2020,
                50000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle);

        Driver driver = driverService.registerDriver(
                new Driver(
                        "Alex",
                        "Martin",
                        "ALREADY-ENDED-LICENSE-001"
                )
        );

        VehicleAssignment assignment =
                assignmentService.startAssignment(
                        vehicle.getId(),
                        driver.getId(),
                        Instant.parse("2026-12-17T10:00:00Z")
                );

        assignmentService.endAssignment(
                assignment.getId(),
                Instant.parse("2026-12-17T17:00:00Z")
        );

        String json = """
                {
                    "endedAt": "2026-12-17T18:00:00Z"
                }
                """;

        ResultActions result = mockMvc.perform(
                        patch(
                                "/api/v1/assignments/{id}/end",
                                assignment.getId()
                        )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(
                        "Assignment has already ended"))
                .andExpect(jsonPath("$.path").value(
                        "/api/v1/assignments/"
                                + assignment.getId() + "/end"));

        assertErrorResponse(result);
    }

    @Test
    public void shouldReturnBadRequestWhenEndDateIsInvalid()
            throws Exception {

        Vehicle vehicle = new Vehicle(
                "INVALID-DATE-VIN-001",
                "INVALID-DATE-PLATE-001",
                "Toyota",
                "Corolla",
                2020,
                50000L,
                VehicleType.SEDAN,
                FuelType.GASOLINE
        );

        vehicleService.registerVehicle(vehicle);

        Driver driver = driverService.registerDriver(
                new Driver(
                        "Alex",
                        "Martin",
                        "INVALID-DATE-LICENSE-001"
                )
        );

        VehicleAssignment assignment =
                assignmentService.startAssignment(
                        vehicle.getId(),
                        driver.getId(),
                        Instant.parse("2026-12-17T10:00:00Z")
                );

        String json = """
                {
                    "endedAt": "2026-12-17T09:00:00Z"
                }
                """;

        ResultActions result = mockMvc.perform(
                        patch(
                                "/api/v1/assignments/{id}/end",
                                assignment.getId()
                        )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(
                        "End date must be after start date"))
                .andExpect(jsonPath("$.path").value(
                        "/api/v1/assignments/"
                                + assignment.getId() + "/end"));

        assertErrorResponse(result);
    }

    @Test
    public void shouldReturnBadRequestWhenRequestIsIncomplete()
            throws Exception {

        String json = """
                {}
                """;

        ResultActions result = mockMvc.perform(
                        post("/api/v1/assignments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.fieldErrors.vehicleId").exists())
                .andExpect(jsonPath("$.fieldErrors.driverId").exists())
                .andExpect(jsonPath("$.fieldErrors.startedAt").exists());

        assertErrorResponse(result);
    }

    private void assertErrorResponse(ResultActions result)
            throws Exception {

        result
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.trace").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.stackTrace").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.exception").doesNotHaveJsonPath());

        String responseBody = result.andReturn()
                .getResponse()
                .getContentAsString();

        String timestamp = com.jayway.jsonpath.JsonPath.read(
                responseBody, "$.timestamp");

        Instant.parse(timestamp);
    }
}
