package com.as.agentscopeinit.service;

import com.as.agentscopeinit.hook.DangerousToolConfirmHook;
import com.as.agentscopeinit.tools.BuiltinTools;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.OllamaChatModel;
import io.agentscope.core.model.OpenAIChatModel;
import io.agentscope.core.session.InMemorySession;
import io.agentscope.core.state.SimpleSessionKey;
import io.agentscope.core.tool.Toolkit;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@AllArgsConstructor
public class AgentServiceFactory {

    private final OllamaChatModel ollamaChatModel;
    private final DashScopeChatModel dashScopeChatModel;
    private final OpenAIChatModel openAIChatModel;
    private final Toolkit toolkit;
    private final InMemorySession sharedSession = new InMemorySession();
    private final DangerousToolConfirmHook dangerousToolConfirmHook = new DangerousToolConfirmHook(List.of("get_random_value"));


    // Guava Cache：30分钟无访问自动过期
    private final Cache<String, ReActAgent> agentCache = CacheBuilder.newBuilder()
            .expireAfterAccess(30, TimeUnit.MINUTES)
            .maximumSize(1000)
            .removalListener(notification -> {
                String sessionId = (String) notification.getKey();
                //清理 InMemorySession 里对应的数据
                if (sessionId != null) {
                    sharedSession.delete(SimpleSessionKey.of(sessionId));
                }
                log.info("Session evicted: {}", sessionId);
            })
            .build();

    // 获取一个agent(不存在就创建)
    public ReActAgent getOrCreateAgent(String sessionId) {
        try {
            return agentCache.get(sessionId, () -> buildAgent(sessionId));
        } catch (ExecutionException e) {
            throw new RuntimeException("Failed to create agent", e);
        }
    }

    // 制作一个agent
    private ReActAgent buildAgent(String sessionId) {

        ReActAgent agent = ReActAgent.builder()
                .name("MyReActAgent-" + sessionId)
                .sysPrompt("use Chinese simplified to answer")
                .model(openAIChatModel)
                .toolkit(toolkit)
                .hook(dangerousToolConfirmHook)
                .build();

        agent.loadIfExists(sharedSession, sessionId);
        return agent;
    }

    // 保存一个agent
    public void saveAgent(String sessionId) {
        ReActAgent agent = agentCache.getIfPresent(sessionId);
        if (agent != null) {
            agent.saveTo(sharedSession, sessionId);
        }
    }

    // 设置危险工具
    public void setDangerousTool(Set<String> toolNames) {
        dangerousToolConfirmHook.setDangerousTools(toolNames);
    }

    // 移除危险工具
    public void removeDangerousTool(String toolName) {
        dangerousToolConfirmHook.removeDangerousTool(toolName);
    }

    // 获取危险工具
    public Set<String> getDangerousTools() {
        return dangerousToolConfirmHook.getDangerousTools();
    }

    // 判断是否危险工具
    public boolean isDangerousTool(String toolName) {
        return dangerousToolConfirmHook.isDangerousTool(toolName);
    }
}