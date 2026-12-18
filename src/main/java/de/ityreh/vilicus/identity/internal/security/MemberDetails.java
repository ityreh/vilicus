package de.ityreh.vilicus.identity.internal.security;

import de.ityreh.vilicus.identity.api.Role;
import de.ityreh.vilicus.identity.internal.domain.Member;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Spring Security view of a {@link Member}. */
public class MemberDetails implements UserDetails {

    private final Long memberId;
    private final String email;
    private final String passwordHash;
    private final String displayName;
    private final Role role;
    private final boolean enabled;

    public MemberDetails(Member member) {
        this.memberId = member.getId();
        this.email = member.getEmail();
        this.passwordHash = member.getPasswordHash();
        this.displayName = member.getDisplayName();
        this.role = member.getRole();
        this.enabled = member.isEnabled();
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Role getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
