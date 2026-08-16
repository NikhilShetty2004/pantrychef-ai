package org.example.backend.ai;

import org.example.backend.repository.PantryItemRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.stream.Collectors;

@Service
public class ChefAssistantService {

    private final ChatClient chatClient;
    private final QuestionAnswerAdvisor questionAnswerAdvisor;
    private final PantryItemRepository pantryItemRepository;

    public ChefAssistantService(ChatClient chatClient, VectorStore vectorStore,
                                PantryItemRepository pantryItemRepository) {
        this.chatClient = chatClient;
        this.questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore).build();
        this.pantryItemRepository = pantryItemRepository;
    }

    /**
     * Streams the assistant's reply token-by-token. Grounded on two sources:
     * 1) the recipe knowledge base (via the QuestionAnswerAdvisor / vector store RAG)
     * 2) the user's current live pantry (injected directly as context, since it
     *    changes far too often to be worth embedding).
     */
    public Flux<String> streamReply(String userMessage) {
        String pantryContext = pantryItemRepository.findAll().stream()
                .map(p -> "%s (%s %s)".formatted(p.getName(), p.getQuantity(), p.getUnit()))
                .collect(Collectors.joining(", "));

        String systemContext = pantryContext.isBlank()
                ? "The user's pantry is currently empty."
                : "The user's current pantry contains: " + pantryContext + ". " +
                  "Prefer suggestions that use these items.";

        return chatClient.prompt()
                .system(systemContext)
                .user(userMessage)
                .advisors(questionAnswerAdvisor)
                .stream()
                .content();
    }
}
