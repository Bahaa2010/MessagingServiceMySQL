package com.dge.service;

import com.dge.dao.repository.MessageRepository;
import com.dge.dto.MessageDto;
import com.dge.mapper.MessageMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;


@Service
@Log4j2
@AllArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class MessagesService {

    MessageRepository messageRepository;
    SessionService sessionService;
    MessageMapper messageMapper;

    public MessageDto saveMessage(@RequestBody MessageDto message) {
        return messageMapper.toDto(messageRepository.save(messageMapper.fromDto(message)));
    }


    public Page<MessageDto> fetchMessagesBySessionId(@NonNull String sessionId, @NonNull Integer pageNumber, @NonNull Integer pageSize) {
        if (sessionService.isSessionDeleted(sessionId)) {
            throw new EntityNotFoundException("Cannot get messages for deleted/non-existing session: " + sessionId);
        }
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id.messageOrder").ascending());
        return messageRepository.findByIdSessionId(sessionId, pageable).map(messageMapper::toDto);
    }

}
