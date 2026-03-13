package com.gym.history_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.gym.history_service.models.AccessLog;

public interface AccessLogRepository extends MongoRepository<AccessLog, String> {

}
