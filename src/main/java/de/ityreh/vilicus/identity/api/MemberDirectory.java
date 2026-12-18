package de.ityreh.vilicus.identity.api;

/**
 * Read-only lookup of household members for other modules. Modules reference
 * members by ID and validate them through this interface instead of touching
 * identity tables.
 */
public interface MemberDirectory {

    boolean exists(MemberId memberId);
}
