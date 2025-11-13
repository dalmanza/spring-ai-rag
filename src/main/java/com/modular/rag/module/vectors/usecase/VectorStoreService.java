package com.modular.rag.module.vectors.usecase;

import com.modular.rag.module.crosscutting.AiService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Service
public class VectorStoreService implements AiService {

    private final ChatClient chatClient;

    public VectorStoreService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {

        PromptTemplate withContext = PromptTemplate.builder()
                .template("""
                        You are helpful and truthful.
                        Use the CONTEXT below to answer the USER question. Cite if relevant.
                        
                        CONTEXT:
                        {context}
                        
                        USER:
                        {query}
                        """)
                .build();

        PromptTemplate emptyContext = PromptTemplate.builder()
                .template("""
                        You are helpful and truthful.
                        No external context is provided. Answer from your general knowledge. Do not fabricate.
                        
                        USER:
                        {query}
                        """)
                .build();

        VectorStoreDocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(7)
                .build();

        var augmenter = ContextualQueryAugmenter.builder()
                .allowEmptyContext(true)
                .promptTemplate(withContext)
                .emptyContextPromptTemplate(emptyContext)
                .build();

        RewriteQueryTransformer queryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(chatClientBuilder.clone())
                .targetSearchSystem("knowledge repository")
                .build();

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                Be concise and accurate.
                If you receive CONTEXT, ground the answer in it and cite when relevant.
                If no CONTEXT is provided, answer from general knowledge without fabricating.
                """)
                .defaultAdvisors(
                        RetrievalAugmentationAdvisor
                                .builder()
                                .queryTransformers(queryTransformer)
                                .queryAugmenter(augmenter)
                                .documentRetriever(retriever)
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
