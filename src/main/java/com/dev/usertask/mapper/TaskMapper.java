package com.dev.usertask.mapper;

import com.dev.usertask.domain.TaskRequest;
import com.dev.usertask.domain.TaskResponse;
import com.dev.usertask.model.Task;

public class TaskMapper {

	public static Task toEntity(TaskRequest request) {
		if (request == null)
			return null;
		Task t = new Task();
		t.setTitle(request.title());
		t.setDescription(request.description());
		return t;
	}

	public static TaskResponse toDTO(Task task) {
		if (task == null)
			return null;
		return new TaskResponse(task.getTitle(), task.getDescription(), task.getUser().getId());
	}
}
