package com.ronald.fleetops.assignment.domain;

public class InvalidAssignmentDateException
        extends IllegalArgumentException {

    public InvalidAssignmentDateException(String message) {
        super(message);
    }
}