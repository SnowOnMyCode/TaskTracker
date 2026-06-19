package com.lek.tasktracker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lek.tasktracker.dto.CreateUserRequest;
import com.lek.tasktracker.entity.User;
import com.lek.tasktracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.lek.tasktracker.dto.CreateProjectRequest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class ProjectControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private Long ownerId;

    @BeforeEach
    void setUp (){
        User user = new User();
        user.setUsername("Lek");
        user.setEmail("lek@example.com");
        user.setPassword("12345678");
        ownerId = userRepository.save(user).getId();
    }

    @Test
    void createProject_returns201_withOwnerInfo() throws Exception{
        CreateProjectRequest request = new CreateProjectRequest("Project1", "asdfasdf", ownerId);

        mockMvc.perform(post("/api/projects").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Project1"))
                .andExpect(jsonPath("$.ownerId").value(ownerId.intValue()))
                .andExpect(jsonPath("$.ownerUsername").value("Lek"));

    }

    @Test
    void createProject_withUnknownUser_returns404() throws Exception{
        CreateProjectRequest request = new CreateProjectRequest("Orphpan project", "asdf", 9999L);

        mockMvc.perform(post("/api/projects").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProject_whenMissing_returns404() throws Exception{
        mockMvc.perform(get("/api/projects/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createProject_withInvalidName_returns400() throws Exception{
        CreateProjectRequest request = new CreateProjectRequest("ab", "asdfasdfasdf",ownerId);

        mockMvc.perform(post("/api/projects").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

    }
}
