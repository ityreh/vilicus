package de.ityreh.vilicus.identity.api;

/**
 * The single entry point for access checks. Modules call this in their service
 * layer; resource-level permissions stay with the owning module.
 */
public interface AccessControl {

    MemberId currentMember();

    Role currentRole();

    boolean canAccessModule(ModuleKey module);

    /** @throws org.springframework.security.access.AccessDeniedException if not allowed */
    void requireModule(ModuleKey module);

    /** @throws org.springframework.security.access.AccessDeniedException if not an admin */
    void requireAdmin();
}
