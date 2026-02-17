package com.dev.usertask.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dev.usertask.domain.UserRequest;
import com.dev.usertask.domain.UserResponse;
import com.dev.usertask.exception.BusinessException;
import com.dev.usertask.exception.NotFoundException;
import com.dev.usertask.mapper.UserMapper;
import com.dev.usertask.model.Status;
import com.dev.usertask.model.User;
import com.dev.usertask.repository.UserRepository;
import com.dev.usertask.security.SecurityUtils;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private SecurityUtils securityUtils;

	public UserResponse create(UserRequest request) {

		User user = UserMapper.toEntity(request);

		user.setPassword(passwordEncoder.encode(request.password()));

		user.setStatus(Status.DONE);
		user.setCreatedAt(LocalDateTime.now());

		User saved = userRepository.save(user);

		return UserMapper.toDTO(saved);
	}

	public Page<UserResponse> getAll(Pageable pageable) {

		return userRepository.findAll(pageable).map(UserMapper::toDTO);

	}

	public UserResponse getById(String id) {

		User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found!"));
		return UserMapper.toDTO(user);
	}

	public UserResponse update(String id, UserRequest request) {

		User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found!"));

		user.setName(request.name());
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setRole(request.role());
		user.setUpdatedAt(LocalDateTime.now());

		User saved = userRepository.save(user);

		return UserMapper.toDTO(saved);
	}

	public UserResponse delete(String id) {

		User user = userRepository.findById(id).orElseThrow(() -> new BusinessException("User not found!"));

		if (user.getStatus() == Status.DELETED) {
			throw new RuntimeException("User already deleted");
		}

		user.setStatus(Status.DELETED);
		user.setDeletedAt(LocalDateTime.now());

		User saved = userRepository.save(user);

		return UserMapper.toDTO(saved);
	}

	public UserResponse getLoggedUser() {

		String userId = securityUtils.getLoggedUserId();
		User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("User not found!"));

		if (user.getStatus() == Status.DELETED) {
			throw new NotFoundException("User not found");
		}

		return UserMapper.toDTO(user);
	}

}
