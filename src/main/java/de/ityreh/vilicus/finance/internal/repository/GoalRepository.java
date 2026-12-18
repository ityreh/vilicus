package de.ityreh.vilicus.finance.internal.repository;

import de.ityreh.vilicus.finance.internal.domain.Goal;
import de.ityreh.vilicus.finance.internal.domain.GoalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    List<Goal> findByStatusOrderByName(GoalStatus status);
}
