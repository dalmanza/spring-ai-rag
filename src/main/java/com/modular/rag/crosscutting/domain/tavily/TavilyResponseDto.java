package com.modular.rag.crosscutting.domain.tavily;

import java.util.List;

public record TavilyResponseDto(List<Result> results) {
    public record Result(String title, String url, String content, Double score){}
}
