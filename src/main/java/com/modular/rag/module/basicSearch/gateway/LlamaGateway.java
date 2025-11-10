package com.modular.rag.module.basicSearch.gateway;

import com.modular.rag.crosscutting.domain.tavily.TavilyRequestDto;
import com.modular.rag.crosscutting.domain.tavily.TavilyResponseDto;
import lombok.Builder;
import lombok.extern.log4j.Log4j2;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.web.client.RestClient;

import java.util.List;

@Log4j2
public class LlamaGateway implements DocumentRetriever {

    private final RestClient restClient;
    private final int maxResults;


    private LlamaGateway(RestClient restClient, int maxResults) {
        this.restClient = restClient;
        this.maxResults = maxResults;

    }

    @Builder
    public static LlamaGateway of(RestClient.Builder restClientBuilder, int maxResults) {
        RestClient client = restClientBuilder
                .baseUrl("http://localhost:8080/search-engine")
                .build();
        return new LlamaGateway(client, maxResults);
    }


    @Override
    public List<Document> retrieve(Query query) {
        OllamaApi.ChatRequest.Builder request = OllamaApi
                .ChatRequest
                .builder("llama3.1")
                .stream(Boolean.FALSE)
                .messages(List.of(OllamaApi.Message
                        .builder(OllamaApi.Message.Role.USER)
                        .content(query.text())
                        .build()));
        OllamaApi.ChatResponse response = restClient
                .post()
                .body(request)
                .retrieve()
                .body(OllamaApi.ChatResponse.class);

        log.info(response.toString());

        return List.of(
                Document.builder()
                        .text(response.message().content())
                        .build());
    }
}
