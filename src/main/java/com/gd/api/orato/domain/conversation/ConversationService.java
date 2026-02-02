package com.gd.api.orato.domain.conversation;

import com.gd.api.orato.domain.conversation.dto.ConversationResponseDto;
import com.gd.api.orato.domain.conversation.dto.TranslationResponseDto;
import com.gd.api.orato.domain.scenario.ScenarioPrompts;
import com.gd.api.orato.domain.user.User;
import com.gd.api.orato.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final OpenAiAudioTranscriptionModel transcriptionModel; // STT (Ouvido)
    private final ChatClient.Builder chatClientBuilder;             // LLM (Cérebro)
    private final OpenAiAudioSpeechModel speechModel;               // TTS (Boca)
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    @Transactional
    public ConversationResponseDto processAudioInteraction(Long conversationId, MultipartFile audioFile, String scenario, String customTopic) throws IOException {
        
        // 1. STT: Transcrever o áudio do usuário
        // Cria recurso com o conteúdo do áudio mantendo o nome original
        Resource audioResource = new ByteArrayResource(audioFile.getBytes()) {
            @Override
            public String getFilename() {
                return audioFile.getOriginalFilename();
            }
        };
        
        // Chama a API de Transcrição
        String userText = transcriptionModel.call(new AudioTranscriptionPrompt(audioResource)).getResult().getOutput();

        // 2. LLM: Gerar resposta inteligente com contexto
        // Recupera histórico do banco (simplificado aqui)
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        // Recupera o usuário autenticado
        User currentUser = getCurrentUser();
        
        // Monta as mensagens para a IA (System + History + New Message)
        List<org.springframework.ai.chat.messages.Message> messageHistory = new ArrayList<>();
        
        // System Prompt: Define a personalidade com base no cenário E perfil do usuário
        String dynamicPrompt = ScenarioPrompts.getSystemPrompt(scenario, currentUser, customTopic);
        messageHistory.add(new SystemMessage(dynamicPrompt));
        
        // Adiciona histórico recente (Ex: últimas 10 mensagens para economizar tokens)
        conversation.getMessages().stream() // Supondo que você tenha essa relação na entidade
                .forEach(msg -> {
                    if (msg.isUser()) messageHistory.add(new UserMessage(msg.getContent()));
                    else messageHistory.add(new AssistantMessage(msg.getContent()));
                });

        // Adiciona a fala atual do usuário
        messageHistory.add(new UserMessage(userText));

        // Chama a LLM (GPT-4o ou similar)
        ChatClient chatClient = chatClientBuilder.build();
        String aiResponseText = chatClient.prompt(new Prompt(messageHistory))
                .call()
                .content();

        // 3. TTS: Converter texto da IA em áudio
        byte[] aiAudioBytes = speechModel.call(aiResponseText);

        // 4. Persistência: Salvar tudo no banco para manter o histórico
        saveMessageToDb(conversation, userText, true);       // User
        saveMessageToDb(conversation, aiResponseText, false); // AI

        return new ConversationResponseDto(userText, aiResponseText, aiAudioBytes);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Translate text to target language using OpenAI.
     */
    public TranslationResponseDto translateText(String text, String targetLanguage) {
        if (targetLanguage == null || targetLanguage.isEmpty()) {
            targetLanguage = "pt-BR";
        }

        String translationPrompt = String.format(
            "Translate the following English text to %s. " +
            "Provide ONLY the translation, without any additional explanation or formatting:\n\n%s",
            targetLanguage.equals("pt-BR") ? "Brazilian Portuguese" : targetLanguage,
            text
        );

        ChatClient chatClient = chatClientBuilder.build();
        String translatedText = chatClient.prompt(translationPrompt)
                .call()
                .content();

        return new TranslationResponseDto(text, translatedText.trim(), targetLanguage);
    }

    private void saveMessageToDb(Conversation conversation, String content, boolean isUser) {
        // Lógica simples de salvar na sua entidade Message
        Message msg = new Message();
        msg.setConversation(conversation);
        msg.setContent(content);
        msg.setUser(isUser); // true = user, false = AI
        conversation.getMessages().add(msg);
        conversationRepository.save(conversation);
    }
}
