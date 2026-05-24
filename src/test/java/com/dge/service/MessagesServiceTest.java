package com.dge.service;

import com.dge.dao.entity.messages.Message;
import com.dge.dao.entity.messages.Sender;
import com.dge.dao.entity.messages.MessageId;
import com.dge.dao.repository.MessageRepository;
import com.dge.dto.MessageDto;
import com.dge.mapper.MessageMapper;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessagesServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private SessionService sessionService;

    @Mock
    private MessageMapper messageMapper;

    @InjectMocks
    private MessagesService messagesService;

    private Message testMessage;
    private MessageDto testMessageDto;
    private MessageId testMessageId;

    @BeforeEach
    void setUp() {
        LocalDateTime dateTime = LocalDateTime.now();
        testMessageId = new MessageId();
        testMessageId.setSessionId("sessionId-1");
        testMessageId.setMessageOrder(1L);

        testMessage = new Message();
        testMessage.setId(testMessageId);
        testMessage.setContent("Test message content");
        testMessage.setSender(Sender.USER);
        testMessage.setContext("test context");
        testMessage.setCreatedAt(dateTime);

        testMessageDto = new MessageDto();
        testMessageDto.setMessageOrder(1L);
        testMessageDto.setSessionId("sessionId-1");
        testMessageDto.setContent("Test message content");
        testMessageDto.setSender(Sender.USER);
        testMessageDto.setContext("test context");
        testMessageDto.setCreatedAt(dateTime);
    }

    @Test
    void testSaveMessage_successfulInput_expectSameMessageDetailsFromRepository() {
        when(messageMapper.fromDto(any(MessageDto.class))).thenReturn(testMessage);
        when(messageMapper.toDto(any(Message.class))).thenReturn(testMessageDto);
        when(messageRepository.save(any(Message.class))).thenReturn(testMessage);

        MessageDto result = messagesService.saveMessage(testMessageDto);

        assertNotNull(result);
        assertEquals("sessionId-1", result.getSessionId());
        assertEquals("Test message content", result.getContent());

        verify(messageRepository).save(any(Message.class));
        verifyNoInteractions(sessionService);
    }

    @Test
    void testFetchMessagesBySessionId_validInput_resultShouldBeOrderedByMessageOrder() {
        Page<Message> expectedPage = new PageImpl<>(List.of(testMessage));

        when(sessionService.isSessionDeleted("sessionId-1")).thenReturn(false);
        when(messageRepository.findByIdSessionId(eq("sessionId-1"), any(Pageable.class)))
                .thenReturn(expectedPage);

        when(messageMapper.toDto(any(Message.class))).thenReturn(testMessageDto);

        Page<MessageDto> result = messagesService.fetchMessagesBySessionId("sessionId-1", 0, 20);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test message content", result.getContent().get(0).getContent());

        verify(sessionService).isSessionDeleted("sessionId-1");
        verify(messageRepository).findByIdSessionId(eq("sessionId-1"), argThat(pageable ->
                pageable.getPageNumber() == 0 &&
                        pageable.getPageSize() == 20 &&
                        pageable.getSort().getOrderFor("id.messageOrder") != null &&
                        pageable.getSort().getOrderFor("id.messageOrder").getDirection() == Sort.Direction.ASC
        ));
    }

    @Test
    void testFetchMessagesBySessionId_forDeletedSession_throwEntityNotFoundExcption() {
        when(sessionService.isSessionDeleted("sessionId-1")).thenReturn(true);

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () ->
                messagesService.fetchMessagesBySessionId("sessionId-1", 0, 20)
        );

        assertEquals("Cannot get messages for deleted/non-existing session: sessionId-1", exception.getMessage());

        verify(sessionService).isSessionDeleted("sessionId-1");
        verifyNoInteractions(messageRepository);
    }

    @Test
    void testFetchMessagesBySessionId_differentPagesAndBatches_shouldReturnResults() {
        Page<Message> expectedPage = new PageImpl<>(List.of(testMessage));

        when(sessionService.isSessionDeleted("sessionId-1")).thenReturn(false);
        when(messageRepository.findByIdSessionId(eq("sessionId-1"), any(Pageable.class)))
                .thenReturn(expectedPage);

        Page<MessageDto> result = messagesService.fetchMessagesBySessionId("sessionId-1", 2, 50);

        assertNotNull(result);

        verify(messageRepository).findByIdSessionId(eq("sessionId-1"), argThat(pageable ->
                pageable.getPageNumber() == 2 && pageable.getPageSize() == 50
        ));
    }
}