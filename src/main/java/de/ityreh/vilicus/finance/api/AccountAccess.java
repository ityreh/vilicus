package de.ityreh.vilicus.finance.api;

import java.util.List;

/**
 * The finance module's published access seam. Other modules use this instead
 * of reaching into finance tables; finance itself enforces it in its services.
 */
public interface AccountAccess {

    /** @throws org.springframework.security.access.AccessDeniedException if not allowed */
    void require(AccountId account, AccountAction action);

    /** The accounts the current member may see, for scoping lists. */
    List<AccountId> visibleAccounts();
}
