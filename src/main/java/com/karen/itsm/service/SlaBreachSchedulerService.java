package com.karen.itsm.service;

import com.karen.itsm.entity.AuditLog;
import com.karen.itsm.entity.Incident;
import com.karen.itsm.enums.IncidentStatus;
import com.karen.itsm.repository.AuditLogRepository;
import com.karen.itsm.repository.IncidentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SlaBreachSchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(SlaBreachSchedulerService.class);

    // Incidents in these statuses are considered finished - no point
    // flagging them as breached even if their deadline has passed.
    private static final List<IncidentStatus> EXCLUDED_STATUSES =
            List.of(IncidentStatus.RESOLVED, IncidentStatus.CLOSED);

    private final IncidentRepository incidentRepository;
    private final AuditLogRepository auditLogRepository;

    public SlaBreachSchedulerService(IncidentRepository incidentRepository,
                                     AuditLogRepository auditLogRepository) {
        this.incidentRepository = incidentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    // Runs independently every 60 seconds, regardless of whether anyone
    // is calling the API. This replaces the old approach where breaches
    // were only caught incidentally whenever someone hit GET /incidents.
    //
    // fixedRate = 60000 means "start a new run every 60000ms (60s),
    // measured from the start of the previous run" - not 60s of idle
    // time after the previous run finishes. For this workload (a simple
    // DB scan) that distinction doesn't matter much, but it's worth
    // knowing fixedRate vs fixedDelay are different if asked.
    @Scheduled(fixedRate = 60000)
    public void checkForBreaches() {

        List<Incident> overdue = incidentRepository
                .findBySlaBreachedFalseAndStatusNotInAndSlaDeadlineBefore(
                        EXCLUDED_STATUSES, LocalDateTime.now());

        for (Incident incident : overdue) {
            incident.setSlaBreached(true);
            incidentRepository.save(incident);
            logBreach(incident);
        }

        if (!overdue.isEmpty()) {
            logger.warn("SLA breach scheduler flagged {} incident(s) as breached", overdue.size());
        }
    }

    private void logBreach(Incident incident) {
        AuditLog log = new AuditLog();
        log.setAction("SLA_BREACHED");
        log.setIncidentId(incident.getId());
        log.setPerformedBy("SYSTEM_SCHEDULER");
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
    }
}