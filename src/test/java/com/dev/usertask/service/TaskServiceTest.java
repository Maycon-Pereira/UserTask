package com.dev.usertask.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.dev.usertask.domain.TaskRequest;
import com.dev.usertask.domain.TaskResponse;
import com.dev.usertask.exception.BusinessException;
import com.dev.usertask.exception.NotFoundException;
import com.dev.usertask.model.Status;
import com.dev.usertask.model.Task;
import com.dev.usertask.model.User;
import com.dev.usertask.repository.TaskRepository;
import com.dev.usertask.repository.UserRepository;
import com.dev.usertask.security.SecurityUtils;

class TaskServiceTest {

	@InjectMocks
	private TaskService taskService;

	@Mock
	private TaskRepository repository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private SecurityUtils securityUtils;

	@BeforeEach
	void setup() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void shouldCreateTask() {

		User user = new User();
		user.setId("1");
		user.setStatus(Status.DONE);

		when(securityUtils.getLoggedUserId()).thenReturn("1");
		when(userRepository.findById("1")).thenReturn(Optional.of(user));

		TaskRequest taskRequest = new TaskRequest("Task Test", "Description Test", null);

		Task savedTask = new Task();
		savedTask.setId("1");
		savedTask.setTitle("Task Test");
		savedTask.setStatus(Status.DONE);
		savedTask.setUser(user);

		when(repository.save(any())).thenReturn(savedTask);

		var taskResponse = taskService.create(taskRequest);

		assertNotNull(taskResponse);
		assertEquals("Task Test", taskResponse.title());

		verify(repository, times(1)).save(any());

	}

	@Test
	void shouldNotCreateTaskUserDeleted() {

		User user = new User();
		user.setId("1");
		user.setStatus(Status.DELETED);

		when(securityUtils.getLoggedUserId()).thenReturn("1");
		when(userRepository.findById("1")).thenReturn(Optional.of(user));

		TaskRequest request = new TaskRequest("Task Test", "Description Test", null);

		assertThrows(NotFoundException.class, () -> {
			taskService.create(request);
		});

		verify(repository, times(0)).save(any());

	}

	@Test
	void findByUserIdAndStatusNot() {

		User user = new User();
		user.setId("1");
		user.setStatus(Status.DONE);

		when(securityUtils.getLoggedUserId()).thenReturn("1");
		when(userRepository.findById("1")).thenReturn(Optional.of(user));

		Task task = new Task();
		task.setId("task1");
		task.setTitle("Task Test");
		task.setStatus(Status.DONE);
		task.setUser(user);

		Page<Task> taskPage = new PageImpl<>(List.of(task));

		when(repository.findByUserIdAndStatusNot(eq("1"), eq(Status.DELETED), any(Pageable.class)))
				.thenReturn(taskPage);

		Pageable pageable = PageRequest.of(0, 10);

		Page<TaskResponse> response = taskService.getAll(pageable);

		assertNotNull(response);
		assertEquals(1, response.getContent().size());
		assertEquals("Task Test", response.getContent().get(0).title());

		verify(repository, times(1)).findByUserIdAndStatusNot(eq("1"), eq(Status.DELETED), any(Pageable.class));

	}

	@Test
	void shouldReturnTaskById() {

		User user = new User();
		user.setId("1");
		user.setName("Maycon");
		user.setStatus(Status.DONE);

		when(securityUtils.getLoggedUserId()).thenReturn("1");
		when(userRepository.findById("1")).thenReturn(Optional.of(user));

		Task task = new Task();
		task.setId("2");
		task.setTitle("Task test");
		task.setUser(user);

		when(repository.findById("2")).thenReturn(java.util.Optional.of(task));

		var response = taskService.getById("2");

		assertNotNull(response);
		assertEquals("Task test", response.title());

		verify(repository, times(1)).findById("2");
	}

	@Test
	void shouldThrowWhenTaskDoNotExist() {

		User user = new User();
		user.setId("1");
		user.setStatus(Status.DONE);

		when(securityUtils.getLoggedUserId()).thenReturn("1");
		when(userRepository.findById("1")).thenReturn(Optional.of(user));

		when(repository.findById("task1")).thenReturn(Optional.empty());

		assertThrows(NotFoundException.class, () -> {
			taskService.getById("task1");
		});

		verify(repository, times(1)).findById("task1");
	}

	@Test
	void shouldThrowWhenTaskIsFromAnotherUser() {

		User user = new User();
		user.setId("1");

		User userTwo = new User();
		userTwo.setId("2");

		when(securityUtils.getLoggedUserId()).thenReturn("1");
		when(userRepository.findById("1")).thenReturn(Optional.of(user));

		Task task = new Task();
		task.setId("3");
		task.setUser(userTwo);
		
		when(repository.findById("3")).thenReturn(Optional.of(task));

		assertThrows(BusinessException.class, () -> {
			taskService.getById("3");
		});

		verify(repository, times(1)).findById("3");
	}

}
