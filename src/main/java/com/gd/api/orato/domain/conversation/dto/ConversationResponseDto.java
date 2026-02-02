package com.gd.api.orato.domain.conversation.dto;

public record ConversationResponseDto(
    String userTranscription, // O que você falou (para você conferir se ele entendeu)
    String aiResponseText,    // O texto da resposta da IA
    byte[] aiAudioData        // O áudio da resposta (para tocar no front)
) {}
