package com.lek.tasktracker.controller;

import com.lek.tasktracker.dto.CreateTaskRequest;
import com.lek.tasktracker.dto.TaskResponse;
import com.lek.tasktracker.dto.UpdateTaskRequest;
import com.lek.tasktracker.entity.Task;
import com.lek.tasktracker.entity.User;
import com.lek.tasktracker.enums.Priority;
import com.lek.tasktracker.enums.Status;
import com.lek.tasktracker.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<TaskResponse> createTask(@PathVariable Long projectId,
                                                   @Valid @RequestBody CreateTaskRequest request) {
        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());

        Task saved = taskService.createTask(projectId, task, request.assigneeId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(taskService.getTaskById(id)));
    }

    @GetMapping("/projects/{projectId}/tasks")
    public Page<TaskResponse> getTasksByProject(@PathVariable Long projectId,
                                                @RequestParam(required = false) Status status,
                                                Pageable pageable) {
        return taskService.getTasksByProject(projectId, status, pageable).map(this::toResponse);
    }

    @GetMapping("/tasks/due-today")
    public List<TaskResponse> getTasksDueToday() {
        return taskService.getTasksDueToday().stream().map(this::toResponse).toList();
    }

    @GetMapping("/users/{userId}/tasks")
    public List<TaskResponse> getTasksByUser(@PathVariable Long userId) {
        return taskService.getTasksByUser(userId).stream().map(this::toResponse).toList();
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateTaskRequest request) {
        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());

        Task updated = taskService.updateTask(id, task, request.assigneeId());
        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tasks/search")
    public Page<TaskResponse> searchTasks(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueBefore,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueAfter,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long assigneeId,
            Pageable pageable) {
        return taskService.searchTasks(status, priority, title, dueBefore, dueAfter, projectId, assigneeId, pageable)
                .map(this::toResponse);
    }

    private TaskResponse toResponse(Task task) {
        User assignee = task.getAssignee();
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getProject().getId(),
                task.getProject().getName(),
                assignee != null ? assignee.getId() : null,
                assignee != null ? assignee.getUsername() : null,
                task.getCreatedAt()
        );
    }
}