package com.modular.rag.module.vectors.usecase;

import com.modular.rag.module.crosscutting.AiService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Service
public class VectorStoreService implements AiService {

    private final ChatClient chatClient;

    public VectorStoreService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(
                        RetrievalAugmentationAdvisor
                                .builder()
                                .documentRetriever(
                                        VectorStoreDocumentRetriever.builder()
                                                .vectorStore(vectorStore)
                                                .similarityThreshold(0.5)
                                                .topK(3)
                                                .build())
                                .build()
                )
                .build();
    }

    @Override
    public String chat(String query) {
        return chatClient
                .prompt()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, UUID.randomUUID()))
                .user(query)
                .call()
                .content();
    }

    @Override
    public Flux<String> stream(String query) {
        return chatClient
                .prompt()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, UUID.randomUUID()))
                .user(query)
                .stream()
                .content();
    }
}
