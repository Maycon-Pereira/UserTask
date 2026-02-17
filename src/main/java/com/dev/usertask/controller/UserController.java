package com.dev.usertask.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dev.usertask.domain.UserRequest;
import com.dev.usertask.domain.UserResponse;
import com.dev.usertask.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("user")
public class UserController {

	@Autowired
	private UserService service;

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping
	public ResponseEntity<Page<UserResponse>> getAll(
			@PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
		Page<UserResponse> page = service.getAll(pageable);
		return ResponseEntity.ok(page);
	}

	@PreAuthorize("hasRole('ADMIN') or @securityUtils.getLoggedUserId() == #id")
	@GetMapping("/{id}")
	public ResponseEntity<UserResponse> getById(@PathVariable String id) {
		UserResponse user = service.getById(id);
		return ResponseEntity.ok(user);
	}

	@GetMapping("/me")
	public ResponseEntity<UserResponse> getLoggedUser() {
		UserResponse user = service.getLoggedUser();
		return ResponseEntity.ok(user);
	}

	@PreAuthorize("hasRole('ADMIN') or @securityUtils.getLoggedUserId() == #id")
	@PutMapping("/{id}")
	public ResponseEntity<UserResponse> update(@PathVariable String id, @Valid @RequestBody UserRequest request) {
		return ResponseEntity.ok(service.update(id, request));
	}

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<UserResponse> delete(@PathVariable String id) {
		return ResponseEntity.ok(service.delete(id));
	}

}
