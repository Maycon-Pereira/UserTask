package com.dev.usertask.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

		@NotBlank(message = "Email is required") @Email(message = "Invalid email") String email,
		@Size(min = 8, message = "Password mus have at least 8 characters") String password) {

}
