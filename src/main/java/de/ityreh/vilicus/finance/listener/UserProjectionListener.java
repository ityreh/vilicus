package de.ityreh.vilicus.finance.listener;

import de.ityreh.vilicus.finance.entity.User;
import de.ityreh.vilicus.finance.repository.UserRepository;
import de.ityreh.vilicus.identity.api.MemberActivated;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Keeps finance's local {@link User} projection in sync with identity members.
 * Finance owns its users table and never reads identity's tables; it reacts to
 * the published event instead.
 */
@Component
public class UserProjectionListener {

    /** Finance no longer authenticates anyone - identity owns credentials. */
    static final String MANAGED_BY_IDENTITY = "{managed-by-identity}";

    private final UserRepository users;

    public UserProjectionListener(UserRepository users) {
        this.users = users;
    }

    @EventListener
    public void onMemberActivated(MemberActivated event) {
        if (users.findByEmail(event.email()).isPresent()) {
            return;
        }
        users.save(User.builder()
                .email(event.email())
                .passwordHash(MANAGED_BY_IDENTITY)
                .build());
    }
}
