package de.ityreh.vilicus.identity.internal.repository;

import de.ityreh.vilicus.identity.internal.domain.Invite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InviteRepository extends JpaRepository<Invite, Long> {

    Optional<Invite> findByTokenHash(String tokenHash);
}
