package com.ronald.fleetops.shared.api;
import com.ronald.fleetops.driver.application.exception.DriverNotFoundException;
import com.ronald.fleetops.vehicle.domain.InvalidVehicleStatusTransitionException;
import com.ronald.fleetops.vehicle.application.exception.DuplicateVehicleVinException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import com.ronald.fleetops.vehicle.application.exception.VehicleNotFoundException;
import java.util.LinkedHashMap;

import com.ronald.fleetops.driver.application.exception.DuplicateDriverLicenseException;
import java.util.Map;
import com.ronald.fleetops.assignment.application.exception.VehicleAssignmentNotFoundException;
import com.ronald.fleetops.assignment.application.exception.InvalidVehicleAssignmentException;
import com.ronald.fleetops.assignment.domain.VehicleAssignmentAlreadyEndedException;
import com.ronald.fleetops.assignment.domain.InvalidAssignmentDateException;
    @RestControllerAdvice
    public class GlobalExceptionHandler {

        @ExceptionHandler(DuplicateVehicleVinException.class)
        public ResponseEntity<com.ronald.fleetops.shared.api.ApiErrorResponse> handleDuplicateVehicleVin(
                DuplicateVehicleVinException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.CONFLICT;

            ApiErrorResponse response = new ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ValidationErrorResponse> handleValidationErrors(
                MethodArgumentNotValidException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.BAD_REQUEST;

            Map<String, String> fieldErrors = new LinkedHashMap<>();

            for (FieldError fieldError :
                    exception.getBindingResult().getFieldErrors()) {

                fieldErrors.put(
                        fieldError.getField(),
                        fieldError.getDefaultMessage()
                );
            }

            ValidationErrorResponse response =
                    new ValidationErrorResponse(
                            status.value(),
                            status.getReasonPhrase(),
                            "Request validation failed",
                            fieldErrors,
                            request.getRequestURI()
                    );

            return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(VehicleNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleVehicleNotFound(
                VehicleNotFoundException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.NOT_FOUND;

            ApiErrorResponse response = new ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }
        @ExceptionHandler(InvalidVehicleStatusTransitionException.class)
        public ResponseEntity<ApiErrorResponse>
        handleInvalidVehicleStatusTransition(
                InvalidVehicleStatusTransitionException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.CONFLICT;

            ApiErrorResponse response = new ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(DuplicateDriverLicenseException.class)
        public ResponseEntity<ApiErrorResponse>
        handleDuplicateDriverLicense(
                DuplicateDriverLicenseException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.CONFLICT;

            ApiErrorResponse response = new ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(DriverNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleDriverNotFound(
                DriverNotFoundException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.NOT_FOUND;

            ApiErrorResponse response = new com.ronald.fleetops.shared.api.ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }
        @ExceptionHandler(VehicleAssignmentNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleVehicleAssignmentNotFound(
                VehicleAssignmentNotFoundException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.NOT_FOUND;

            ApiErrorResponse response = new ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }
        @ExceptionHandler(InvalidVehicleAssignmentException.class)
        public ResponseEntity<ApiErrorResponse> handleInvalidVehicleAssignment(
                InvalidVehicleAssignmentException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.CONFLICT;

            ApiErrorResponse response = new ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(VehicleAssignmentAlreadyEndedException.class)
        public ResponseEntity<ApiErrorResponse> handleAssignmentAlreadyEnded(
                VehicleAssignmentAlreadyEndedException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.CONFLICT;

            ApiErrorResponse response = new ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(InvalidAssignmentDateException.class)
        public ResponseEntity<ApiErrorResponse> handleInvalidAssignmentDate(
                InvalidAssignmentDateException exception,
                HttpServletRequest request
        ) {
            HttpStatus status = HttpStatus.BAD_REQUEST;

            ApiErrorResponse response = new ApiErrorResponse(
                    status.value(),
                    status.getReasonPhrase(),
                    exception.getMessage(),
                    request.getRequestURI()
            );

            return ResponseEntity.status(status).body(response);
        }
    }