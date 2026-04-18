package com.as.agentscopeinit.service;

import com.as.agentscopeinit.tools.BuiltinTools;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.OllamaChatModel;
import io.agentscope.core.tool.Toolkit;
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

        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(new BuiltinTools());

        return ReActAgent.builder()
                .name("MyReActAgent")
                .sysPrompt("use Chinese simplified to answer")
                .model(ollamaChatModel)
                .toolkit(toolkit)
                .build();
    }
}
