package com.dge.controller;

import com.dge.dto.MessageDto;
import com.dge.service.MessagesService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/messages")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Log4j2
public class MessageController {

    MessagesService messagesService;

    @Operation(summary = "Store message to sessionId", description = "Store a message and link it to session, the session must be stored first before storing any message")
    @PostMapping("/saveMessage")
    public ResponseEntity<MessageDto> saveMessage(@RequestBody MessageDto message) {
        log.info("Sending message: {}", message);
        return ResponseEntity.ok().body(messagesService.saveMessage(message));
    }

    @Operation(summary = "Find messages for specific session", description = "Load session messages if the session is not deleted, the result will be paged, sender must specify which page and the batch size")
    @GetMapping("/fetchMessagesBySessionId/{sessionId}")
    public ResponseEntity<Page<MessageDto>> fetchMessagesBySessionId(@PathVariable String sessionId, @RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(messagesService.fetchMessagesBySessionId(sessionId, pageNumber, pageSize));
    }


}
