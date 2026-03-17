package com.gym.analytics_history_service.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.repositories.AccessLogRepository;

@Service
public class AccessLogServiceImpl {

	@Autowired
	AccessLogRepository repository;

	public List<AccessLog> findAll() {
		List<AccessLog> logs = repository.findAll();
		return logs;
	}

}
