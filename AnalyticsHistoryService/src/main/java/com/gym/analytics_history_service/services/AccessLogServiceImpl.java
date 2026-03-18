package com.gym.analytics_history_service.services;

import java.time.LocalDate;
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

	public List<AccessLog> findLogsByHour(LocalDate date, int hour) {
		List<AccessLog> logs = repository.findAll();

		List<AccessLog> filteredLogs = new ArrayList<>();

		for (AccessLog log : logs) {

			LocalDate fechaLog = log.getTimestamp().toLocalDate();
			int horaLog = log.getTimestamp().getHour();

			if (fechaLog.equals(date) && horaLog == hour) {
				filteredLogs.add(log);
			}
		}

		return filteredLogs;
	}

	public AccessLog save(AccessLog log) {
		return repository.save(log);
	}

}
