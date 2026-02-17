package com.dev.usertask.domain;

import java.time.LocalDateTime;

import com.dev.usertask.model.Role;
import com.dev.usertask.model.Status;
import com.dev.usertask.model.User;

public record UserResponse(

		String id, String name, String email, Role role, Status status, LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime deletedAt) {

	public UserResponse(User user) {
		this(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getStatus(), user.getCreatedAt(), user.getUpdatedAt(), user.getDeletedAt());
	}

}
