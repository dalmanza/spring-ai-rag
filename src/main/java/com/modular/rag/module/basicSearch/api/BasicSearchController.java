package com.modular.rag.module.basicSearch.api;

import com.modular.rag.crosscutting.domain.LlmRequestDto;
import com.modular.rag.module.basicSearch.usecase.BasicSearchService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/basic-search")
public class BasicSearchController {

    private final BasicSearchService basicSearchService;

    public BasicSearchController(BasicSearchService basicSearchService) {
        this.basicSearchService = basicSearchService;
    }

    @PostMapping
    public Flux<String> postMethodName(@RequestBody LlmRequestDto request) {
        return basicSearchService.stream(request.question());
    }
}
