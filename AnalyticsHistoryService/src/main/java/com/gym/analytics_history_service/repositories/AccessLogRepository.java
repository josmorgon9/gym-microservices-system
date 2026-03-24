package com.gym.analytics_history_service.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.gym.analytics_history_service.models.AccessLog;

public interface AccessLogRepository extends MongoRepository<AccessLog, String> {

	List<AccessLog> findByTimestampBetweenOrderByTimestampAsc(LocalDateTime start, LocalDateTime end);

	List<AccessLog> findByTimestampBetweenAndStatusAtMomentOrderByTimestampAsc(LocalDateTime start, LocalDateTime end,
			String status);

	Page<AccessLog> findByEventType(String event, Pageable pg);

	List<AccessLog> findByTimestampBetweenAndEventTypeAndStatusAtMomentOrderByTimestampAsc(LocalDateTime start,
			LocalDateTime end, String event, String status);

}
