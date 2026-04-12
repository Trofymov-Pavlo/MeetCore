package com.bank.appointment;

import com.bank.appointment.dto.*;
import com.bank.appointment.entity.Role;
import com.bank.appointment.repository.AvailabilityRepository;
import com.bank.appointment.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class AppointmentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AvailabilityRepository availabilityRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String clientToken;
    private String advisorToken;
    private Long slotId;

    @BeforeEach
    void setUp() throws Exception {
        userRepository.deleteAll();
        availabilityRepository.deleteAll();

        // Register Advisor
        RegisterRequest advisorRequest = RegisterRequest.builder()
                .firstName("Advisor")
                .lastName("One")
                .email("advisor@bank.com")
                .password("password123")
                .role(Role.ROLE_ADVISOR)
                .build();
        String advisorResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(advisorRequest)))
                .andReturn().getResponse().getContentAsString();
        advisorToken = objectMapper.readValue(advisorResponse, AuthResponse.class).getToken();

        // Register Client
        RegisterRequest clientRequest = RegisterRequest.builder()
                .firstName("Client")
                .lastName("One")
                .email("client@bank.com")
                .password("password123")
                .role(Role.ROLE_CLIENT)
                .build();
        String clientResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientRequest)))
                .andReturn().getResponse().getContentAsString();
        clientToken = objectMapper.readValue(clientResponse, AuthResponse.class).getToken();

        // Create Slot as Advisor
        CreateSlotRequest slotRequest = CreateSlotRequest.builder()
                .startDateTime(LocalDateTime.now().plusDays(1))
                .endDateTime(LocalDateTime.now().plusDays(1).plusHours(1))
                .build();
        String slotResponse = mockMvc.perform(post("/api/slots")
                        .header("Authorization", "Bearer " + advisorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(slotRequest)))
                .andReturn().getResponse().getContentAsString();
        slotId = objectMapper.readValue(slotResponse, SlotResponse.class).getId();
    }

    @Test
    void bookAppointment_ShouldSucceed() throws Exception {
        CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                .slotId(slotId)
                .reason("Meeting with advisor")
                .build();

        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Verify slot is now BOOKED
        mockMvc.perform(get("/api/slots/advisor/" + userRepository.findByEmail("advisor@bank.com").get().getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty()); // Should be empty because it's no longer AVAILABLE
    }

    @Test
    void bookAppointment_ShouldFail_WhenAlreadyReserved() throws Exception {
        CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                .slotId(slotId)
                .reason("Meeting with advisor")
                .build();

        // Book once
        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Try to book again
        mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
}
