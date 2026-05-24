package com.dge.controller;

import com.dge.configs.security.CorsConfig;
import com.dge.configs.security.SecurityConfig;
import com.dge.dto.SessionDto;
import com.dge.service.SessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SessionController.class)
@Import({SecurityConfig.class, CorsConfig.class})
@AutoConfigureMockMvc(addFilters = false)
class SessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SessionService sessionService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    private SessionDto testSession;

    @BeforeEach
    void setUp() {
        testSession = new SessionDto();
        testSession.setId("sessionId");
        testSession.setUserId("user-1");
        testSession.setTitle("Test Conversation Title");
        testSession.setIsFavorite(false);
        testSession.setCreatedAt(LocalDateTime.now().minusDays(1));
        testSession.setModifiedAt(LocalDateTime.now());
        testSession.setIsDeleted(false);
    }

    @Test
    void testGetUserSessions_validInputs_success() throws Exception {
        Page<SessionDto> sessionPage = new PageImpl<>(
                List.of(testSession),
                PageRequest.of(0, 10),
                1
        );

        when(sessionService.getUserSessions(eq("user-1"), eq(0), eq(10)))
                .thenReturn(sessionPage);

        mockMvc.perform(get("/api/sessions/loadSessions/{userId}", "user-1")
                        .param("pageNumber", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("sessionId"))
                .andExpect(jsonPath("$.content[0].userId").value("user-1"))
                .andExpect(jsonPath("$.content[0].title").value("Test Conversation Title"))
                .andExpect(jsonPath("$.content[0].isFavorite").value(false))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void testRenameSessionTitle_validInputs_successful() throws Exception {
        SessionDto renamedSession = new SessionDto();
        renamedSession.setId("sessionId");
        renamedSession.setTitle("Modified Session Title");
        renamedSession.setUserId("user-1");

        when(sessionService.renameSessionTitle(eq("sessionId"), eq("Modified Session Title")))
                .thenReturn(renamedSession);

        mockMvc.perform(post("/api/sessions/renameSession/{sessionId}", "sessionId")
                        .param("newTitle", "Modified Session Title"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("sessionId"))
                .andExpect(jsonPath("$.title").value("Modified Session Title"));
    }

    @Test
    void testUpdateIsFavoriateFalge_validInput_successful() throws Exception {
        SessionDto updatedSession = new SessionDto();
        updatedSession.setId("sessionId");
        updatedSession.setIsFavorite(true);
        updatedSession.setUserId("user-1");

        when(sessionService.modifySessionFavoriteFlag(eq("sessionId"), eq(true)))
                .thenReturn(updatedSession);

        mockMvc.perform(post("/api/sessions/modifyFavoriateFlag/{sessionId}", "sessionId")
                        .param("isFavorite", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("sessionId"))
                .andExpect(jsonPath("$.isFavorite").value(true));
    }

    @Test
    void testCreateSession_validInputs_successful() throws Exception {
        testSession.setTitle("New Session");
        when(sessionService.createSession(any(SessionDto.class))).thenReturn(testSession);

        String requestJson = """
            {
                "userId": "user-1",
                "title": "New Session",
                "isFavorite": false
            }
            """;

        mockMvc.perform(post("/api/sessions/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("sessionId"))
                .andExpect(jsonPath("$.userId").value("user-1"))
                .andExpect(jsonPath("$.title").value("New Session"))
                .andExpect(jsonPath("$.isFavorite").value(false))
                .andExpect(jsonPath("$.isDeleted").value(false));
    }

    @Test
    void testDeleteSession_validInput_expectDeletionTriggeredMessage() throws Exception {
        mockMvc.perform(delete("/api/sessions/deleteSession/{sessionId}", "sess-12345"))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Delete job is triggered for session: sess-12345"));
    }

    @Test
    void testgetUserSessions_withoutSendingPageNumberAndBatchSize_expectDefaultValuesToBeApplied() throws Exception {
        Page<SessionDto> sessionPage = new PageImpl<>(List.of(testSession));

        when(sessionService.getUserSessions(eq("user-1"), eq(0), eq(10)))
                .thenReturn(sessionPage);

        mockMvc.perform(get("/api/sessions/loadSessions/{userId}", "user-1"))
                .andExpect(status().isOk());
    }
}