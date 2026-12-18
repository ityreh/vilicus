package de.ityreh.vilicus.identity.internal.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Identity-specific exceptions; generic ones are handled by {@code shared}. */
@RestControllerAdvice
public class IdentityExceptionHandler {

    @ExceptionHandler(SetupAlreadyCompletedException.class)
    public ProblemDetail handleSetupCompleted(SetupAlreadyCompletedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Already set up");
        problem.setProperty("code", "SETUP_ALREADY_COMPLETED");
        return problem;
    }

    @ExceptionHandler(AccountLockedException.class)
    public ProblemDetail handleAccountLocked(AccountLockedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.LOCKED, ex.getMessage());
        problem.setTitle("Account locked");
        problem.setProperty("code", "AUTH_ACCOUNT_LOCKED");
        problem.setProperty("lockedUntil", ex.getLockedUntil().toString());
        return problem;
    }

    @ExceptionHandler(InviteInvalidException.class)
    public ProblemDetail handleInviteInvalid(InviteInvalidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.GONE, ex.getMessage());
        problem.setTitle("Invite no longer valid");
        problem.setProperty("code", "INVITE_INVALID");
        return problem;
    }

    @ExceptionHandler(ResetTokenInvalidException.class)
    public ProblemDetail handleResetInvalid(ResetTokenInvalidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.GONE, ex.getMessage());
        problem.setTitle("Reset link no longer valid");
        problem.setProperty("code", "RESET_TOKEN_INVALID");
        return problem;
    }
}
