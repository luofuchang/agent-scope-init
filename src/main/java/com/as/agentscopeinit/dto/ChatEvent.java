package com.as.agentscopeinit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatEvent {

    /** Event type: TEXT, TOOL_USE, TOOL_RESULT, TOOL_CONFIRM, ERROR, COMPLETE. */
    private String type;

    /** Text content for TEXT events. */
    private String content;

    /** Tool name for TOOL_USE/TOOL_RESULT events. */
    private String toolName;

    /** Tool ID for TOOL_USE/TOOL_RESULT events. */
    private String toolId;

    /** Tool input parameters for TOOL_USE events. */
    private Map<String, Object> toolInput;

    /** Tool result for TOOL_RESULT events. */
    private String toolResult;

    /** Pending tool calls for TOOL_CONFIRM events. */
    private List<PendingToolCall> pendingToolCalls;

    /** Error message for ERROR events. */
    private String error;

    /** Indicates if this is incremental content. */
    private boolean  incremental;

    public ChatEvent() {}

    /**
     * 创建一个文本类型的聊天事件。
     *
     * @param content 文本内容
     * @param incremental 是否为增量内容，true表示增量追加，false表示完整替换
     * @return 配置好的TEXT类型ChatEvent实例
     */
    public static ChatEvent text(String content, boolean incremental) {
        ChatEvent event = new ChatEvent();
        event.type = "TEXT";
        event.content = content;
        event.incremental = incremental;
        return event;
    }


    /**
     * 创建一个工具调用类型的聊天事件。
     *
     * @param toolId 工具调用ID，用于唯一标识一次工具调用
     * @param toolName 工具名称
     * @param input 工具输入参数，以键值对形式传递
     * @return 配置好的TOOL_USE类型ChatEvent实例
     */
    public static ChatEvent toolUse(String toolId, String toolName, Map<String, Object> input) {
        ChatEvent event = new ChatEvent();
        event.type = "TOOL_USE";
        event.toolId = toolId;
        event.toolName = toolName;
        event.toolInput = input;
        return event;
    }

    /**
     * 创建一个工具结果类型的聊天事件。
     * @param toolId
     * @param toolName
     * @param result
     * @return
     */
    public static ChatEvent toolResult(String toolId, String toolName, String result) {
        ChatEvent event = new ChatEvent();
        event.type = "TOOL_RESULT";
        event.toolId = toolId;
        event.toolName = toolName;
        event.toolResult = result;
        return event;
    }

    /**
     * 创建一个工具确认类型的聊天事件。
     * @param pendingToolCalls
     * @return
     */
    public static ChatEvent toolConfirm(List<PendingToolCall> pendingToolCalls) {
        ChatEvent event = new ChatEvent();
        event.type = "TOOL_CONFIRM";
        event.pendingToolCalls = pendingToolCalls;
        return event;
    }

    /**
     * 创建一个错误类型的聊天事件。
     * @param error
     * @return
     */
    public static ChatEvent error(String error) {
        ChatEvent event = new ChatEvent();
        event.type = "ERROR";
        event.error = error;
        return event;
    }

    /**
     * 创建一个完成类型的聊天事件。
     * @return
     */
    public static ChatEvent complete() {
        ChatEvent event = new ChatEvent();
        event.type = "COMPLETE";
        return event;
    }

    /**
     * 创建一个中断类型的聊天事件。
     * @param message
     * @return
     */
    public static ChatEvent interrupted(String message) {
        ChatEvent event = new ChatEvent();
        event.type = "INTERRUPTED";
        event.content = message;
        return event;
    }

    public static ChatEvent thinking(String thinking, boolean incremental) {
        ChatEvent event = new ChatEvent();
        event.type = "THINKING";
        event.content = thinking;
        event.incremental = incremental;
        return event;
    }

    // Getters and setters

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName;
    }

    public String getToolId() {
        return toolId;
    }

    public void setToolId(String toolId) {
        this.toolId = toolId;
    }

    public Map<String, Object> getToolInput() {
        return toolInput;
    }

    public void setToolInput(Map<String, Object> toolInput) {
        this.toolInput = toolInput;
    }

    public String getToolResult() {
        return toolResult;
    }

    public void setToolResult(String toolResult) {
        this.toolResult = toolResult;
    }

    public List<PendingToolCall> getPendingToolCalls() {
        return pendingToolCalls;
    }

    public void setPendingToolCalls(List<PendingToolCall> pendingToolCalls) {
        this.pendingToolCalls = pendingToolCalls;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public boolean isIncremental() {
        return this.incremental;
    }

    public void setIncremental(boolean incremental) {
        this.incremental = incremental;
    }

    /**
     * Pending tool call information for confirmation.
     */

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PendingToolCall {
        private String id;
        private String name;
        private Map<String, Object> input;
        private boolean dangerous;
    }
}
