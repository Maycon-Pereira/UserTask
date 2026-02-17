package com.dev.usertask.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dev.usertask.domain.TaskRequest;
import com.dev.usertask.domain.TaskResponse;
import com.dev.usertask.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("task")
public class TaskController {

	@Autowired
	private TaskService service;

	@PostMapping
	public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
		TaskResponse response = service.create(request);
		return ResponseEntity.ok(response);
	}

	@GetMapping
	public ResponseEntity<Page<TaskResponse>> getAll(Pageable pageable) {
		Page<TaskResponse> page = service.getAll(pageable);
		return ResponseEntity.ok(page);
	}

	@GetMapping("/{id}")
	public ResponseEntity<TaskResponse> getById(@PathVariable String id) {
		TaskResponse task = service.getById(id);
		return ResponseEntity.ok(task);
	}

	@PutMapping("/{id}")
	public ResponseEntity<TaskResponse> update(@PathVariable String id, @Valid @RequestBody TaskRequest request) {
		return ResponseEntity.ok(service.update(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<TaskResponse> delete(@PathVariable String id) {
		return ResponseEntity.ok(service.delete(id));
	}
	
}
