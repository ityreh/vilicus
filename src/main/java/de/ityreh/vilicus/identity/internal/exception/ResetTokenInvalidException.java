package de.ityreh.vilicus.identity.internal.exception;

/** The password reset token is unknown, expired or already used. */
public class ResetTokenInvalidException extends RuntimeException {

    public ResetTokenInvalidException() {
        super("The reset link is invalid, expired or already used");
    }
}
