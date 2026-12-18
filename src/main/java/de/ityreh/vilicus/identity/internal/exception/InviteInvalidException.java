package de.ityreh.vilicus.identity.internal.exception;

/** The invite token is unknown, expired or already accepted. */
public class InviteInvalidException extends RuntimeException {

    public InviteInvalidException() {
        super("The invite is invalid, expired or already used");
    }
}
