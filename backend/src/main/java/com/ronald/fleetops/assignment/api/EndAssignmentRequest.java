package com.ronald.fleetops.assignment.api;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record EndAssignmentRequest(

        @NotNull
        Instant endedAt

) {
}