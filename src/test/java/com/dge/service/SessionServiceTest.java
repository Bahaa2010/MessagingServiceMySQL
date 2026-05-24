package com.dge.service;

import com.dge.dto.SessionDto;
import com.dge.jobs.SessionJobCleanerService;
import com.dge.dao.entity.sessions.Session;
import com.dge.dao.repository.SessionRepository;
import com.dge.mapper.SessionMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private SessionJobCleanerService sessionJobCleanerService;

    private SessionService sessionService;

    private Session testSession;
    private SessionDto testSessionDto;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        SessionMapper sessionMapper = new SessionMapper(objectMapper);
        sessionService = new SessionService(sessionRepository,sessionJobCleanerService, sessionMapper);
        testSession = new Session();
        testSession.setId("sessionId-1");
        testSession.setUserId("user-1");
        testSession.setTitle("Original Title");
        testSession.setIsFavorite(false);
        testSession.setCreatedAt(LocalDateTime.now().minusDays(1));
        testSession.setModifiedAt(LocalDateTime.now());
        testSession.setIsDeleted(false);

        testSessionDto = new SessionDto();
        testSessionDto.setId("sessionId-1");
        testSessionDto.setUserId("user-1");
        testSessionDto.setTitle("Original Title");
        testSessionDto.setIsFavorite(false);
        testSessionDto.setCreatedAt(LocalDateTime.now().minusDays(1));
        testSessionDto.setModifiedAt(LocalDateTime.now());
        testSessionDto.setIsDeleted(false);

    }

    @Test
    void testGetUserSession_validInput_shouldReturnResult() {
        Page<Session> expectedPage = new PageImpl<>(List.of(testSession));

        when(sessionRepository.findByUserIdAndIsDeletedFalse(eq("user-1"), any(Pageable.class)))
                .thenReturn(expectedPage);

        Page<SessionDto> result = sessionService.getUserSessions("user-1", 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("sessionId-1", result.getContent().get(0).getId());

        verify(sessionRepository).findByUserIdAndIsDeletedFalse(eq("user-1"), argThat(pageable ->
                pageable.getPageNumber() == 0 &&
                        pageable.getPageSize() == 10 &&
                        pageable.getSort().getOrderFor("createdAt").getDirection() == Sort.Direction.DESC
        ));
    }

    @Test
    void testModifySessionFavoriteFlag_validInput_favoriteFlagValueShouldBeUpdated() {
        Session updatedSession = new Session();
        updatedSession.setId("sessionId-1");
        updatedSession.setIsFavorite(true);

        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));
        when(sessionRepository.save(any(Session.class))).thenReturn(updatedSession);

        SessionDto result = sessionService.modifySessionFavoriteFlag("sessionId-1", true);

        assertTrue(result.getIsFavorite());
        verify(sessionRepository).save(any(Session.class));
    }

    @Test
    void testModifySessionFavoriteFlag_sameFavoriteFalgValueInRequest_favoriteFlagValueShouldNotBeChanged() {
        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));

        SessionDto result = sessionService.modifySessionFavoriteFlag("sessionId-1", false);

        assertFalse(result.getIsFavorite());
        verify(sessionRepository, never()).save(any(Session.class));
    }

    @Test
    void testModifySessionFavoriteFlag_deletedSession_shouldThrowEntityNotFoundException() {
        when(sessionRepository.findById("deleted-session-id")).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () ->
                sessionService.modifySessionFavoriteFlag("deleted-session-id", true)
        );

        assertTrue(exception.getMessage().contains("There is no session found"));
    }

    @Test
    void testRenameSessionTitle_validInput_titleValueShouldBeChanged() {
        Session renamedSession = new Session();
        renamedSession.setId("sessionId-1");
        renamedSession.setTitle("New Title");

        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));
        when(sessionRepository.save(any(Session.class))).thenReturn(renamedSession);

        SessionDto result = sessionService.renameSessionTitle("sessionId-1", "New Title");

        assertEquals("New Title", result.getTitle());
        verify(sessionRepository).save(any(Session.class));
    }

    @Test
    void testRenameSessionTitle_deletedSession_shouldThrowEntityNotFoundException() {
        when(sessionRepository.findById("deleted-session-id")).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () ->
                sessionService.renameSessionTitle("deleted-session-id", "New Title")
        );

        assertTrue(exception.getMessage().contains("There is no session found"));
    }

    @Test
    void testCreateSession_newSession_newSessionIsPersisted() {
        when(sessionRepository.existsById(anyString())).thenReturn(false);
        when(sessionRepository.save(any(Session.class))).thenReturn(testSession);

        testSessionDto.setId("newSessionId");
        testSession.setId("newSessionId");

        SessionDto result = sessionService.createSession((testSessionDto));

        assertNotNull(result);
        verify(sessionRepository).existsById("newSessionId");
        verify(sessionRepository).save(any(Session.class));
    }

    @Test
    void testCreateSession_existingSession_shouldThrowIllegalStateException() {
        when(sessionRepository.existsById("sessionId-1")).thenReturn(true);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
                sessionService.createSession(testSessionDto)
        );

        assertTrue(exception.getMessage().contains("is already in the DB"));
    }

    @Test
    void testisSessionDeleted_notMarkedForDeletionSession_shouldReturnFalse() {
        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));
        assertFalse(sessionService.isSessionDeleted("sessionId-1"));
    }

    @Test
    void testisSessionDeleted_markedForDeletionSession_shouldReturnTrue() {
        testSession.setIsDeleted(true);
        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));
        assertTrue(sessionService.isSessionDeleted("sessionId-1"));
    }

    @Test
    void testisSessionDeleted_deletedSession_shouldReturnTrue() {

        when(sessionRepository.findById("deletedSession")).thenReturn(Optional.empty());
        assertTrue(sessionService.isSessionDeleted("deletedSession"));
    }

    @Test
    void testDeleteSession_sessionIsNotAlreadyMarkedForDeletion_sessionShouldBeMarkedForDeletionAndDeleteSessionJobShouldBeTriggered() {
        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));
        when(sessionRepository.save(any(Session.class))).thenReturn(testSession);

        sessionService.deleteSession("sessionId-1");

        verify(sessionRepository).findById("sessionId-1");
        verify(sessionRepository).save(argThat(session -> Boolean.TRUE.equals(session.getIsDeleted())));
        verify(sessionJobCleanerService).deleteSession("sessionId-1");
    }

    @Test
    void testDeleteSession_nonValidSessionId_shouldThrowEntityNotFoundException() {
        when(sessionRepository.findById("non-existent")).thenReturn(Optional.empty());
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () ->
                sessionService.deleteSession("non-existent")
        );
        assertEquals("Session not found in DB for: non-existent", exception.getMessage());
    }
}