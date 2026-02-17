package com.dev.usertask.security.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dev.usertask.domain.LoginRequest;
import com.dev.usertask.domain.LoginResponse;
import com.dev.usertask.exception.NotFoundException;
import com.dev.usertask.model.User;
import com.dev.usertask.repository.UserRepository;

@Service
public class AuthService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtService jwtService;

	public LoginResponse login(LoginRequest request) {
		User user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new NotFoundException("Invalid credentials"));

		if (!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new NotFoundException("Invalid credentials");
		}

		String access = jwtService.generateAccessToken(user);
		String refresh = jwtService.generateRefreshToken(user);

		return new LoginResponse(access, refresh);
	}

	public LoginResponse refresh(String refreshToken) {

		String userId = jwtService.validateToken(refreshToken);

		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

		String newAccess = jwtService.generateAccessToken(user);

		return new LoginResponse(newAccess, refreshToken);
	}
}
