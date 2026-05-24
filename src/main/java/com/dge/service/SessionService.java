package com.dge.service;

import com.dge.dto.SessionDto;
import com.dge.jobs.SessionJobCleanerService;
import com.dge.dao.entity.sessions.Session;
import com.dge.dao.repository.SessionRepository;
import com.dge.mapper.SessionMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Log4j2
public class SessionService {

    SessionRepository sessionRepository;
    SessionJobCleanerService sessionJobCleanerService;
    SessionMapper sessionMapper;

    public Page<SessionDto> getUserSessions(@NonNull String userId, @NonNull Integer pageNumber, @NonNull Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("createdAt").descending());
        return   sessionRepository.findByUserIdAndIsDeletedFalse(userId, pageable).map(sessionMapper::toDto);
    }

    public SessionDto modifySessionFavoriteFlag(@NonNull String sessionId, @NonNull Boolean isFavorite) {
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (Objects.isNull(session)) {
            String errorMessage = String.format("There is no session found for the provided session %s", sessionId);
            log.error(errorMessage);
            throw new EntityNotFoundException(errorMessage);
        }

        if (!isFavorite.equals(session.getIsFavorite())) {
            log.info("Updating favorite flag ");
            session.setIsFavorite(isFavorite);
            return sessionMapper.toDto(sessionRepository.save(session));
        }
        return sessionMapper.toDto(session);
    }

    public SessionDto renameSessionTitle(String sessionId, String title) {
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (Objects.isNull(session)) {
            String errorMessage = String.format("There is no session found for the provided session %s", sessionId);
            log.error(errorMessage);
            throw new EntityNotFoundException(errorMessage);
        }
        String oldTitle = session.getTitle();
        session.setTitle(title);
        Session modifiedSession = sessionRepository.save(session);
        log.info("Successfully renamed the title for session with id: {}, from: {} to: {}", sessionId, oldTitle, title);
        return sessionMapper.toDto(modifiedSession);
    }

    public SessionDto createSession(SessionDto session) {
        if (sessionRepository.existsById(session.getId())) {
            throw new IllegalStateException(String.format("Session with id: %s is already in the DB", session.getId()));
        }

        return sessionMapper.toDto(sessionRepository.save(sessionMapper.fromDto(session)));
    }

    public Boolean isSessionDeleted(String sessionId) {
        Session session = sessionRepository.findById(sessionId).orElse(null);
        return Objects.isNull(session) || BooleanUtils.isTrue(session.getIsDeleted());
    }

    public void deleteSession(String sessionId) {
        Session session = sessionRepository.findById(sessionId).orElseThrow(() -> new EntityNotFoundException("Session not found in DB for: " + sessionId));
        session.setIsDeleted(true);
        sessionRepository.save(session);
        sessionJobCleanerService.deleteSession(sessionId);
    }
}
