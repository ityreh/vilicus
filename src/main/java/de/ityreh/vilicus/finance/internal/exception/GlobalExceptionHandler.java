package de.ityreh.vilicus.finance.internal.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Finance-specific exception handling. Generic web/security exceptions are
 * handled by {@code de.ityreh.vilicus.shared.ProblemDetailsExceptionHandler}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFoundException(ResourceNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Resource not found");
        problem.setProperty("code", "RESOURCE_NOT_FOUND");
        return problem;
    }

    @ExceptionHandler(CamtParseException.class)
    public ProblemDetail handleCamtParseException(CamtParseException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "CAMT.052 parsing failed: " + ex.getMessage());
        problem.setTitle("Invalid CAMT file");
        problem.setProperty("code", "CAMT_PARSE_FAILED");
        return problem;
    }
}
