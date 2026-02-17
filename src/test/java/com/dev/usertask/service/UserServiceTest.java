package com.dev.usertask.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.dev.usertask.domain.UserRequest;
import com.dev.usertask.model.Role;
import com.dev.usertask.model.Status;
import com.dev.usertask.model.User;
import com.dev.usertask.repository.UserRepository;
import com.dev.usertask.security.SecurityUtils;

class UserServiceTest {

	@InjectMocks
	private UserService service;

	@Mock
	private UserRepository repository;

	@Mock
	private PasswordEncoder encoder;

	@Mock
	private SecurityUtils securityUtils;

	@BeforeEach
	void setup() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void shouldCreateUser() {

		UserRequest request = new UserRequest("Maycon", "maycon@email.com", "123", Role.ADMIN);

		when(encoder.encode(any())).thenReturn("senhaHash");

		User savedUser = new User();
		savedUser.setId("1");
		savedUser.setName("Maycon");
		savedUser.setStatus(Status.DONE);

		when(repository.save(any())).thenReturn(savedUser);

		var response = service.create(request);

		assertNotNull(response);
		assertEquals("Maycon", response.name());

		verify(repository, times(1)).save(any());

	}

	@Test
	void shouldReturnUserById() {

		User user = new User();
		user.setId("1");
		user.setName("Maycon");

		when(repository.findById("1")).thenReturn(java.util.Optional.of(user));

		var response = service.getById("1");

		assertEquals("Maycon", response.name());
	}

	@Test
	void shouldThrowWhenUserNotFound() {

		when(repository.findById("1")).thenReturn(java.util.Optional.empty());

		assertThrows(RuntimeException.class, () -> {
			service.getById("1");
		});

	}

	@Test
	void shouldReturnLoggedUser() {

		User user = new User();
		user.setId("1");
		user.setName("Maycon");

		when(securityUtils.getLoggedUserId()).thenReturn("1");
		when(repository.findById("1")).thenReturn(java.util.Optional.of(user));

		var response = service.getLoggedUser();

		assertEquals("Maycon", response.name());

	}

}
