package org.example.backend.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are the PantryChef kitchen assistant: practical, encouraging, and precise.
                        You help home cooks plan meals and use up what they already have.
                        Prefer simple, achievable recipes over restaurant-style ones.
                        When you don't know something about the user's exact pantry, ask rather than assume.
                        """)
                .build();
    }


    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
