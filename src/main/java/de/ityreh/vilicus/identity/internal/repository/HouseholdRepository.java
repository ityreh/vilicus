package de.ityreh.vilicus.identity.internal.repository;

import de.ityreh.vilicus.identity.internal.domain.Household;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HouseholdRepository extends JpaRepository<Household, Long> {

    Optional<Household> findFirstByOrderByIdAsc();
}
