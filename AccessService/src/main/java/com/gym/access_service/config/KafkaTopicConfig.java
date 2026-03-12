package com.gym.access_service.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

	@Bean
	NewTopic gymAccessTopic() {
		Map<String, String> configurations = new HashMap<>();

		// Borrar mensajes antiguos
		configurations.put(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE);

		// Tiempo de retención: 24 horas
		configurations.put(TopicConfig.RETENTION_MS_CONFIG, "86400000");

		// Tamaño máximo del segmento: 1GB antes de crear uno nuevo
		configurations.put(TopicConfig.SEGMENT_BYTES_CONFIG, "1073741824");

		// Tamaño máximo de un solo mensaje: ~1MB
		configurations.put(TopicConfig.MAX_MESSAGE_BYTES_CONFIG, "1000012");

		return TopicBuilder.name("gym-access-events").partitions(1).replicas(1).configs(configurations).build();
	}

}
