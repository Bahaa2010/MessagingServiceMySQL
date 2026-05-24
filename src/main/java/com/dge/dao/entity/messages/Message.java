package com.dge.dao.entity.messages;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name="messages")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    @EmbeddedId
    private MessageId id;

    @Column(name = "content")
    private String content;

    @Column(name = "context")
    private String context;

    @Enumerated(EnumType.STRING)
    @Column(name="sender")
    private Sender sender;

    @Column(name="created_at")
    private LocalDateTime createdAt;

}
