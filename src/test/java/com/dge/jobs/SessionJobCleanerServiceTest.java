package com.dge.jobs;

import com.dge.dao.entity.sessions.Session;
import com.dge.dao.repository.MessageRepository;
import com.dge.dao.repository.SessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionJobCleanerServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private SessionJobCleanerService sessionJobCleanerService;

    private Session testSession;

    @BeforeEach
    void setUp() {
        testSession = new Session();
        testSession.setId("sessionId-1");
        testSession.setIsDeleted(true);
    }

    @Test   
    void testDeleteSession_nonExistingSession_daoRepositoriesMustNotBeCalled() {
        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.empty());

        sessionJobCleanerService.deleteSession("sessionId-1");

        verify(sessionRepository).findById("sessionId-1");
        verifyNoInteractions(messageRepository);
        verifyNoMoreInteractions(sessionRepository);
    }

    @Test
    void testDeleteSession_sessionNotMarkedForDeletionAlready_sessionIsNotDeleted() {
        Session notDeletedSession = new Session();
        notDeletedSession.setId("sessionId-1");
        notDeletedSession.setIsDeleted(false);

        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(notDeletedSession));

        sessionJobCleanerService.deleteSession("sessionId-1");

        verify(sessionRepository).findById("sessionId-1");
        verifyNoInteractions(messageRepository);
        verifyNoMoreInteractions(sessionRepository);
    }

    @Test
    void testDeleteSession_sessionMarkedForDeletionAlready_shouldDeleteSessionAndItsMessages() {
        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));
        when(messageRepository.deleteBatchedMessagesBySessionId(eq("sessionId-1"), anyInt()))
                .thenReturn(500)
                .thenReturn(50);

        when(sessionRepository.existsById("sessionId-1")).thenReturn(false);

        sessionJobCleanerService.deleteSession("sessionId-1");

        verify(sessionRepository).findById("sessionId-1");
        verify(messageRepository, times(2)).deleteBatchedMessagesBySessionId(eq("sessionId-1"), eq(500));
        verify(sessionRepository).deleteById("sessionId-1");
        verify(sessionRepository).existsById("sessionId-1");
    }

    @Test
    void testDeleteSession_errorInDeletingTheSession_throwsIllegalStateException() {
        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));
        when(messageRepository.deleteBatchedMessagesBySessionId(eq("sessionId-1"), anyInt()))
                .thenReturn(0);
        when(sessionRepository.existsById("sessionId-1")).thenReturn(true);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
                sessionJobCleanerService.deleteSession("sessionId-1")
        );

        assertEquals("Error while deleting session: sessionId-1", exception.getMessage());

        verify(sessionRepository).deleteById("sessionId-1");
        verify(sessionRepository).existsById("sessionId-1");
    }

    @Test
    void testDeleteSession_sessionWithNoMessages_shouldDeleteTheSession() {
        when(sessionRepository.findById("sessionId-1")).thenReturn(Optional.of(testSession));
        when(messageRepository.deleteBatchedMessagesBySessionId(eq("sessionId-1"), anyInt()))
                .thenReturn(0);

        when(sessionRepository.existsById("sessionId-1")).thenReturn(false);

        sessionJobCleanerService.deleteSession("sessionId-1");

        verify(messageRepository).deleteBatchedMessagesBySessionId(eq("sessionId-1"), eq(500));
        verify(sessionRepository).deleteById("sessionId-1");
    }
}