package com.modular.rag.module.searchEngine.gateway;

import com.modular.rag.crosscutting.domain.tavily.TavilyRequestDto;
import com.modular.rag.crosscutting.domain.tavily.TavilyResponseDto;
import com.modular.rag.module.crosscutting.AppProperties;
import lombok.Builder;
import lombok.extern.log4j.Log4j2;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

@Log4j2
public class TavilyGateway implements DocumentRetriever {

    private static final String API_KEY = "TAVILY_API_KEY";

    private final RestClient restClient;
    private final int maxResults;


    private TavilyGateway(RestClient restClient, int maxResults) {
        this.restClient = restClient;
        this.maxResults = maxResults;

    }

    @Builder
    public static TavilyGateway of(RestClient.Builder restClientBuilder, int maxResults) {
        RestClient client = restClientBuilder
                .baseUrl("https://api.tavily.com/search")
                .defaultHeaders(headers ->
                        headers.setBearerAuth(System.getenv(API_KEY)))
                .build();
        return new TavilyGateway(client, maxResults);
    }


    @Override
    public List<Document> retrieve(Query query) {
        log.info("Retrieving Tavily Documents from Search Engine with query: {}", query.text());
        TavilyResponseDto response = restClient
                .post()
//                .headers(httpHeaders -> httpHeaders.setBearerAuth(System.getenv(API_KEY)))
                .body(new TavilyRequestDto(query.text(), "advanced", this.maxResults))
                .retrieve()
                .body(TavilyResponseDto.class);

        return Objects.requireNonNull(response)
                .results()
                .stream()
                .map(result -> Document
                        .builder()
                        .text(result.content())
                        .metadata("title", result.title())
                        .metadata("url", result.url())
                        .score(result.score())
                        .build())
                .toList();
    }
}
