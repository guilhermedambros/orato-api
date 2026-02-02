package com.gd.api.orato.domain.conversation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TranslationResponseDto {
    private String originalText;
    private String translatedText;
    private String targetLanguage;
}
