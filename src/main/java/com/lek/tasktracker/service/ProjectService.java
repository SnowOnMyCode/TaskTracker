package com.lek.tasktracker.service;

import com.lek.tasktracker.entity.Project;
import com.lek.tasktracker.entity.User;
import com.lek.tasktracker.exception.ResourceNotFoundException;
import com.lek.tasktracker.repository.ProjectRepository;
import com.lek.tasktracker.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    //Constructor mund te zevendesohet me @RequiredArgsConstructor (sepse kemi vetem final fields)
    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public Project createProject(String name, String description, Long ownerId){
        User owner = userRepository.findById(ownerId).orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + ownerId));

        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setOwner(owner);

        return projectRepository.save(project);     //returns the saved entity
    }

    public Project getProjectById(Long id){
        return projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No project exists with that ID"));
    }

    public Page<Project> getAllProjects(Pageable pageable){
        return projectRepository.findAll(pageable);
    }

    public Project updateProject(Long id, String name, String description){
        Project project = getProjectById(id);
        project.setName(name);
        project.setDescription(description);
        return projectRepository.save(project);
    }

    public void deleteProject(Long id){
        Project project = getProjectById(id);
        projectRepository.delete(project);
    }

}
