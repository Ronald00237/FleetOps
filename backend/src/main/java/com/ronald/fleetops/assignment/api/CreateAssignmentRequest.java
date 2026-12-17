package com.ronald.fleetops.assignment.api;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record CreateAssignmentRequest(

        @NotNull
        UUID vehicleId,

        @NotNull
        UUID driverId,

        @NotNull
        Instant startedAt

) {
}