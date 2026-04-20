package com.as.agentscopeinit.service.impl;

import com.as.agentscopeinit.dto.ChatEvent;
import com.as.agentscopeinit.dto.ToolConfirmRequest;
import com.as.agentscopeinit.service.AgentServiceFactory;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.Event;
import io.agentscope.core.agent.StreamOptions;
import io.agentscope.core.message.*;
import io.agentscope.core.tool.Toolkit;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class AiChatService {

    private final AgentServiceFactory agentFactory;
    private final Toolkit toolkit;

    private Flux<ChatEvent> solveStreamResult(Flux<Event> fluxEvent, String sessionId){
        return fluxEvent.doOnNext(event -> log.info("type={}, blocks={}", event.getType(),
                event.getMessage().getContent().stream()
                        .map(b -> b.getClass().getSimpleName())
                        .toList()))
                .flatMap(this::toChatEvent)
                .concatWith(Flux.just(ChatEvent.complete()))
                .doFinally(signalType -> agentFactory.saveAgent(sessionId))
                .onErrorResume(e -> Flux.just(ChatEvent.error(e.getMessage())));
    }

    public Flux<ChatEvent> chat(String sessionId, String message){
        ReActAgent agent = agentFactory.getOrCreateAgent(sessionId);
        Flux<Event> stream = agent.stream(Msg.builder().textContent(message).build());
        return solveStreamResult(stream, sessionId);
    }

    public Flux<ChatEvent> toolsConfirm(String sessionId, boolean confirmed, String reason, List<ToolConfirmRequest.ToolCallInfo> toolCalls) {

        ReActAgent agent = agentFactory.getOrCreateAgent(sessionId);

        if (confirmed){
            return solveStreamResult(agent.stream(StreamOptions.defaults()), sessionId);
        }else {
            // 用户拒绝 → 注入取消结果，agent 继续推理但工具结果是"已取消"
            String cancelReason = reason == null ? "用户拒绝工具调用" : reason;

            return solveStreamResult(agent.stream(Msg.builder()
                            .role(MsgRole.TOOL)
                            .content(toolCalls.stream()
                                    .map(t -> ToolResultBlock.builder()
                                            .id(t.getId())
                                            .name(t.getName())
                                            .output(TextBlock.builder().text(cancelReason).build())
                                            .build())
                                    .toArray(ToolResultBlock[]::new))
                            .build()), sessionId);
        }
    }

    /**
     * 将事件流转换为聊天事件流。
     *
     * @param event 输入的事件对象，不能为null
     * @return 聊天事件流，如果事件类型不支持或为空则返回空流
     */
    private Flux<ChatEvent> toChatEvent(@NonNull Event event) {
        return switch (event.getType()) {
            case REASONING -> {

                List<ToolUseBlock> blocks = event.getMessage().getContentBlocks(ToolUseBlock.class);

                if(!blocks.isEmpty()){
                    if (!event.isLast()) yield Flux.empty(); // 工具调用等完整数据

                    // 收集events
                    List<ChatEvent> events = new ArrayList<>();

                    // 危险工具
                    List<ToolUseBlock> dangerousToolCalls = blocks.stream()
                            .filter(block -> agentFactory.isDangerousTool(block.getName())).toList();
                    // 普通工具
                    List<ToolUseBlock> normalToolCalls = blocks.stream()
                            .filter(block -> !agentFactory.isDangerousTool(block.getName())).toList();

                    if (!dangerousToolCalls.isEmpty()){
                        List<ChatEvent.PendingToolCall> pendingToolCallList = dangerousToolCalls.stream()
                                .map(block -> new ChatEvent.PendingToolCall(block.getId(), block.getName(), block.getInput(), true))
                                .toList();
                        events.add(ChatEvent.toolConfirm(pendingToolCallList));
                    }
                    normalToolCalls.forEach(block -> events.add(ChatEvent.toolUse(block.getId(), block.getName(), block.getInput())));

                    yield Flux.fromIterable(events);
                }


//                List<ThinkingBlock> thinkingBlocks = event.getMessage().getContentBlocks(ThinkingBlock.class);
//                if(!thinkingBlocks.isEmpty()){
//                    thinkingBlocks.stream().map(block -> Flux.just(ChatEvent.text(block.getThinking(), true)));
//                }


                if (event.isLast()) yield Flux.empty();
                String text = event.getMessage().getTextContent();
                if (text == null || text.isBlank()) yield Flux.empty();
                yield Flux.just(ChatEvent.text(text, true));
            }

            case TOOL_RESULT -> {

                List<ToolResultBlock> blocks = event.getMessage().getContentBlocks(ToolResultBlock.class);

                if(blocks.isEmpty()) yield Flux.empty();

                List<ChatEvent> events = blocks
                        .stream()
                        .map(block -> {
                            String result = block.getOutput()
                                    .stream()
                                    .filter(o -> o instanceof TextBlock)
                                    .map(o -> ((TextBlock) o).getText())
                                    .collect(Collectors.joining("\n"));
                            return ChatEvent.toolResult(block.getId(), block.getName(), result);
                        })
                        .toList();

                yield Flux.fromIterable(events);
            }


            default -> Flux.empty();
        };
    }

    public Set<String> getToolNames() {
        return toolkit.getToolNames();
    }

    public boolean interrupt(String sessionId) {
        ReActAgent myReActAgent = agentFactory.getOrCreateAgent(sessionId);
        if (myReActAgent != null){
            myReActAgent.interrupt(Msg.builder().textContent("用户主动中断").build());
            return true;
        }
        return false;
    }
}
