package com.dev.usertask.domain;

import com.dev.usertask.model.Task;

public record TaskResponse(

		String title, String description, String userId) {

	public TaskResponse(Task task) {
		this(task.getTitle(), task.getDescription(), task.getUser().getId());
	}
}
