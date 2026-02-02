package com.gd.api.orato.domain.conversation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    // O Spring Data JPA já fornece automaticamente:
    // save(), findById(), delete(), findAll(), etc.
    
    // Se precisar buscar conversas recentes de um usuário específico no futuro:
    // List<Conversation> findByUserIdOrderByCreatedAtDesc(Long userId);
}
