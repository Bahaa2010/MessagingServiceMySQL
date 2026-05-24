package com.dge.mapper;

import com.dge.dao.entity.sessions.Session;
import com.dge.dto.SessionDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SessionMapper {
    ObjectMapper objectMapper;

    public SessionMapper(ObjectMapper objectMapper){
        this.objectMapper = objectMapper;
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    }
    public SessionDto toDto(Session session){
        return objectMapper.convertValue(session, SessionDto.class);
    }
    public Session fromDto(SessionDto sessionDto){
        return objectMapper.convertValue(sessionDto, Session.class);
    }
}
