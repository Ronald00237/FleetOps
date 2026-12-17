package com.ronald.fleetops.assignment.api;

import com.ronald.fleetops.assignment.domain.VehicleAssignment;
import java.time.Instant;
import java.util.UUID;

public record VehicleAssignmentResponse(
        UUID id,
        UUID vehicleId,
        UUID driverId,
        Instant startedAt,
        Instant endedAt
) {

    public static VehicleAssignmentResponse from(
            VehicleAssignment assignment
    ) {
        return new VehicleAssignmentResponse(
                assignment.getId(),
                assignment.getVehicleId(),
                assignment.getDriverId(),
                assignment.getStartedAt(),
                assignment.getEndedAt().orElse(null)
        );
    }
}