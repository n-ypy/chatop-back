package com.openclassrooms.chatop.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openclassrooms.chatop.dto.MessageRequest;
import com.openclassrooms.chatop.exception.ForbiddenException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.service.MessageService;
import com.openclassrooms.chatop.support.ImportApiSecurity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MessageController.class)
@ImportApiSecurity
class MessageControllerTest {

    private static final String VALID_BODY = """
            {"rental_id": 1, "user_id": 2, "message": "Bonjour"}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MessageService messageService;

    @Test
    void sendReturnsTheMockoonMessage() throws Exception {
        mockMvc.perform(post("/api/messages").with(jwt().jwt(token -> token.subject("owner2@test.com")))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Message send with success"));

        verify(messageService).send("owner2@test.com", new MessageRequest(1, 2, "Bonjour"));
    }

    @Test
    void sendRejectsMissingFields() throws Exception {
        mockMvc.perform(post("/api/messages").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rental_id\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{}"));
        verify(messageService, never()).send(any(), any());
    }

    @Test
    void sendRejectsBlankMessage() throws Exception {
        mockMvc.perform(post("/api/messages").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rental_id\": 1, \"user_id\": 2, \"message\": \"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sendReturns404ForUnknownRental() throws Exception {
        doThrow(new ResourceNotFoundException("Rental", 1)).when(messageService).send(any(), any());

        mockMvc.perform(post("/api/messages").with(jwt()).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void sendReturns403WhenTheAuthorIsNotTheAuthenticatedUser() throws Exception {
        doThrow(new ForbiddenException("A message can only be sent as the authenticated user"))
                .when(messageService).send(eq("other@test.com"), any());

        mockMvc.perform(post("/api/messages").with(jwt().jwt(token -> token.subject("other@test.com")))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("A message can only be sent as the authenticated user"));
    }

    @Test
    void sendRequiresToken() throws Exception {
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }
}
