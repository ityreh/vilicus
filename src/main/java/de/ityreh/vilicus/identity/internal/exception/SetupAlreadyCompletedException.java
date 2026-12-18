package de.ityreh.vilicus.identity.internal.exception;

/** Setup was attempted although a household already exists. */
public class SetupAlreadyCompletedException extends RuntimeException {

    public SetupAlreadyCompletedException() {
        super("The household is already set up");
    }
}
