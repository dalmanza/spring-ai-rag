package com.modular.rag.module.searchEngine.usecase;

import com.modular.rag.module.crosscutting.AiService;
import com.modular.rag.module.searchEngine.gateway.TavilyGateway;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Service
public class SearchEngineService implements AiService {

    private final ChatClient chatClient;
    

    public SearchEngineService(ChatClient.Builder chatClientBuilder, RestClient.Builder restClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(
                        RetrievalAugmentationAdvisor
                                .builder()
//                                .queryTransformers(
//                                            RewriteQueryTransformer
//                                                    .builder()
//                                                    .chatClientBuilder(chatClientBuilder.clone())
//                                                    .targetSearchSystem("web search engine")
//                                                    .build()
//                                )
                                .documentRetriever(TavilyGateway
                                        .builder()
                                        .maxResults(10)
                                        .restClientBuilder(restClientBuilder)
                                        .build()
                                )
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
