package de.ityreh.vilicus.identity.internal.domain;

/** Thin, closed set of audited identity actions. */
public enum AuditAction {
    SETUP_COMPLETED,
    INVITE_CREATED,
    INVITE_ACCEPTED,
    MEMBER_UPDATED,
    MEMBER_MODULE_TOGGLED,
    PASSWORD_RESET_ISSUED,
    PASSWORD_RESET_COMPLETED
}
