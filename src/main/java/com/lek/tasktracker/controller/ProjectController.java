package com.lek.tasktracker.controller;

import com.lek.tasktracker.dto.CreateProjectRequest;
import com.lek.tasktracker.dto.ProjectResponse;
import com.lek.tasktracker.dto.UpdateProjectRequest;
import com.lek.tasktracker.entity.Project;
import com.lek.tasktracker.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService){
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request){
        Project project = projectService.createProject(request.name(), request.description(), request.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(project));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable Long id){
        return ResponseEntity.ok(toResponse(projectService.getProjectById(id)));
    }

    @GetMapping
    public Page<ProjectResponse> getAllProjects(Pageable pageable){
        return projectService.getAllProjects(pageable).map(this::toResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long id, @Valid @RequestBody UpdateProjectRequest request){
        Project project = projectService.updateProject(id, request.name(), request.description());
        return ResponseEntity.ok(toResponse(project));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id){
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    private ProjectResponse toResponse(Project project){
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwner().getId(),
                project.getOwner().getUsername(),
                project.getCreatedAt()
        );

    }
}
