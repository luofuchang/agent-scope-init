package com.as.agentscopeinit.config;

import io.agentscope.core.model.OpenAIChatModel;
import org.springframework.stereotype.Service;

@Service
public class ModelFactory {

    public OpenAIChatModel createModel(String modelName) {
        return OpenAIChatModel.builder()
                .baseUrl(System.getProperty("HK_BASE_URL"))
                .apiKey(System.getProperty("HK_API_KEY"))
                .modelName(modelName)
                .build();
    }
}
