package com.modular.rag.module.searchEngine.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.modular.rag.crosscutting.domain.LlmRequestDto;
import com.modular.rag.module.searchEngine.usecase.SearchEngineService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/search-engine")
@RequiredArgsConstructor
public class SearchEngineController {

    private final SearchEngineService searchEngineService;

    @PostMapping
    public Flux<String> postMethodName(@RequestBody LlmRequestDto request) {
        return searchEngineService.stream(request.question());
    }
}
