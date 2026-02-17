package com.dev.usertask.domain;

import com.dev.usertask.model.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRequest(

		@NotBlank(message = "Name is required") String name,
		@NotBlank(message = "Email is required") @Email(message = "Invalid email") String email,
		@Size(min = 8, message = "Password mus have at least 8 characters") String password,
		@NotNull(message = "Role is required") Role role) {
}
