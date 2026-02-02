package com.gd.api.orato.config;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gd.api.orato.domain.conversation.Conversation;
import com.gd.api.orato.domain.conversation.ConversationRepository;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(ConversationRepository repository) {
        return args -> {
            // Verifica se o banco já tem dados
            if (repository.count() == 0) {
                // Cria a Conversa ID 1 automaticamente
                Conversation c = new Conversation();
                repository.save(c); 
                System.out.println("✅ Conversa ID 1 criada automaticamente para testes!");
            }
        };
    }
}
