package com.openclassrooms.chatop.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openclassrooms.chatop.dto.AuthResponse;
import com.openclassrooms.chatop.exception.EmailAlreadyUsedException;
import com.openclassrooms.chatop.exception.InvalidCredentialsException;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.service.AuthService;
import com.openclassrooms.chatop.service.JwtService;
import com.openclassrooms.chatop.service.UserService;
import com.openclassrooms.chatop.support.ImportApiSecurity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
@ImportApiSecurity
class AuthControllerTest {

    private static final String VALID_REGISTER = """
            {"name": "Test", "email": "test@test.com", "password": "test!31"}""";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @Test
    void registerReturnsToken() throws Exception {
        when(authService.register(any())).thenReturn(new AuthResponse("jwt"));

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(VALID_REGISTER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt"));
    }

    @Test
    void registerRejectsMissingFields() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"test@test.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{}"));
    }

    @Test
    void registerRejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Test\", \"email\": \"nope\", \"password\": \"test!31\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerRejectsAlreadyUsedEmail() throws Exception {
        when(authService.register(any())).thenThrow(new EmailAlreadyUsedException("test@test.com"));

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(VALID_REGISTER))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{}"));
    }

    @Test
    void registerRejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsToken() throws Exception {
        when(authService.login(any())).thenReturn(new AuthResponse("jwt"));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"test@test.com\", \"password\": \"test!31\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt"));
    }

    @Test
    void loginRejectsBadCredentials() throws Exception {
        when(authService.login(any())).thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"test@test.com\", \"password\": \"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("error"));
    }

    @Test
    void unexpectedErrorReturns500WithoutDetails() throws Exception {
        when(authService.login(any())).thenThrow(new IllegalStateException("db password is secret"));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"test@test.com\", \"password\": \"x\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Internal server error"));
    }

    @Test
    void protectedRouteRequiresToken() throws Exception {
        mockMvc.perform(get("/api/rentals")).andExpect(status().isUnauthorized());
    }

    @Test
    void protectedRouteRejectsInvalidToken() throws Exception {
        mockMvc.perform(get("/api/rentals").header("Authorization", "Bearer jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void swaggerUrlsAreNotProtected() throws Exception {
        // 404 (et non 401) : la sécurité laisse passer, la documentation arrivera à l'étape suivante
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isNotFound());
    }

    @Test
    void meReturnsCurrentUser() throws Exception {
        when(userService.getCurrentUser("test@test.com")).thenReturn(new UserResponse(1, "Test TEST",
                "test@test.com", LocalDateTime.of(2022, 2, 2, 10, 0), LocalDateTime.of(2022, 8, 2, 10, 0)));

        mockMvc.perform(get("/api/auth/me").with(jwt().jwt(token -> token.subject("test@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test TEST"))
                .andExpect(jsonPath("$.email").value("test@test.com"))
                .andExpect(jsonPath("$.created_at").value("2022/02/02"))
                .andExpect(jsonPath("$.updated_at").value("2022/08/02"));
    }

    @Test
    void meAcceptsTokenGeneratedByTheApplication() throws Exception {
        when(userService.getCurrentUser("test@test.com")).thenReturn(new UserResponse(1, "Test TEST",
                "test@test.com", LocalDateTime.now(), LocalDateTime.now()));
        String token = jwtService.generateToken("test@test.com");

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void meRejectsTokenOfDeletedUser() throws Exception {
        when(userService.getCurrentUser("ghost@test.com")).thenThrow(new InvalidCredentialsException());

        mockMvc.perform(get("/api/auth/me").with(jwt().jwt(token -> token.subject("ghost@test.com"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meRequiresToken() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void uploadedPicturesArePublic() throws Exception {
        // 404 (et non 401) : la sécurité laisse passer, le fichier n'existe simplement pas dans ce test
        mockMvc.perform(get("/uploads/house.png")).andExpect(status().isNotFound());
    }
}
