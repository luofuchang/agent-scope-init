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

        ReActAgent agent = ReActAgent.builder()
                .name("ReActAgent")
                .sysPrompt("You are a helpful assistant.")
                .model(DashScopeChatModel.builder()
                        .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                        .modelName("qwen3-max")
                        .build())
                .build();

        Msg response  = agent.call(Msg.builder()
                .textContent("What is the meaning of life?")
                .build()).block();

        System.out.println(response.getTextContent());

        SpringApplication.run(AgentScopeInitApplication.class, args);
    }

}
