package com.lek.tasktracker.repository;

import com.lek.tasktracker.entity.Task;
import com.lek.tasktracker.enums.Status;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    Page<Task> findByProjectId(Long projectId, Pageable pageable);
    Page<Task> findByProjectIdAndStatus(Long projectId, Status status, Pageable pageable);
    List<Task> findByAssigneeId(Long assigned);

    @Query("SELECT t FROM Task t where t.dueDate = CURRENT_DATE ")
    List<Task> findTasksDueToday();
}
