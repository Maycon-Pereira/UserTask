package com.dev.usertask.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dev.usertask.model.Status;
import com.dev.usertask.model.Task;

public interface TaskRepository extends JpaRepository<Task, String> {

	Page<Task> findByUserIdAndStatusNot(String userId, Status status, Pageable pageable);

}
