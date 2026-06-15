package com.lek.tasktracker.repository;

import com.lek.tasktracker.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

}
