package com.gd.api.orato.domain.conversation;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // O texto da mensagem. 
    // Importante: columnDefinition = "TEXT" permite textos longos (maiores que 255 chars)
    // No PostgreSQL isso vira o tipo 'text'.
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    // true = Usuário falou / false = IA falou
    @Column(name = "is_user", nullable = false)
    private boolean isUser;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Relacionamento Many-to-One: Muitas mensagens pertencem a uma conversa
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
