package com.ronald.fleetops.assignment.domain;

public class VehicleAssignmentAlreadyEndedException
        extends IllegalStateException {

    public VehicleAssignmentAlreadyEndedException(String message) {
        super(message);
    }
}