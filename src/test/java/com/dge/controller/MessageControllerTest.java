package com.dge.controller;

import com.dge.configs.security.CorsConfig;
import com.dge.configs.security.SecurityConfig;
import com.dge.dao.entity.messages.Message;
import com.dge.dao.entity.messages.MessageId;
import com.dge.dao.entity.messages.Sender;
import com.dge.dto.MessageDto;
import com.dge.service.MessagesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MessageController.class)
@Import({SecurityConfig.class, CorsConfig.class})
@AutoConfigureMockMvc(addFilters = false)
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MessagesService messagesService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    private Message testMessage;
    private MessageDto testMessageDto;
    private MessageId testMessageId;

    @BeforeEach
    void setUp() {
        LocalDateTime dateTime = LocalDateTime.now();
        testMessageId = new MessageId();
        testMessageId.setSessionId("test-session-1");
        testMessageId.setMessageOrder(1L);

        testMessage = new Message();
        testMessage.setId(testMessageId);
        testMessage.setContent("Test Message");
        testMessage.setSender(Sender.USER);
        testMessage.setContext("test context");
        testMessage.setCreatedAt(dateTime);

        testMessageDto = new MessageDto();
        testMessageDto.setMessageOrder(1L);
        testMessageDto.setSessionId("test-session-1");
        testMessageDto.setContent("Test Message");
        testMessageDto.setSender(Sender.USER);
        testMessageDto.setContext("test context");
        testMessageDto.setCreatedAt(dateTime);
    }

    @Test
    void testSaveMessage_validInput_successful() throws Exception {
        when(messagesService.saveMessage(any(MessageDto.class))).thenReturn(testMessageDto);

        String requestJson = """
            {
                "id": {
                    "sessionId": "test-session-1",
                    "messageOrder": 1
                },
                "content": "Test Message",
                "context" : "test context",
                "sender": "USER"
            }
            """;

        mockMvc.perform(post("/api/messages/saveMessage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value("test-session-1"))
                .andExpect(jsonPath("$.messageOrder").value(1))
                .andExpect(jsonPath("$.content").value("Test Message"))
                .andExpect(jsonPath("$.sender").value("USER"))
                .andExpect(jsonPath("$.context").value("test context"));
    }

    @Test
    void testFetchMessagesBySessionId_withPageNumberAndSize_successful() throws Exception {
        Page<MessageDto> messagePage = new PageImpl<>(
                List.of(testMessageDto),
                PageRequest.of(0, 20),
                1
        );

        when(messagesService.fetchMessagesBySessionId(eq("test-session-1"), eq(0), eq(20)))
                .thenReturn(messagePage);

        mockMvc.perform(get("/api/messages/fetchMessagesBySessionId/{sessionId}", "test-session-1")
                        .param("pageNumber", "0")
                        .param("pageSize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].sessionId").value("test-session-1"))
                .andExpect(jsonPath("$.content[0].content").value("Test Message"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void testFetchMessagesBySessionId_withoutPageNumberAndSize_successful() throws Exception {
        Page<MessageDto> messagePage = new PageImpl<>(List.of(testMessageDto));

        when(messagesService.fetchMessagesBySessionId(eq("test-session-1"), eq(0), eq(20)))
                .thenReturn(messagePage);

        mockMvc.perform(get("/api/messages/fetchMessagesBySessionId/{sessionId}", "test-session-1"))
                .andExpect(status().isOk());
    }
}