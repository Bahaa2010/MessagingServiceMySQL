package com.dge.dto;

import com.dge.dao.entity.messages.Sender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {

    private String sessionId;

    private Long messageOrder;

    private String content;

    private String context;

    private Sender sender;

    private LocalDateTime createdAt;
}
