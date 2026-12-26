package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.excpetions.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(EmployeeAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleEmployeeAlreadyExistsException(EmployeeAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleEmployeeNotFoundExceptionException(EmployeeNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EmployeeLeaveNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleEmployeeLeaveNotFoundException(EmployeeLeaveNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BusinessTripNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleBusinessTripNotFoundException(BusinessTripNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TripAssignmentNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleAssignmentDoesNotExistException(TripAssignmentNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidTripDateException.class)
    public ResponseEntity<ProblemDetail> handleInvalidTripDateException(InvalidTripDateException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidLeaveDatesException.class)
    public ResponseEntity<ProblemDetail> handleInvalidLeaveDatesException(InvalidLeaveDatesException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidTripStatusException.class)
    public ResponseEntity<ProblemDetail> handleInvalidTripStatusException(InvalidTripStatusException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(TripAssignmentAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleTripAssignmentAlreadyExistsException(TripAssignmentAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EmployeeNotActiveException.class)
    public ResponseEntity<ProblemDetail> handleEmployeeNotActiveException(EmployeeNotActiveException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(BusinessTripNotCompletedException.class)
    public ResponseEntity<ProblemDetail> handleBusinessTripNotCompletedException(BusinessTripNotCompletedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(PdfGenerationException.class)
    public ResponseEntity<ProblemDetail> handlePdfGenerationException(PdfGenerationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(DecisionNumberAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleDecisionNumberAlreadyExistsException(DecisionNumberAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        return new ResponseEntity<>(problem, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmployeePartOfOngoingTripException.class)
    public ResponseEntity<ProblemDetail> handleEmployeePartOfOngoingTripException(
            EmployeePartOfOngoingTripException ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());

        return new ResponseEntity<>(problem, HttpStatus.CONFLICT);
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Malformed JSON or invalid field value"
        );

        problem.setTitle("Invalid request body");

        if (ex.getCause() instanceof InvalidFormatException cause) {
            Class<?> targetType = cause.getTargetType();

            if (targetType != null && targetType.isEnum()) {
                String allowedValues =
                        Arrays.toString(targetType.getEnumConstants());

                problem.setDetail("Invalid enum value");
                problem.setProperty("allowedValues", allowedValues);
            }
        }

        return ResponseEntity.badRequest().body(problem);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more fields are invalid"
        );

        problem.setTitle("Validation failed");
        problem.setProperty("errors", errors);

        return new ResponseEntity<>(problem, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentialsException(
            BadCredentialsException ex) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Invalid username or password"
        );
    }

    @ExceptionHandler(OvertimeNotFoundException.class)
    public ProblemDetail overtimeNotFound(OvertimeNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(OvertimeEligibilityException.class)
    public ProblemDetail overtimeIneligible(OvertimeEligibilityException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(OvertimeConflictException.class)
    public ProblemDetail duplicateOvertime(OvertimeConflictException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setProperty("code", "OVERTIME_DUPLICATE");
        problem.setProperty("months", ex.getMonths());
        return problem;
    }


    @ExceptionHandler(QuotaException.class)
    public ProblemDetail quotaError(QuotaException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }


}
