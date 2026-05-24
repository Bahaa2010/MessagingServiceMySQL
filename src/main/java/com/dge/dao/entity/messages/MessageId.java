package com.dge.dao.entity.messages;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;

@Data
@Embeddable
public class MessageId implements Serializable {

    @Column(name="session_id")
    private String sessionId;

    @Column(name="message_order")
    private Long messageOrder;
}
