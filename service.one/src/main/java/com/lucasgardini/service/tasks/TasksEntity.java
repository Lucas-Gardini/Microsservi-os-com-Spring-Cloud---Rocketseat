package com.lucasgardini.service.tasks;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity(name = "Task")
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TasksEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String title;
	private String email;
	private LocalDateTime dueDate;
	private Boolean notified;

	public TasksEntity(TaskRequest taskRequest) {
		this.title = taskRequest.title();
		this.email = taskRequest.email();
		this.dueDate = taskRequest.dueDate();
		this.notified = false;
	}
}
