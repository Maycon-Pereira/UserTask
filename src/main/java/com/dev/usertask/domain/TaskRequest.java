package com.dev.usertask.domain;

import jakarta.validation.constraints.NotBlank;

public record TaskRequest(
		
		@NotBlank(message = "Title is required")
		String title,
		@NotBlank(message = "Description is required")
		String description,
		@NotBlank(message = "User id is required")
		String userId) {
	
}