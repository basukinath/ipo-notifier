package com.ipodigest.notifier.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipodigest.notifier.dto.SubscriberDto;
import com.ipodigest.notifier.service.SubscriberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SubscriberController.class)
class SubscriberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SubscriberService subscriberService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnSuccessWhenRegisteringNewSubscriber() throws Exception {
        // Arrange
        SubscriberDto subscriberDto = new SubscriberDto();
        subscriberDto.setEmail("test@example.com");
        
        when(subscriberService.registerSubscriber("test@example.com")).thenReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/subscribers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(subscriberDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Verification email sent. Please check your inbox."));
    }

    @Test
    void shouldReturnConflictWhenSubscriberAlreadyExists() throws Exception {
        // Arrange
        SubscriberDto subscriberDto = new SubscriberDto();
        subscriberDto.setEmail("existing@example.com");
        
        when(subscriberService.registerSubscriber("existing@example.com")).thenReturn(false);

        // Act & Assert
        mockMvc.perform(post("/api/subscribers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(subscriberDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Email is already registered and verified."));
    }

    @Test
    void shouldReturnSuccessWhenVerifyingValidToken() throws Exception {
        // Arrange
        String token = "valid-verification-token";
        
        when(subscriberService.verifySubscriber(token)).thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/api/subscribers/verify")
                .param("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Email verified successfully. You will now receive IPO digest emails."));
    }

    @Test
    void shouldReturnBadRequestWhenVerifyingInvalidToken() throws Exception {
        // Arrange
        String token = "invalid-verification-token";
        
        when(subscriberService.verifySubscriber(token)).thenReturn(false);

        // Act & Assert
        mockMvc.perform(get("/api/subscribers/verify")
                .param("token", token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid or expired verification token."));
    }

    @Test
    void shouldReturnSuccessWhenUnsubscribingWithValidToken() throws Exception {
        // Arrange
        String token = "valid-unsubscribe-token";
        
        when(subscriberService.unsubscribe(token)).thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/api/subscribers/unsubscribe")
                .param("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("You have been unsubscribed from the IPO digest emails."));
    }

    @Test
    void shouldReturnBadRequestWhenUnsubscribingWithInvalidToken() throws Exception {
        // Arrange
        String token = "invalid-unsubscribe-token";
        
        when(subscriberService.unsubscribe(token)).thenReturn(false);

        // Act & Assert
        mockMvc.perform(get("/api/subscribers/unsubscribe")
                .param("token", token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid or expired unsubscribe token."));
    }

    @Test
    void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
        // Arrange
        SubscriberDto subscriberDto = new SubscriberDto();
        subscriberDto.setEmail("invalid-email");

        // Act & Assert
        mockMvc.perform(post("/api/subscribers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(subscriberDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid email format."));
    }
}