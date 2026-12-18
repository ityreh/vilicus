package de.ityreh.vilicus.identity.api;

/**
 * Published when a member has been created (setup or invite acceptance) and
 * can own data in other modules. Other modules react by projecting the member
 * into their own model.
 */
public record MemberActivated(long memberId, String email) {
}
