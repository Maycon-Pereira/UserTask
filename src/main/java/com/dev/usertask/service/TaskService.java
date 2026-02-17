package com.dev.usertask.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.dev.usertask.domain.TaskRequest;
import com.dev.usertask.domain.TaskResponse;
import com.dev.usertask.exception.BusinessException;
import com.dev.usertask.exception.NotFoundException;
import com.dev.usertask.mapper.TaskMapper;
import com.dev.usertask.model.Status;
import com.dev.usertask.model.Task;
import com.dev.usertask.model.User;
import com.dev.usertask.repository.TaskRepository;
import com.dev.usertask.repository.UserRepository;
import com.dev.usertask.security.SecurityUtils;

@Service
public class TaskService {

	@Autowired
	private SecurityUtils securityUtils;

	@Autowired
	private TaskRepository taskRepository;

	@Autowired
	private UserRepository userRepository;

	private User getActiveUser() {
		String userId = securityUtils.getLoggedUserId();

		User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found!"));

		if (user.getStatus() == Status.DELETED) {
			throw new NotFoundException("User not found!");
		}

		return user;
	}

	public TaskResponse create(TaskRequest request) {

		User loggedUser = getActiveUser();

		Task task = TaskMapper.toEntity(request);

		task.setUser(loggedUser);
		task.setStatus(Status.DONE);
		task.setCreatedAt(LocalDateTime.now());

		Task saved = taskRepository.save(task);

		return TaskMapper.toDTO(saved);
	}

	public Page<TaskResponse> getAll(Pageable pageable) {

		User user = getActiveUser();

		return taskRepository.findByUserIdAndStatusNot(user.getId(), Status.DELETED, pageable).map(TaskMapper::toDTO);
	}

	public TaskResponse getById(String id) {

		User loggedUser = getActiveUser();

		Task task = taskRepository.findById(id).orElseThrow(() -> new NotFoundException("Task not found!"));

		if (!task.getUser().getId().equals(loggedUser.getId())) {
			throw new BusinessException("You cannot access this task");
		}
		return TaskMapper.toDTO(task);
	}

	public TaskResponse update(String id, TaskRequest request) {

		Task task = taskRepository.findById(id).orElseThrow(() -> new NotFoundException("Task not found!"));

		User loggedUser = getActiveUser();

		if (!task.getUser().getId().equals(loggedUser.getId())) {
			throw new BusinessException("You cannot edit this task");
		}

		task.setTitle(request.title());
		task.setDescription(request.description());
		task.setUpdatedAt(LocalDateTime.now());

		Task saved = taskRepository.save(task);

		return TaskMapper.toDTO(saved);
	}

	public TaskResponse delete(String id) {

		Task task = taskRepository.findById(id).orElseThrow(() -> new BusinessException("Task not found!"));

		User loggedUser = getActiveUser();

		if (!task.getUser().getId().equals(loggedUser.getId())) {
			throw new BusinessException("You cannot delete this task");
		}

		if (task.getStatus() == Status.DELETED) {
			throw new BusinessException("Task already deleted");
		}

		task.setStatus(Status.DELETED);
		task.setDeletedAt(LocalDateTime.now());

		Task saved = taskRepository.save(task);

		return TaskMapper.toDTO(saved);
	}

}
