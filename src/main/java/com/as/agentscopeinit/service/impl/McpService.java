package com.as.agentscopeinit.service.impl;

import com.as.agentscopeinit.dto.McpConfigRequest;
import io.agentscope.core.tool.Toolkit;
import io.agentscope.core.tool.mcp.McpClientBuilder;
import io.agentscope.core.tool.mcp.McpClientWrapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
@Slf4j
public class McpService {

    private final Toolkit toolkit;

    private final Set<String> mcpServerNames = ConcurrentHashMap.newKeySet();

    public Mono<Void> registerMcpClient(McpConfigRequest request) {

        String transportType = request.getTransportType();

        switch (transportType) {
            case "STDIO" -> {
                McpClientWrapper mcpClient = McpClientBuilder
                        .create(request.getName())
                        .stdioTransport(request.getCommand(), request.getArgs().toArray(String[]::new))
                        .buildSync();
                return  toolkit.registerMcpClient(mcpClient).doOnSuccess(v -> mcpServerNames.add(request.getName()));
            }
            case "SSE" -> {
                return McpClientBuilder
                        .create(request.getName())
                        .sseTransport(request.getUrl())
                        .queryParams(request.getQueryParams() != null ? request.getQueryParams() : Map.of())
                        .headers(request.getHeaders())
                        .buildAsync()
                        .flatMap(client -> toolkit.registerMcpClient(client)
                                .doOnSuccess(v -> mcpServerNames.add(request.getName()))
                );

            }
            case "HTTP" -> {
                return McpClientBuilder
                        .create(request.getName())
                        .streamableHttpTransport(request.getUrl())
                        .queryParams(request.getQueryParams() != null ? request.getQueryParams() : Map.of())
                        .headers(request.getHeaders())
                        .buildAsync()
                        .flatMap(client -> toolkit.registerMcpClient(client)
                                .doOnSuccess(v -> mcpServerNames.add(request.getName())));
            }
            default -> {
                return Mono.error(new IllegalArgumentException("Invalid transport type"));
            }
        }
    }

    public Mono<Void> removeMcpClient(String name) {
        mcpServerNames.remove(name);
        return toolkit.removeMcpClient(name);
    }

    public List<String> listMcpServers() {
        return new ArrayList<>(mcpServerNames);
    }

}
