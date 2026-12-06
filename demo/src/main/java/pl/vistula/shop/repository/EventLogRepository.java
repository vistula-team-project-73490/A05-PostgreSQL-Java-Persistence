package pl.vistula.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.vistula.shop.domain.EventLog;

public interface EventLogRepository extends JpaRepository<EventLog, Long> { }
