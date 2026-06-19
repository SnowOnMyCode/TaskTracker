package com.lek.tasktracker;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.lek.tasktracker.dto.CreateTaskRequest;
import com.lek.tasktracker.entity.Project;
import com.lek.tasktracker.entity.User;
import com.lek.tasktracker.enums.Priority;
import com.lek.tasktracker.enums.Status;
import com.lek.tasktracker.repository.ProjectRepository;
import com.lek.tasktracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class TaskControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    private Long assigneeId;
    private Long projectId;

    @BeforeEach
    void setUp (){
        //Set up user
        User user = new User();
        user.setUsername("Lek");
        user.setEmail("lek@example.com");
        user.setPassword("12345678");
        User savedUser = userRepository.save(user);
        assigneeId = savedUser.getId();

        //Set up project
        Project project = new Project();
        project.setName("My Project");
        project.setDescription("My Description");
        project.setOwner(savedUser);
        projectId = projectRepository.save(project).getId();
    }

    @Test
    void createTask_returns201_withProjectAndAssignee() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest("My Task", "Task Desc", Status.TODO, Priority.HIGH, LocalDate.now(),assigneeId);

        mockMvc.perform(post("/api/projects/" + projectId + "/tasks").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("My Task"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.projectId").value(projectId.intValue()))
                .andExpect(jsonPath("$.assigneeId").value(assigneeId.intValue()));
    }

    @Test
    void createTask_inUnknownProject_returns404() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest("Orphan task", "orphan desc", Status.IN_PROGRESS, Priority.HIGH, LocalDate.now(),null);

        mockMvc.perform(post("/api/projects/" + 9999 + "/tasks").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

    }

    @Test
    void createTask_withBadAssignee_returns404() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest("Orphan task", "orphan desc", Status.IN_PROGRESS, Priority.HIGH, LocalDate.now(),9999L);

        mockMvc.perform(post("/api/projects/" + projectId + "/tasks").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

    }

    @Test
    void getTask_whenMissing_returns404() throws Exception {
        mockMvc.perform(get("/api/tasks/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTask_withInvalidTitle_returns400() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest(
                "ab", "desc", Status.TODO, Priority.LOW, LocalDate.now(), null); // title too short

        mockMvc.perform(post("/api/projects/" + projectId + "/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTasksByProject_returnsPageWithCreatedTask() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest(
                "Task one", "desc", Status.TODO, Priority.MEDIUM, LocalDate.now(), assigneeId);
        mockMvc.perform(post("/api/projects/" + projectId + "/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/projects/" + projectId + "/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].title").value("Task one"));
    }
}
