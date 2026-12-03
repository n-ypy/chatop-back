package com.openclassrooms.chatop.controller;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.service.UserService;
import com.openclassrooms.chatop.support.ImportApiSecurity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@ImportApiSecurity
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getByIdReturnsTheUser() throws Exception {
        when(userService.getById(2)).thenReturn(new UserResponse(2, "Owner Name", "owner@test.com",
                LocalDateTime.of(2022, 2, 2, 10, 0), LocalDateTime.of(2022, 8, 2, 10, 0)));

        mockMvc.perform(get("/api/user/2").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Owner Name"))
                .andExpect(jsonPath("$.email").value("owner@test.com"))
                .andExpect(jsonPath("$.created_at").value("2022/02/02"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void getByIdReturns404ForUnknownUser() throws Exception {
        when(userService.getById(99)).thenThrow(new ResourceNotFoundException("User", 99));

        mockMvc.perform(get("/api/user/99").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User 99 not found"));
    }

    @Test
    void getByIdRejectsNonNumericId() throws Exception {
        mockMvc.perform(get("/api/user/abc").with(jwt())).andExpect(status().isBadRequest());
    }

    @Test
    void getByIdRequiresToken() throws Exception {
        mockMvc.perform(get("/api/user/2")).andExpect(status().isUnauthorized());
    }
}
