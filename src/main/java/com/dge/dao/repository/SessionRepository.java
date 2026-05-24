package com.dge.dao.repository;

import com.dge.dao.entity.sessions.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, String> {

    Page<Session> findByUserIdAndIsDeletedFalse(String userId, Pageable pageable);

}
