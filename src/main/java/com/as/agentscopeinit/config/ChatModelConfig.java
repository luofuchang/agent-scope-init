package com.as.agentscopeinit.config;

import com.as.agentscopeinit.tools.BuiltinTools;
import io.agentscope.core.formatter.dashscope.DashScopeChatFormatter;
import io.agentscope.core.formatter.ollama.OllamaChatFormatter;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.GenerateOptions;
import io.agentscope.core.model.OllamaChatModel;
import io.agentscope.core.model.OpenAIChatModel;
import io.agentscope.core.model.ollama.OllamaOptions;
import io.agentscope.core.model.ollama.ThinkOption;
import io.agentscope.core.tool.Toolkit;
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

    @Bean
    public OpenAIChatModel openAIChatModel(){
        return OpenAIChatModel.builder()
                .baseUrl(System.getProperty("NVIDIA_BASE_URL"))
                .apiKey(System.getProperty("NVIDIA_API_KEY"))
                .modelName(System.getProperty("NVIDIA_MODEL_NAME"))
                .stream(true)
                .build();
    }

    @Bean
    public Toolkit toolkit(){
        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(new BuiltinTools());
        return toolkit;
    }

}
