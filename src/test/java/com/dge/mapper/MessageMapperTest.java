package com.dge.mapper;

import com.dge.dao.entity.messages.Message;
import com.dge.dao.entity.messages.MessageId;
import com.dge.dao.entity.messages.Sender;
import com.dge.dto.MessageDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MessageMapperTest {

    private MessageMapper messageMapper;
    private Message testMessage;
    private MessageDto testMessageDto;
    private MessageId testMessageId;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        messageMapper = new MessageMapper();
        
        testMessageId = new MessageId();
        testMessageId.setSessionId("sessionId-1");
        testMessageId.setMessageOrder(5L);

        testMessage = new Message();
        testMessage.setId(testMessageId);
        testMessage.setContent("Test message");
        testMessage.setContext("Test context");
        testMessage.setSender(Sender.USER);
        testMessage.setCreatedAt(LocalDateTime.now().minusMinutes(10));

        testMessageDto = new MessageDto();
        testMessageDto.setSessionId("sessionId-1");
        testMessageDto.setMessageOrder(5L);
        testMessageDto.setContent("Test message");
        testMessageDto.setContext("Test context");
        testMessageDto.setSender(Sender.USER);
        testMessageDto.setCreatedAt(LocalDateTime.now().minusMinutes(10));
    }

    @Test
    void testToDto_shouldMapCorrectly() {
        MessageDto result = messageMapper.toDto(testMessage);

        assertNotNull(result);
        assertEquals("sessionId-1", result.getSessionId());
        assertEquals(5L, result.getMessageOrder());
        assertEquals("Test message", result.getContent());
        assertEquals("Test context", result.getContext());
        assertEquals(Sender.USER, result.getSender());
        assertNotNull(result.getCreatedAt());
    }

    @Test
    @DisplayName("toDto should handle null MessageId gracefully")
    void testToDto_withNullMessageId() {
        testMessage.setId(null);

        MessageDto result = messageMapper.toDto(testMessage);

        assertNotNull(result);
        assertNull(result.getSessionId());
        assertNull(result.getMessageOrder());
    }

    @Test
    void testFromDto_fullBody_shouldMapCorrectly() {
        Message result = messageMapper.fromDto(testMessageDto);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("sessionId-1", result.getId().getSessionId());
        assertEquals(5L, result.getId().getMessageOrder());
        assertEquals("Test message", result.getContent());
        assertEquals("Test context", result.getContext());
        assertEquals(Sender.USER, result.getSender());
    }

    @Test
    void testFromDto_withNullValues_shouldMapCorrectly() {
        MessageDto dto = new MessageDto();
        dto.setSessionId("session-1");
        dto.setMessageOrder(1L);

        Message result = messageMapper.fromDto(dto);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("session-1", result.getId().getSessionId());
        assertEquals(1L, result.getId().getMessageOrder());
        assertNull(result.getContent());
        assertNull(result.getContext());
        assertNull(result.getSender());
    }
}