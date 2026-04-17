package com.as.agentscopeinit;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.model.DashScopeChatModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactor.core.publisher.Mono;

@SpringBootApplication
public class AgentScopeInitApplication {

    public static void main(String[] args) {

        SpringApplication.run(AgentScopeInitApplication.class, args);
    }

}
