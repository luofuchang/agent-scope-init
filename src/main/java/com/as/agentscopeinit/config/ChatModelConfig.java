package com.as.agentscopeinit.config;

import io.agentscope.core.formatter.dashscope.DashScopeChatFormatter;
import io.agentscope.core.formatter.ollama.OllamaChatFormatter;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.OllamaChatModel;
import io.agentscope.core.model.ollama.OllamaOptions;
import io.agentscope.core.model.ollama.ThinkOption;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatModelConfig {

    @Bean
    public OllamaChatModel ollamaChatModel(){
        return OllamaChatModel.builder()
                .baseUrl(System.getProperty("OLLAMA_BASE_URL"))
                .modelName(System.getProperty("OLLAMA_MODEL"))
                .defaultOptions(OllamaOptions.builder()
                        .thinkOption(ThinkOption.ThinkBoolean.DISABLED)
                        .build())
                .formatter(new OllamaChatFormatter())
                .build();
    }

    @Bean
    public DashScopeChatModel dashScopeChatModel(){
        return DashScopeChatModel.builder()
                .apiKey(System.getProperty("DASHSCOPE_API_KEY"))
                .modelName(System.getProperty("DASHSCOPE_MODEL_NAME"))
                .stream(true)
                .enableThinking(false)
                .enableSearch(false)
                .formatter(new DashScopeChatFormatter())
                .build();
    }
}
