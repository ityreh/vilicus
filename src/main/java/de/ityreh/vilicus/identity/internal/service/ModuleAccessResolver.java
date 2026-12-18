package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.api.Role;
import de.ityreh.vilicus.identity.internal.domain.ModulePermission;
import de.ityreh.vilicus.identity.internal.domain.RolePresets;
import de.ityreh.vilicus.identity.internal.repository.ModulePermissionRepository;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

/**
 * Resolves a member's effective module access: explicit override first, role
 * preset second. Single place where that rule lives.
 */
@Service
public class ModuleAccessResolver {

    private final ModulePermissionRepository modulePermissions;

    public ModuleAccessResolver(ModulePermissionRepository modulePermissions) {
        this.modulePermissions = modulePermissions;
    }

    public boolean canAccess(Long memberId, Role role, ModuleKey module) {
        return modulePermissions.findByMemberIdAndModuleKey(memberId, module)
                .map(ModulePermission::isEnabled)
                .orElseGet(() -> RolePresets.defaultAccess(role, module));
    }

    public Map<ModuleKey, Boolean> effectiveModules(Long memberId, Role role) {
        Map<ModuleKey, Boolean> modules = new EnumMap<>(ModuleKey.class);
        for (ModuleKey module : ModuleKey.values()) {
            modules.put(module, canAccess(memberId, role, module));
        }
        return modules;
    }
}
