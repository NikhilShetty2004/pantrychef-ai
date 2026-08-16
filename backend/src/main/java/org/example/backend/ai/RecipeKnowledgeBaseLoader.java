package org.example.backend.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Ingests a small seed set of recipes into the vector store on startup so the
 * chat assistant has a real knowledge base to retrieve from (RAG), instead of
 * relying purely on the base model's memorized recipes.
 */
@Component
public class RecipeKnowledgeBaseLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RecipeKnowledgeBaseLoader.class);

    private final VectorStore vectorStore;
    private final Resource seedResource;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public RecipeKnowledgeBaseLoader(VectorStore vectorStore, ResourceLoader resourceLoader) {
        this.vectorStore = vectorStore;
        this.seedResource = resourceLoader.getResource("classpath:recipes-seed.json");
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try (InputStream in = seedResource.getInputStream()) {
            List<Map<String, String>> recipes = jsonMapper.readValue(in, List.class);
            List<Document> documents = recipes.stream()
                    .map(r -> new Document(
                            r.get("content"),
                            Map.of("title", r.get("title"), "tags", r.get("tags"))
                    ))
                    .toList();
            vectorStore.add(documents);
            log.info("Loaded {} recipes into the vector store for RAG.", documents.size());
        } catch (Exception e) {
            log.warn("Could not load recipe knowledge base (Ollama embedding model reachable?): {}",
                    e.getMessage());
        }
    }
}
