package de.ityreh.vilicus.identity.internal.domain;

import de.ityreh.vilicus.identity.api.ModuleKey;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Explicit per-member override of a module toggle. */
@Entity
@Table(name = "identity_module_permission",
        uniqueConstraints = @UniqueConstraint(name = "uc_identity_module_permission",
                columnNames = {"member_id", "module_key"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModulePermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(name = "module_key", nullable = false, length = 40)
    private ModuleKey moduleKey;

    @Column(nullable = false)
    private boolean enabled;
}
