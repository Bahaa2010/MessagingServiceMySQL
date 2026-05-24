package com.dge.mapper;

import com.dge.dao.entity.sessions.Session;
import com.dge.dto.SessionDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SessionMapperTest {

    private SessionMapper sessionMapper;
    private Session testSession;
    private SessionDto testSessionDto;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        sessionMapper = new SessionMapper(objectMapper);
        
        testSession = new Session();
        testSession.setId("sessionId1");
        testSession.setUserId("user-1");
        testSession.setTitle("Chat Title");
        testSession.setIsFavorite(true);
        testSession.setCreatedAt(LocalDateTime.now().minusDays(2));
        testSession.setModifiedAt(LocalDateTime.now().minusHours(5));
        testSession.setIsDeleted(false);

        // Test DTO
        testSessionDto = new SessionDto();
        testSessionDto.setId("sessionId1");
        testSessionDto.setUserId("user-1");
        testSessionDto.setTitle("Chat Title");
        testSessionDto.setIsFavorite(true);
        testSessionDto.setCreatedAt(LocalDateTime.now().minusDays(2));
        testSessionDto.setModifiedAt(LocalDateTime.now().minusHours(5));
        testSessionDto.setIsDeleted(false);
    }

    @Test
    void testToDto_shouldMapCorrectly() {
        SessionDto result = sessionMapper.toDto(testSession);

        assertNotNull(result);
        assertEquals("sessionId1", result.getId());
        assertEquals("user-1", result.getUserId());
        assertEquals("Chat Title", result.getTitle());
        assertTrue(result.getIsFavorite());
        assertFalse(result.getIsDeleted());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getModifiedAt());
    }

    @Test
    void testFromDto_shouldMapCorrectly() {
        Session result = sessionMapper.fromDto(testSessionDto);

        assertNotNull(result);
        assertEquals("sessionId1", result.getId());
        assertEquals("user-1", result.getUserId());
        assertEquals("Chat Title", result.getTitle());
        assertTrue(result.getIsFavorite());
        assertFalse(result.getIsDeleted());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getModifiedAt());
    }

    @Test
    void testToDto_withNullEntity() {
        SessionDto result = sessionMapper.toDto(null);
        assertNull(result);
    }

    @Test
    void testFromDto_withNullDto() {
        Session result = sessionMapper.fromDto(null);
        assertNull(result);
    }

    @Test
    void testMapping_preservesDateTimeFields() {
        LocalDateTime created = LocalDateTime.of(2026, 5, 20, 10, 30);
        LocalDateTime modified = LocalDateTime.of(2026, 5, 24, 15, 15);

        testSession.setCreatedAt(created);
        testSession.setModifiedAt(modified);

        SessionDto dto = sessionMapper.toDto(testSession);

        assertEquals(created, dto.getCreatedAt());
        assertEquals(modified, dto.getModifiedAt());
    }
}