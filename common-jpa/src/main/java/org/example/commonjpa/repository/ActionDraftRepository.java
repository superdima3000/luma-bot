package org.example.commonjpa.repository;

import org.example.commonjpa.entity.ActionDraft;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionDraftRepository extends JpaRepository<ActionDraft, Long> {
    ActionDraft findBySessionId(Long sessionId);
}
