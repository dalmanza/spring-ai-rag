package com.modular.rag.module.crosscutting;

import reactor.core.publisher.Flux;

public interface AiService {

    String chat(String query);

    default Flux<String> stream(String query) {
        return Flux.empty();
    }
}
