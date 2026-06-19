package com.lek.tasktracker.service;

import com.lek.tasktracker.entity.Project;
import com.lek.tasktracker.entity.Task;
import com.lek.tasktracker.entity.User;
import com.lek.tasktracker.enums.Priority;
import com.lek.tasktracker.enums.Status;
import com.lek.tasktracker.exception.ResourceNotFoundException;
import com.lek.tasktracker.repository.ProjectRepository;
import com.lek.tasktracker.repository.TaskRepository;
import com.lek.tasktracker.repository.UserRepository;
import com.lek.tasktracker.specification.TaskSpecifications;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    private final EmailService emailService;


    public TaskService(TaskRepository taskRepository,
                       ProjectRepository projectRepository,
                       UserRepository userRepository, EmailService emailService) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public Task createTask(Long projectId, Task task, Long assigneeId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        User assignee = resolveAssignee(assigneeId);
        task.setProject(project);               //kto set*Field_name* jane methodat set, get qe krijohen nga @Getter dhe @Setter
        task.setAssignee(assignee);
        Task saved = taskRepository.save(task);
        //Dergo email
        if (assignee != null) {
            notifyAssignee(assignee, saved);
        }
        return saved;

    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    public Page<Task> getTasksByProject(Long projectId, Status status, Pageable pageable) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        if (status == null) {
            return taskRepository.findByProjectId(projectId, pageable);
        }
        return taskRepository.findByProjectIdAndStatus(projectId, status, pageable);
    }

    public List<Task> getTasksDueToday() {
        return taskRepository.findTasksDueToday();
    }

    public List<Task> getTasksByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return taskRepository.findByAssigneeId(userId);
    }

    public Task updateTask(Long id, Task updated, Long assigneeId) {
        Task task = getTaskById(id);
        task.setTitle(updated.getTitle());
        task.setDescription(updated.getDescription());
        task.setStatus(updated.getStatus());
        task.setPriority(updated.getPriority());
        task.setDueDate(updated.getDueDate());
        task.setAssignee(resolveAssignee(assigneeId));
        User assignee = resolveAssignee(assigneeId);
        Task saved = taskRepository.save(task);

        if (assignee != null) {
            notifyAssignee(assignee, saved);
        }
        return saved;
    }

    public void deleteTask(Long id) {
        Task task = getTaskById(id);
        taskRepository.delete(task);
    }

    public Page<Task> searchTasks(Status status, Priority priority, String title,
                                  LocalDate dueBefore, LocalDate dueAfter,
                                  Long projectId, Long assigneeId, Pageable pageable) {
        Specification<Task> spec = Specification.where(TaskSpecifications.hasStatus(status))
                .and(TaskSpecifications.hasPriority(priority))
                .and(TaskSpecifications.titleContains(title))
                .and(TaskSpecifications.dueBefore(dueBefore))
                .and(TaskSpecifications.dueAfter(dueAfter))
                .and(TaskSpecifications.inProject(projectId))
                .and(TaskSpecifications.assignedTo(assigneeId));
        return taskRepository.findAll(spec, pageable);
    }

    //Helper function per createTask dhe updateTask kur assigneeId nuk eshte null
    private User resolveAssignee(Long assigneeId) {
        if (assigneeId == null) {
            return null;
        }
        return userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + assigneeId));
    }

    //Funksioni per dergimin e emailit
    private void notifyAssignee(User assignee, Task task) {
        try {
            emailService.sendTaskAssignedEmail(assignee.getEmail(), task.getTitle());
        } catch (Exception ex) {
            // don't let an email failure break task creation
            log.warn("Failed to send assignment email for task {}: {}", task.getId(), ex.getMessage());
        }
    }
}