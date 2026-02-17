package com.dev.usertask.mapper;

import com.dev.usertask.domain.UserRequest;
import com.dev.usertask.domain.UserResponse;
import com.dev.usertask.model.User;

public class UserMapper {

	public static User toEntity(UserRequest request) {
		if (request == null)
			return null;
		User u = new User();
		u.setName(request.name());
		u.setEmail(request.email());
		u.setPassword(request.password());
		u.setRole(request.role());
		return u;
	}

	public static UserResponse toDTO(User user) {
		if (user == null)
			return null;
		return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getStatus(), user.getCreatedAt(),
				user.getUpdatedAt(), user.getDeletedAt());
	}

}
