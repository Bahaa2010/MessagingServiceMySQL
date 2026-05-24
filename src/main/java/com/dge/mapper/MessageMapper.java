package com.dge.mapper;

import com.dge.dao.entity.messages.Message;
import com.dge.dao.entity.messages.MessageId;
import com.dge.dto.MessageDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class MessageMapper {


    public MessageDto toDto(@NonNull Message message) {

        MessageDto dto =  MessageDto.builder().content(message.getContent()).createdAt(message.getCreatedAt()).context(message.getContext()).sender(message.getSender()).build();
        if(Objects.nonNull(message.getId())){
            dto.setSessionId(message.getId().getSessionId());
            dto.setMessageOrder(message.getId().getMessageOrder());
        }
        return dto;
    }

    public Message fromDto(@NonNull MessageDto dto) {
        Message message = Message.builder().sender(dto.getSender()).content(dto.getContent()).context(dto.getContext()).createdAt(dto.getCreatedAt()).build();
        MessageId messageId = new MessageId();
            messageId.setMessageOrder(dto.getMessageOrder());
        messageId.setSessionId(dto.getSessionId());
        message.setId(messageId);

        return message;
    }
}
