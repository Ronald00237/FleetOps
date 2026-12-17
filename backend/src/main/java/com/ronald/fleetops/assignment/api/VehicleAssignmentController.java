package com.ronald.fleetops.assignment.api;

import com.ronald.fleetops.assignment.application.service.VehicleAssignmentService;
import com.ronald.fleetops.assignment.domain.VehicleAssignment;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/assignments")
public class VehicleAssignmentController {

    private final VehicleAssignmentService assignmentService;

    public VehicleAssignmentController(
            VehicleAssignmentService assignmentService
    ) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    public ResponseEntity<VehicleAssignmentResponse> startAssignment(
            @Valid @RequestBody CreateAssignmentRequest request
    ) {
        VehicleAssignment assignment =
                assignmentService.startAssignment(
                        request.vehicleId(),
                        request.driverId(),
                        request.startedAt()
                );

        return ResponseEntity.status(201)
                .body(VehicleAssignmentResponse.from(assignment));
    }

    @PatchMapping("/{id}/end")
    public ResponseEntity<VehicleAssignmentResponse> endAssignment(
            @PathVariable UUID id,
            @Valid @RequestBody EndAssignmentRequest request
    ) {
        VehicleAssignment assignment =
                assignmentService.endAssignment(
                        id,
                        request.endedAt()
                );

        return ResponseEntity.ok(
                VehicleAssignmentResponse.from(assignment)
        );
    }

    @GetMapping
    public ResponseEntity<List<VehicleAssignmentResponse>> getAssignmentHistory() {

        List<VehicleAssignment> assignments =
                assignmentService.getAssignmentHistory();

        List<VehicleAssignmentResponse> responses =
                new ArrayList<>();

        for (VehicleAssignment assignment : assignments) {
            responses.add(
                    VehicleAssignmentResponse.from(assignment)
            );
        }

        return ResponseEntity.ok(responses);
    }
}