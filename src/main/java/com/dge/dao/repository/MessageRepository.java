package com.dge.dao.repository;

import com.dge.dao.entity.messages.Message;
import com.dge.dao.entity.messages.MessageId;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, MessageId> {
    List<Message> findByIdSessionIdOrderByIdMessageOrderAsc(String sessionId);

    @Modifying
    @Transactional
    @Query(value = """
            DELETE FROM messages WHERE session_id = :sessionId LIMIT :batchSize
            """, nativeQuery = true)
    Integer deleteBatchedMessagesBySessionId(@Param("sessionId") String sessionId, @Param("batchSize") int batchSize);

    Page<Message> findByIdSessionId(String sessionId, Pageable pageable);
}
