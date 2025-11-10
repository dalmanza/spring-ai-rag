package com.modular.rag.module.crosscutting;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mcp.client.stdio.connections.tavily-search.env")
public class AppProperties {

    @Value("${TAVILY_API_KEY}")
    public String tavilyApiKey;

}
