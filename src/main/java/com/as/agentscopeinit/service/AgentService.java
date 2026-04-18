package com.as.agentscopeinit.service;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.OllamaChatModel;
import io.agentscope.core.model.ollama.OllamaOptions;
import io.agentscope.core.model.ollama.ThinkOption;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AgentService {

    private final OllamaChatModel ollamaChatModel;
    private final DashScopeChatModel dashScopeChatModel;

    @Bean
    public ReActAgent myReActAgent(){
        return ReActAgent.builder()
                .name("MyReActAgent")
                .sysPrompt("use Chinese simplified to answer")
                .model(ollamaChatModel)
                .build();
    }
}
