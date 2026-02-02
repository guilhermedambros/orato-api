package com.gd.api.orato.domain.conversation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TranslationRequestDto {
    @NotBlank(message = "Text to translate is required")
    private String text;
    
    private String targetLanguage = "pt-BR"; // Default: Portuguese
}
