package com.karen.itsm.repository;
import java.time.LocalDateTime;
import java.util.List;
import com.karen.itsm.entity.Incident;
import com.karen.itsm.enums.IncidentPriority;
import com.karen.itsm.enums.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByStatus(IncidentStatus status);

    List<Incident> findByPriority(IncidentPriority priority);

    List<Incident> findByAssignedToId(Long userId);
    List<Incident> findBySlaBreachedFalseAndStatusNotInAndSlaDeadlineBefore(
            List<IncidentStatus> excludedStatuses, LocalDateTime deadline);
}