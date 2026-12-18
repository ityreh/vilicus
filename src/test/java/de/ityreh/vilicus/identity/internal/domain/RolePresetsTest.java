package de.ityreh.vilicus.identity.internal.domain;

import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RolePresetsTest {

    @Test
    void adultsAndAdminsGetEveryModule() {
        for (ModuleKey module : ModuleKey.values()) {
            assertTrue(RolePresets.defaultAccess(Role.ADMIN, module));
            assertTrue(RolePresets.defaultAccess(Role.ADULT, module));
        }
    }

    @Test
    void childrenStartWithFinanceOnly() {
        assertTrue(RolePresets.defaultAccess(Role.CHILD, ModuleKey.FINANCE));
        // more module keys will land here as modules arrive
    }
}
