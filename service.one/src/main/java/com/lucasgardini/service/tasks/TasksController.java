package com.lucasgardini.service.tasks;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/tasks")
public class TasksController {
	private final TasksRepository tasksRepository;

	public TasksController(TasksRepository tasksRepository) {
		this.tasksRepository = tasksRepository;
	}

	@PostMapping("/create")
	public ResponseEntity<TasksEntity> createTask(@RequestBody TaskRequest taskRequest) {
		TasksEntity tasksEntity = new TasksEntity(taskRequest);
		TasksEntity savedTask = tasksRepository.save(tasksEntity);
		return ResponseEntity.ok(savedTask);
	}

}
