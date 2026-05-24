package com.dge.jobs;

import com.dge.dao.entity.sessions.Session;
import com.dge.dao.repository.MessageRepository;
import com.dge.dao.repository.SessionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Log4j2
public class SessionJobCleanerService {

    SessionRepository sessionRepository;
    MessageRepository messageRepository;

    private static final Integer BATCH_SIZE = 500;

    @Async
    public void deleteSession(final String sessionId) {
        if (isSessionNotEligibleToBeDeleted(sessionId)) return;
        // Delete messages first
        deleteSessionMessages(sessionId);
        sessionRepository.deleteById(sessionId);
        if (sessionRepository.existsById(sessionId)) {
            throw new IllegalStateException("Error while deleting session: " + sessionId);
        }
        log.info("Successfully deleted session: {}", sessionId);
    }

    private boolean isSessionNotEligibleToBeDeleted(String sessionId) {
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (Objects.isNull(session)) {
            log.error("No session with ID: {} is stored in the DB to be deleted", sessionId);
            return true;
        }
        if (!session.getIsDeleted()) {
            log.error("Session: {} is not marked for deletion.", sessionId);
            return true;
        }
        return false;
    }

    private void deleteSessionMessages(String sessionId) {
        Long totalDeletedMessages = 0l;
        while (true) {
            Integer deleteMessages = messageRepository.deleteBatchedMessagesBySessionId(sessionId, BATCH_SIZE);
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (deleteMessages == 0 || deleteMessages < BATCH_SIZE) {
                break;
            }
            totalDeletedMessages += deleteMessages;
            log.info("Deleting {} messages for session {}, total deleted messages: {}", deleteMessages, sessionId, totalDeletedMessages);
        }
    }

}
