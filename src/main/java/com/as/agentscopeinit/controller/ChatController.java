package com.as.agentscopeinit.controller;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.EventType;
import io.agentscope.core.message.Msg;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class ChatController {

    private final ReActAgent myReActAgent;

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@RequestBody String message) {
        return myReActAgent
                .stream(Msg.builder().textContent(message).build())
//                .filter(event ->  event.getType() == EventType.REASONING && event.isLast())
                .filter(event ->  event.getType() == EventType.REASONING)
                .map(event -> event.getMessage().getTextContent())
                .filter(text -> text != null && !text.isBlank())
                .doOnNext(text -> System.out.println("AI 回复: " + text));
    }
}
