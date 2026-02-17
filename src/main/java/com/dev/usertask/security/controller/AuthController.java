package com.dev.usertask.security.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dev.usertask.domain.LoginRequest;
import com.dev.usertask.domain.LoginResponse;
import com.dev.usertask.domain.UserRequest;
import com.dev.usertask.domain.UserResponse;
import com.dev.usertask.security.service.AuthService;
import com.dev.usertask.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("auth")
public class AuthController {

	@Autowired
	private UserService service;
	@Autowired
	private AuthService authService;

	@PostMapping("/register")
	public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest request) {
		UserResponse response = service.create(request);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}

	@PostMapping("/refresh")
	public ResponseEntity<LoginResponse> refresh(@RequestBody String refreshToken) {
		return ResponseEntity.ok(authService.refresh(refreshToken));
	}

}
