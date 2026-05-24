package com.dge.controller;

import com.dge.dao.entity.sessions.Session;
import com.dge.dto.SessionDto;
import com.dge.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.NotEmpty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/sessions")
@Log4j2
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SessionController {

    SessionService sessionService;

    @GetMapping("/loadSessions/{userId}")
    @Operation(summary = "Get user's session", description = "Load user's session in paged manner, default 10 sessions at a time")
    ResponseEntity<Page<SessionDto>> getUserSessions(@PathVariable String userId, @RequestParam(defaultValue = "0") Integer pageNumber, @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("Getting sessions for user: {}", userId);
        return ResponseEntity.ok().body(sessionService.getUserSessions(userId, pageNumber, pageSize));
    }

    @PostMapping("/renameSession/{sessionId}")
    @Operation(summary = "Rename session tile", description = "Rename session title with new value, last modified date will be updated.")
    public ResponseEntity<SessionDto> renameSessionTitle(@PathVariable String sessionId, @NotEmpty @RequestParam String newTitle) {
        log.info("Received request to change title for session with SessionId {} and new title {}", sessionId, newTitle);

        return ResponseEntity.ok().body(sessionService.renameSessionTitle(sessionId, newTitle));
    }

    @PostMapping("/modifyFavoriateFlag/{sessionId}")
    @Operation(summary = "Modify favorite flag", description = "Modify favorite flag value for session as per request")
    public ResponseEntity<SessionDto> modifySessionFavoriteFlag(@PathVariable String sessionId, @NonNull @RequestParam Boolean isFavorite) {
        log.info("Renaming the session with SessionId {} and favoriate flag value: {}", sessionId, isFavorite);
        return ResponseEntity.ok().body(sessionService.modifySessionFavoriteFlag(sessionId, isFavorite));
    }

    @PostMapping("/save")
    @Operation(summary = "Save session", description = "Create new session as per chat service request")
    public ResponseEntity<SessionDto> createSession(@RequestBody SessionDto session) {
        log.info("Saving session: {}", session);
        return ResponseEntity.ok().body(sessionService.createSession(session));
    }

    @DeleteMapping("/deleteSession/{sessionId}")
    @Operation(summary = "delete session", description = "Delete session for requested session Id, this is a background service, once requested the session will be marked for deletion" +
            " and backend job will carry out the deletion for session and all its messages. Once session marked for deletion it will be treated as deleted and API will not have access to it")
    public ResponseEntity<String> deleteSession(@PathVariable String sessionId) {
        sessionService.deleteSession(sessionId);
        return ResponseEntity.accepted().body("Delete job is triggered for session: " + sessionId);
    }


}
