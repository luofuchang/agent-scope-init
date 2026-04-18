package com.as.agentscopeinit;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.model.DashScopeChatModel;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactor.core.publisher.Mono;

@SpringBootApplication
public class AgentScopeInitApplication {

    public static void main(String[] args) {

        Dotenv env = Dotenv.configure().ignoreIfMalformed().load();
        env.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        SpringApplication.run(AgentScopeInitApplication.class, args);
    }

}
