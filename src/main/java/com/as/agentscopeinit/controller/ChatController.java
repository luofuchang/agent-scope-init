package com.as.agentscopeinit.controller;

import com.as.agentscopeinit.dto.ChatEvent;
import com.as.agentscopeinit.dto.ChatRequest;
import com.as.agentscopeinit.dto.McpConfigRequest;
import com.as.agentscopeinit.dto.ToolConfirmRequest;
import com.as.agentscopeinit.service.AgentServiceFactory;
import com.as.agentscopeinit.service.impl.AiChatService;
import com.as.agentscopeinit.service.impl.McpService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
@Slf4j
public class ChatController {

    private final AiChatService aiChatService;
    private final AgentServiceFactory agentServiceFactory;
    private final McpService mcpService;
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<ChatEvent>> chat(@RequestBody ChatRequest request) {
        String sessionId = request.getSessionId();
        if (sessionId == null){
            sessionId = "default";
        }
        return aiChatService
                .chat(sessionId, request.getMessage())
                .map(event -> ServerSentEvent.<ChatEvent>builder()
                        .event(event.getType())
                        .data(event)
                        .build());
    }

    @GetMapping("/tools")
    public ResponseEntity<Set<String>> getTools(){
        return ResponseEntity.ok(aiChatService.getToolNames());
    }

    @PostMapping("/chat/interrupt/{sessionId}")
    public ResponseEntity<Map<String, Object>> interrupt(@PathVariable String sessionId){
        return ResponseEntity.ok(Map.of("success", true, "interrupted", aiChatService.interrupt(sessionId)));
    }

    @GetMapping("/settings/dangerous-tools")
    public ResponseEntity<Set<String>> getDangerousTools(){
        Set<String> dangerousTools = agentServiceFactory.getDangerousTools();
        log.info("DangerousTools: {}", dangerousTools);
        return ResponseEntity.ok(dangerousTools);
    }

    @PostMapping("/settings/dangerous-tools")
    public ResponseEntity<Map<String, Object>> setDangerousTools(@RequestBody Set<String> toolNames){
        agentServiceFactory.setDangerousTool(toolNames);
        return ResponseEntity.ok(Map.of("success", true));
    }


    @PostMapping(value = "/chat/confirm", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<ChatEvent>> confirmTools(@RequestBody ToolConfirmRequest request){
        String sessionId = request.getSessionId();
        if (sessionId == null){
            sessionId = "default";
        }
        return aiChatService.toolsConfirm(sessionId, request.isConfirmed(), request.getReason(), request.getToolCalls())
                .map(event -> ServerSentEvent.<ChatEvent>builder()
                        .event(event.getType())
                        .data(event)
                        .build());
    }

    @PostMapping("/mcp/add")
    public Mono<ResponseEntity<Map<String, Object>>> addMcpClient(@RequestBody McpConfigRequest request){
        return mcpService.registerMcpClient(request)
                .then(Mono.just(ResponseEntity
                        .ok(Map.<String, Object>of("success", true))))
                .onErrorResume(throwable -> Mono.just(ResponseEntity
                                .badRequest()
                                .body(Map.of("success", false, "error", throwable.getMessage()))));
    }

    @DeleteMapping("/mcp/{name}")
    public Mono<ResponseEntity<Map<String, Object>>> removeMcpServer(@PathVariable String name) {
        return mcpService
                .removeMcpClient(name)
                .then(Mono.just(ResponseEntity.ok(Map.<String, Object>of("success", true))))
                .onErrorResume(e ->Mono.just( ResponseEntity.badRequest().body(Map.of(
                                                                "success",
                                                                false,
                                                                "error",
                                                                e.getMessage()))));
    }

    /**
     * List all configured MCP servers.
     *
     * @return List of MCP server names
     */
    @GetMapping("/mcp/list")
    public ResponseEntity<List<String>> listMcpServers() {
        return ResponseEntity.ok(mcpService.listMcpServers());
    }
}
