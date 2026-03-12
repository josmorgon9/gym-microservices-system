package com.gym.access_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.gym.access_service.dtos.AccessStatusDTO;

@FeignClient(name = "member-service", url = "${app.member-service.url}")
public interface MemberClient {

	@GetMapping("/{id}/access-status")
	AccessStatusDTO getAccessStatus(@PathVariable Long id);
}
