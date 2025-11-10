package com.modular.rag.module.vectors.api;

import com.modular.rag.crosscutting.domain.LlmRequestDto;
import com.modular.rag.module.vectors.usecase.VectorStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/vector-store")
@RequiredArgsConstructor
public class VectorStoreApi {

    private final VectorStoreService vectorStoreService;

    @PostMapping
    public Flux<String> vectorStore(@RequestBody LlmRequestDto request) {
        return vectorStoreService.stream(request.question());
    }

}
