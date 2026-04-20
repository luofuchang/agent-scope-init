package com.as.agentscopeinit.hook;

import io.agentscope.core.hook.Hook;
import io.agentscope.core.hook.HookEvent;
import io.agentscope.core.hook.PostReasoningEvent;
import io.agentscope.core.message.ToolUseBlock;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DangerousToolConfirmHook implements Hook {

    private final Set<String> dangerousTools = ConcurrentHashMap.newKeySet();

    public DangerousToolConfirmHook(Collection<String> initialTools) {
        this.dangerousTools.addAll(initialTools);
    }

    public void setDangerousTools(Set<String> toolNames) {
        dangerousTools.clear();
        this.dangerousTools.addAll(toolNames);
    }

    public void removeDangerousTool(String toolName) {
        this.dangerousTools.remove(toolName);
    }

    public boolean isDangerousTool(String toolName) {
        return this.dangerousTools.contains(toolName);
    }

    public Set<String> getDangerousTools(){
        return Collections.unmodifiableSet(dangerousTools);
    }


    @Override
    public <T extends HookEvent> Mono<T> onEvent(T event) {

        if(event instanceof PostReasoningEvent e){
            // 找到ToolUseBlock
            List<ToolUseBlock> toolCalls = e.getReasoningMessage().getContentBlocks(ToolUseBlock.class);
            // 判断是否属于危险工具
            boolean isDangerous = toolCalls.stream().anyMatch(toolUseBlock -> isDangerousTool(toolUseBlock.getName()));
            // 暂停agent
            if(isDangerous) e.stopAgent();
        }
        return Mono.just(event);
    }
}
