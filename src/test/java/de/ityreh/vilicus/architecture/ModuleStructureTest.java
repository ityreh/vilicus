package de.ityreh.vilicus.architecture;

import de.ityreh.vilicus.VilicusApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Enforces the module structure: no module may reach into another module's
 * internals, and the documented modules exist.
 */
class ModuleStructureTest {

    static final ApplicationModules MODULES = ApplicationModules.of(VilicusApplication.class);

    @Test
    void verifiesModuleStructure() {
        MODULES.verify();
    }

    @Test
    void containsTheExpectedModules() {
        assertThat(MODULES.getModuleByName("identity")).isNotNull();
        assertThat(MODULES.getModuleByName("finance")).isNotNull();
        assertThat(MODULES.getModuleByName("shared")).isNotNull();
    }
}
