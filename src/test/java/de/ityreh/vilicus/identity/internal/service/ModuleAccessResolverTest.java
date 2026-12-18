package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;
import de.ityreh.vilicus.identity.internal.domain.ModulePermission;
import de.ityreh.vilicus.identity.internal.repository.ModulePermissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModuleAccessResolverTest {

    @Mock
    private ModulePermissionRepository modulePermissions;
    @InjectMocks
    private ModuleAccessResolver resolver;

    @Test
    void rolePresetAppliesWithoutOverride() {
        when(modulePermissions.findByMemberIdAndModuleKey(1L, ModuleKey.FINANCE)).thenReturn(Optional.empty());
        assertTrue(resolver.canAccess(1L, Role.CHILD, ModuleKey.FINANCE));
    }

    @Test
    void overrideWinsOverPreset() {
        when(modulePermissions.findByMemberIdAndModuleKey(1L, ModuleKey.FINANCE))
                .thenReturn(Optional.of(ModulePermission.builder()
                        .memberId(1L).moduleKey(ModuleKey.FINANCE).enabled(false).build()));
        assertFalse(resolver.canAccess(1L, Role.CHILD, ModuleKey.FINANCE));
    }

    @Test
    void effectiveModulesCoverEveryKey() {
        when(modulePermissions.findByMemberIdAndModuleKey(1L, ModuleKey.FINANCE)).thenReturn(Optional.empty());
        Map<ModuleKey, Boolean> modules = resolver.effectiveModules(1L, Role.ADULT);
        assertEquals(ModuleKey.values().length, modules.size());
        assertTrue(modules.get(ModuleKey.FINANCE));
    }
}
