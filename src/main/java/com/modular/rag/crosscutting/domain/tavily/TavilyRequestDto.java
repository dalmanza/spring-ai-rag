package com.modular.rag.crosscutting.domain.tavily;

public record TavilyRequestDto(String query, String include_answer, int maxResults) {
}
