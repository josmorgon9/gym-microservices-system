package com.gym.analytics_history_service.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.repositories.AccessLogRepository;

@Service
public class AccessLogServiceImpl {

	@Autowired
	AccessLogRepository repository;

	public Page<AccessLog> findAllPaged(Pageable pg) {
		return repository.findAll(pg);
	}

	public List<AccessLog> findLogsByTime(LocalDateTime start, int minutes) {

		LocalDateTime end = start.plusMinutes(minutes);

		return repository.findByTimestampBetweenOrderByTimestampAsc(start, end);
	}

	public AccessLog save(AccessLog log) {
		return repository.save(log);
	}

	public List<AccessLog> findLogsByStatusToday(String status) {
		List<AccessLog> logsToday = repository.findByTimestampBetweenOrderByTimestampAsc(LocalDateTime.now().withHour(7).withMinute(45),
				LocalDateTime.now().withHour(22).withMinute(16));
		List<AccessLog> filteredLogs = new ArrayList<>();
		for (AccessLog log : logsToday) {
			if (log.getStatusAtMoment().equals(status)) {
				filteredLogs.add(log);
			}
		}
		return filteredLogs;
	}

}
