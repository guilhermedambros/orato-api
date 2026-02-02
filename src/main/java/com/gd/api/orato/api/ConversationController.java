package com.gd.api.orato.api;

import com.gd.api.orato.domain.conversation.dto.TranslationRequestDto;
import com.gd.api.orato.domain.conversation.dto.TranslationResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.gd.api.orato.domain.conversation.ConversationService;
import com.gd.api.orato.domain.conversation.dto.ConversationResponseDto;

import java.io.IOException;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // TOOD: Ajustar para o domínio correto em produção
public class ConversationController {

    private final ConversationService conversationService;

    // Exemplo: POST /api/conversations/1/talk?scenario=interview&topic=Python development
    @PostMapping(value = "/{conversationId}/talk", consumes = "multipart/form-data")
    public ResponseEntity<ConversationResponseDto> talkToAi(
            @PathVariable Long conversationId,
            @RequestParam("audio") MultipartFile audio,
            @RequestParam(value = "scenario", defaultValue = "daily") String scenario,
            @RequestParam(value = "topic", required = false) String topic
    ) {
        try {
            var response = conversationService.processAudioInteraction(conversationId, audio, scenario, topic);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // Endpoint auxiliar para criar uma nova conversa
    @PostMapping
    public ResponseEntity<Long> startNewConversation() {
        // Aqui você chamaria um service para criar a entidade Conversation no banco
        // return ResponseEntity.ok(newConversationId);
        return ResponseEntity.ok(1L); // Mock temporário
    }

    // Endpoint para traduzir texto
    @PostMapping("/translate")
    public ResponseEntity<TranslationResponseDto> translateText(@Valid @RequestBody TranslationRequestDto request) {
        TranslationResponseDto translation = conversationService.translateText(
            request.getText(),
            request.getTargetLanguage()
        );
        return ResponseEntity.ok(translation);
    }
}
