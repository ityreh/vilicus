package de.ityreh.vilicus.identity.internal.repository;

import de.ityreh.vilicus.identity.api.ModuleKey;
import de.ityreh.vilicus.identity.internal.domain.ModulePermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ModulePermissionRepository extends JpaRepository<ModulePermission, Long> {

    List<ModulePermission> findByMemberId(Long memberId);

    Optional<ModulePermission> findByMemberIdAndModuleKey(Long memberId, ModuleKey moduleKey);
}
