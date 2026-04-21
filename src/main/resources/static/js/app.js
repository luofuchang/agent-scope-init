/*
 * Copyright 2024-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// 国际化配置
const i18n = {
    en: {
        subtitle: 'Human-in-the-Loop Agent',
        mcpServers: 'MCP Servers',
        addMcpServer: 'Add MCP Server',
        availableTools: 'Available Tools',
        dangerousTools: 'Dangerous Tools',
        dangerousToolsHint: 'Check tools that require confirmation',
        save: 'Save',
        inputPlaceholder: 'Type a message...',
        send: 'Send',
        stop: 'Stop',
        addMcpServerTitle: 'Add MCP Server',
        name: 'Name',
        mcpNamePlaceholder: 'e.g. filesystem',
        transportType: 'Transport Type',
        stdioOption: 'StdIO (Local Process)',
        sseOption: 'SSE (HTTP Server-Sent Events)',
        httpOption: 'HTTP (Streamable HTTP)',
        command: 'Command',
        commandPlaceholder: 'e.g. npx',
        args: 'Arguments',
        argsPlaceholder: 'e.g. -y,@modelcontextprotocol/server-filesystem,/tmp',
        urlPlaceholder: 'e.g. https://mcp.example.com/sse',
        headers: 'Headers (JSON)',
        add: 'Add',
        cancel: 'Cancel',
        you: 'You',
        assistant: 'Assistant',
        noMcpServers: 'No MCP servers configured',
        noTools: 'No tools available',
        error: 'Error',
        toolCall: 'Tool Call',
        toolResult: 'Tool Result',
        dangerous: 'Dangerous',
        executing: 'Executing...',
        rejected: 'Rejected',
        confirm: 'Confirm',
        reject: 'Reject',
        params: 'Parameters',
        noOutput: '(no output)',
        confirmRemoveMcp: 'Remove MCP server "{name}"?',
        addMcpFailed: 'Failed to add MCP server',
        removeMcpFailed: 'Failed to remove MCP server',
        invalidHeadersJson: 'Invalid headers JSON format',
        dangerousToolsSaved: 'Dangerous tools configuration saved',
        saveDangerousToolsFailed: 'Failed to save dangerous tools configuration',
        adding: 'Adding...',
        chatError: 'Chat error',
        confirmError: 'Confirm error',
        interruptFailed: 'Interrupt request failed',
        userRejected: 'Rejected by user',
        searchTools: 'Search tools...',
        searchDangerousTools: 'Search dangerous tools...'
    },
    zh: {
        subtitle: '人机协作智能体',
        mcpServers: 'MCP 服务器',
        addMcpServer: '添加 MCP 服务器',
        availableTools: '可用工具',
        dangerousTools: '高危工具',
        dangerousToolsHint: '勾选需要确认执行的工具',
        save: '保存',
        inputPlaceholder: '输入消息...',
        send: '发送',
        stop: '停止',
        addMcpServerTitle: '添加 MCP 服务器',
        name: '名称',
        mcpNamePlaceholder: '例如: filesystem',
        transportType: '传输类型',
        stdioOption: 'StdIO (本地进程)',
        sseOption: 'SSE (HTTP Server-Sent Events)',
        httpOption: 'HTTP (Streamable HTTP)',
        command: '命令',
        commandPlaceholder: '例如: npx',
        args: '参数',
        argsPlaceholder: '例如: -y,@modelcontextprotocol/server-filesystem,/tmp',
        urlPlaceholder: '例如: https://mcp.example.com/sse',
        headers: '请求头 (JSON)',
        add: '添加',
        cancel: '取消',
        you: '你',
        assistant: '助手',
        noMcpServers: '暂无 MCP 服务器配置',
        noTools: '暂无可用工具',
        error: '错误',
        toolCall: '工具调用',
        toolResult: '工具结果',
        dangerous: '高危',
        executing: '执行中...',
        rejected: '已拒绝',
        confirm: '确认',
        reject: '拒绝',
        params: '参数',
        noOutput: '(无输出)',
        confirmRemoveMcp: '确定移除 MCP 服务器 "{name}"?',
        addMcpFailed: '添加 MCP 服务器失败',
        removeMcpFailed: '移除 MCP 服务器失败',
        invalidHeadersJson: '请求头 JSON 格式无效',
        dangerousToolsSaved: '高危工具配置已保存',
        saveDangerousToolsFailed: '保存高危工具配置失败',
        adding: '添加中...',
        chatError: '聊天错误',
        confirmError: '确认错误',
        interruptFailed: '中断请求失败',
        userRejected: '用户拒绝执行',
        searchTools: '搜索工具...',
        searchDangerousTools: '搜索高危工具...'
    }
};

// 应用状态
const state = {
    sessionId: 'session_' + Date.now(),
    isProcessing: false,
    currentAssistantMessage: null,
    currentAssistantMessageRaw: '',
    dangerousTools: new Set(),
    availableTools: new Set(),
    pendingToolCalls: null,
    currentAbortController: null,
    currentThinkingBlock: null,
    lang: 'en'
};

// DOM元素引用
const elements = {
    chatMessages: document.getElementById('chat-messages'),
    messageInput: document.getElementById('message-input'),
    sendBtn: document.getElementById('send-btn'),
    stopBtn: document.getElementById('stop-btn'),
    mcpList: document.getElementById('mcp-list'),
    toolsList: document.getElementById('tools-list'),
    dangerousToolsList: document.getElementById('dangerous-tools-list'),
    addMcpBtn: document.getElementById('add-mcp-btn'),
    mcpModal: document.getElementById('mcp-modal'),
    mcpForm: document.getElementById('mcp-form'),
    cancelMcpBtn: document.getElementById('cancel-mcp-btn'),
    cancelMcpFormBtn: document.getElementById('cancel-mcp-form-btn'),
    mcpTransport: document.getElementById('mcp-transport'),
    stdioOptions: document.getElementById('stdio-options'),
    httpOptions: document.getElementById('http-options'),
    saveDangerousToolsBtn: document.getElementById('save-dangerous-tools-btn'),
    langEn: document.getElementById('lang-en'),
    langZh: document.getElementById('lang-zh'),
    sidebar: document.getElementById('sidebar'),
    sidebarToggle: document.getElementById('sidebar-toggle'),
    toolsSearch: document.getElementById('tools-search'),
    dangerousToolsSearch: document.getElementById('dangerous-tools-search')
};

// 辅助函数
function t(key) {
    return i18n[state.lang][key] || key;
}

function escapeHtml(text) {
    if (text === null || text === undefined) return '';
    const div = document.createElement('div');
    div.textContent = String(text);
    return div.innerHTML;
}

function parseMarkdown(text) {
    if (!text) return '';
    
    let html = text;
    
    html = html.replace(/&/g, '&amp;');
    html = html.replace(/</g, '&lt;');
    html = html.replace(/>/g, '&gt;');
    
    const codeBlocks = [];
    html = html.replace(/```(\w*)\n([\s\S]*?)```/g, function(match, lang, code) {
        const idx = codeBlocks.length;
        const langClass = lang ? ` class="language-${lang}"` : '';
        codeBlocks.push(`<pre><code${langClass}>${code.trim()}</code></pre>`);
        return `%%CODEBLOCK_${idx}%%`;
    });
    
    html = html.replace(/`([^`]+)`/g, '<code>$1</code>');
    
    html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
    html = html.replace(/__(.+?)__/g, '<strong>$1</strong>');
    
    html = html.replace(/\*(.+?)\*/g, '<em>$1</em>');
    html = html.replace(/_(.+?)_/g, '<em>$1</em>');
    
    html = html.replace(/^### (.+)$/gm, '<h3>$1</h3>');
    html = html.replace(/^## (.+)$/gm, '<h2>$1</h2>');
    html = html.replace(/^# (.+)$/gm, '<h1>$1</h1>');
    
    const lines = html.split('\n');
    const processedLines = [];
    let inUl = false;
    
    for (let i = 0; i < lines.length; i++) {
        const line = lines[i];
        const isListItem = /^\s*[\*\-] (.+)$/.test(line) || /^\s*\d+\. (.+)$/.test(line);
        
        if (isListItem) {
            const content = line.replace(/^\s*[\*\-] /, '').replace(/^\s*\d+\. /, '');
            if (!inUl) {
                processedLines.push('<ul>');
                inUl = true;
            }
            processedLines.push(`<li>${content}</li>`);
        } else {
            if (inUl) {
                processedLines.push('</ul>');
                inUl = false;
            }
            processedLines.push(line);
        }
    }
    if (inUl) {
        processedLines.push('</ul>');
    }
    
    html = processedLines.join('\n');
    
    html = html.replace(/\[(.+?)\]\((.+?)\)/g, '<a href="$2" target="_blank" rel="noopener">$1</a>');
    
    const paragraphs = html.split(/\n\n+/);
    html = paragraphs.map(p => {
        p = p.trim();
        if (!p || p.startsWith('<h') || p.startsWith('<ul') || p.startsWith('<pre') || p.startsWith('%%CODEBLOCK')) {
            return p;
        }
        const inner = p.replace(/\n/g, '<br>');
        return `<p>${inner}</p>`;
    }).join('\n');
    
    codeBlocks.forEach((block, idx) => {
        html = html.replace(`%%CODEBLOCK_${idx}%%`, block);
    });
    
    html = html.replace(/<p><\/p>/g, '');
    
    return html;
}

function scrollToBottom() {
    elements.chatMessages.scrollTop = elements.chatMessages.scrollHeight;
}

// UI操作模块
const UIManager = {
    updateI18n() {
        document.querySelectorAll('[data-i18n]').forEach(el => {
            const key = el.getAttribute('data-i18n');
            el.textContent = t(key);
        });
        document.querySelectorAll('[data-i18n-placeholder]').forEach(el => {
            const key = el.getAttribute('data-i18n-placeholder');
            el.placeholder = t(key);
        });
        document.querySelectorAll('select option[data-i18n]').forEach(el => {
            const key = el.getAttribute('data-i18n');
            el.textContent = t(key);
        });
        MCPManager.renderMcpList(window._mcpServers || []);
        ToolManager.renderToolsList(Array.from(state.availableTools));
        ToolManager.renderDangerousToolsList();
    },

    setLanguage(lang) {
        state.lang = lang;
        elements.langEn.classList.toggle('active', lang === 'en');
        elements.langZh.classList.toggle('active', lang === 'zh');
        this.updateI18n();
    },

    setProcessing(processing) {
        state.isProcessing = processing;
        elements.sendBtn.disabled = processing;
        elements.messageInput.disabled = processing;
        elements.stopBtn.classList.toggle('hidden', !processing);
        elements.sendBtn.classList.toggle('hidden', processing);
    },

    showModal(modal) {
        modal.classList.remove('hidden');
    },

    hideModal(modal) {
        modal.classList.add('hidden');
    },

    toggleSidebar() {
        elements.sidebar.classList.toggle('collapsed');
    }
};

// 聊天模块
const ChatManager = {
    async sendMessage() {
        const message = elements.messageInput.value.trim();
        if (!message || state.isProcessing) return;

        elements.messageInput.value = '';
        this.addMessage('user', message);
        UIManager.setProcessing(true);
        state.currentAssistantMessage = null;
        state.currentAssistantMessageRaw = '';

        state.currentAbortController = new AbortController();

        try {
            const response = await fetch('/api/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ sessionId: state.sessionId, message }),
                signal: state.currentAbortController.signal
            });
            await this.processSSEStream(response);
        } catch (error) {
            if (error.name !== 'AbortError') {
                console.error(t('chatError') + ':', error);
                this.addMessage('assistant', t('error') + ': ' + error.message);
            }
        } finally {
            UIManager.setProcessing(false);
            state.currentAbortController = null;
        }
    },

    async stopGeneration() {
        try {
            await fetch(`/api/chat/interrupt/${encodeURIComponent(state.sessionId)}`, {
                method: 'POST'
            });
        } catch (error) {
            console.error(t('interruptFailed') + ':', error);
        }
    },

    async processSSEStream(response) {
        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';

        try {
            while (true) {
                const { done, value } = await reader.read();
                if (value) buffer += decoder.decode(value, { stream: true });

                const lines = buffer.split('\n');
                buffer = lines.pop() || '';

                for (const line of lines) {
                    if (line.startsWith('data:')) {
                        const data = line.slice(5).trim();
                        if (data) {
                            try {
                                this.handleChatEvent(JSON.parse(data));
                            } catch (e) {
                                console.error('Failed:', data, e);
                            }
                        }
                    }
                }
                if (done) break;
            }
        } finally {
            reader.releaseLock();
        }
    },

    appendToThinkingMessage(content) {
        if (!state.currentThinkingBlock) {
            const div = document.createElement('div');
            div.className = 'thinking-block';
            div.innerHTML = `
                <details>
                    <summary>🤔 思考过程</summary>
                    <pre class="thinking-content"></pre>
                </details>
            `;
            elements.chatMessages.appendChild(div);
            state.currentThinkingBlock = div.querySelector('.thinking-content');
            scrollToBottom();
        }
        state.currentThinkingBlock.textContent += content;
        scrollToBottom();
    },

    finalizeThinkingMessage() {
        state.currentThinkingBlock = null;
    },

    handleChatEvent(event) {
        switch (event.type) {
            case 'TEXT':
                if (event.incremental) {
                    this.appendToAssistantMessage(event.content);
                } else {
                    this.finalizeAssistantMessage();
                }
                break;
            case 'THINKING':
                if (event.incremental) {
                    this.appendToThinkingMessage(event.content);
                } else {
                    this.finalizeThinkingMessage();
                }
                break;
            case 'TOOL_USE':
                this.finalizeAssistantMessage();
                this.addToolUseEvent(event.toolId, event.toolName, event.toolInput, false);
                break;
            case 'TOOL_RESULT':
                this.addToolResultEvent(event.toolId, event.toolName, event.toolResult);
                break;
            case 'TOOL_CONFIRM':
                this.finalizeAssistantMessage();
                state.pendingToolCalls = event.pendingToolCalls;
                this.showInlineToolConfirmation(event.pendingToolCalls);
                break;
            case 'ERROR':
                this.finalizeAssistantMessage();
                this.addMessage('assistant', t('error') + ': ' + event.error);
                break;
            case 'COMPLETE':
                this.finalizeAssistantMessage();
                break;
        }
    },

    addMessage(role, content) {
        const div = document.createElement('div');
        div.className = `message ${role}`;
        const isUser = role === 'user';
        div.innerHTML = `
            <div class="message-label">${isUser ? t('you') : t('assistant')}</div>
            <div class="message-content">${isUser ? escapeHtml(content) : parseMarkdown(content)}</div>
        `;
        elements.chatMessages.appendChild(div);
        scrollToBottom();
        if (role === 'assistant') {
            state.currentAssistantMessage = div.querySelector('.message-content');
            state.currentAssistantMessageRaw = content;
        }
    },

    appendToAssistantMessage(content) {
        if (!state.currentAssistantMessage) {
            this.addMessage('assistant', content);
        } else {
            state.currentAssistantMessageRaw += content;
            state.currentAssistantMessage.innerHTML = parseMarkdown(state.currentAssistantMessageRaw);
            scrollToBottom();
        }
    },

    finalizeAssistantMessage() {
        state.currentAssistantMessage = null;
        state.currentAssistantMessageRaw = '';
        state.currentThinkingBlock = null;
    },

    addToolUseEvent(toolId, toolName, input, needsConfirm) {
        const div = document.createElement('div');
        const isDangerous = state.dangerousTools.has(toolName);
        div.className = `tool-event ${isDangerous ? 'dangerous' : ''}`;
        div.id = `tool-${toolId}`;

        const inputJson = input ? JSON.stringify(input, null, 2) : '{}';
        div.innerHTML = `
            <div class="tool-event-header">
                <span class="icon">🔧</span>
                <span>${t('toolCall')}: <code>${escapeHtml(toolName)}</code></span>
                ${isDangerous ? `<span class="badge-danger">${t('dangerous')}</span>` : ''}
            </div>
            <div class="tool-params">
                <div class="params-label">${t('params')}:</div>
                <pre>${escapeHtml(inputJson)}</pre>
            </div>
            ${needsConfirm ? `
            <div class="tool-confirm-actions" id="confirm-actions-${toolId}">
                <button class="btn btn-secondary" onclick="ChatManager.confirmToolCall('${toolId}', false)">${t('reject')}</button>
                <button class="btn btn-primary" onclick="ChatManager.confirmToolCall('${toolId}', true)">${t('confirm')}</button>
            </div>
            ` : `<div class="tool-status executing">${t('executing')}</div>`}
        `;
        elements.chatMessages.appendChild(div);
        scrollToBottom();
    },

    showInlineToolConfirmation(pendingToolCalls) {
        for (const tool of pendingToolCalls) {
            this.addToolUseEvent(tool.id, tool.name, tool.input, true);
        }
    },

    async confirmToolCall(toolId, confirmed) {
        const actionsDiv = document.getElementById(`confirm-actions-${toolId}`);
        if (actionsDiv) {
            actionsDiv.innerHTML = confirmed
                ? `<div class="tool-status executing">${t('executing')}</div>`
                : `<div class="tool-status rejected">${t('rejected')}</div>`;
        }

        if (!confirmed) {
            for (const tool of state.pendingToolCalls) {
                if (tool.id !== toolId) {
                    const otherActions = document.getElementById(`confirm-actions-${tool.id}`);
                    if (otherActions) {
                        otherActions.innerHTML = `<div class="tool-status rejected">${t('rejected')}</div>`;
                    }
                }
            }
        }

        const toolCalls = state.pendingToolCalls.map(t => ({ id: t.id, name: t.name }));
        state.pendingToolCalls = null;

        UIManager.setProcessing(true);
        state.currentAbortController = new AbortController();

        try {
            const response = await fetch('/api/chat/confirm', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    sessionId: state.sessionId,
                    confirmed,
                    reason: confirmed ? null : t('userRejected'),
                    toolCalls
                }),
                signal: state.currentAbortController.signal
            });
            await this.processSSEStream(response);
        } catch (error) {
            if (error.name !== 'AbortError') {
                console.error(t('confirmError') + ':', error);
                this.addMessage('assistant', t('error') + ': ' + error.message);
            }
        } finally {
            UIManager.setProcessing(false);
            state.currentAbortController = null;
        }
    },

    addToolResultEvent(toolId, toolName, result) {
        const toolDiv = document.getElementById(`tool-${toolId}`);
        if (toolDiv) {
            const statusDiv = toolDiv.querySelector('.tool-status');
            if (statusDiv) {
                statusDiv.remove();
            }
        }

        const div = document.createElement('div');
        div.className = 'tool-event result';
        div.innerHTML = `
            <div class="tool-event-header">
                <span class="icon">✅</span>
                <span>${t('toolResult')}: <code>${escapeHtml(toolName)}</code></span>
            </div>
            <div class="tool-params">
                <pre>${escapeHtml(result || t('noOutput'))}</pre>
            </div>
        `;
        elements.chatMessages.appendChild(div);
        scrollToBottom();
    }
};

// MCP服务器管理模块
const MCPManager = {
    async loadMcpServers() {
        try {
            const response = await fetch('/api/mcp/list');
            const servers = await response.json();
            window._mcpServers = servers;
            this.renderMcpList(servers);
        } catch (error) {
            console.error('Load MCP servers failed:', error);
        }
    },

    renderMcpList(servers) {
        window._mcpServers = servers;
        if (servers.length === 0) {
            elements.mcpList.innerHTML = `<div class="mcp-item"><span class="mcp-name" style="color: var(--text-muted);">${t('noMcpServers')}</span></div>`;
            return;
        }
        elements.mcpList.innerHTML = servers.map(name => `
            <div class="mcp-item">
                <div class="mcp-item-content">
                    <div class="mcp-status"></div>
                    <span class="mcp-name">${escapeHtml(name)}</span>
                </div>
                <button class="mcp-remove" onclick="MCPManager.removeMcpServer('${escapeHtml(name)}')">×</button>
            </div>
        `).join('');
    },

    async addMcpServer(e) {
        e.preventDefault();

        const submitBtn = elements.mcpForm.querySelector('button[type="submit"]');
        const originalText = submitBtn.textContent;
        submitBtn.disabled = true;
        submitBtn.textContent = t('adding');

        const name = document.getElementById('mcp-name').value;
        const transportType = elements.mcpTransport.value;
        const request = { name, transportType };

        if (transportType === 'STDIO') {
            request.command = document.getElementById('mcp-command').value;
            const argsValue = document.getElementById('mcp-args').value;
            request.args = argsValue ? argsValue.split(',').map(s => s.trim()) : [];
        } else {
            request.url = document.getElementById('mcp-url').value;
            const headersValue = document.getElementById('mcp-headers').value;
            if (headersValue) {
                try {
                    request.headers = JSON.parse(headersValue);
                } catch (e) {
                    alert(t('invalidHeadersJson'));
                    submitBtn.disabled = false;
                    submitBtn.textContent = originalText;
                    return;
                }
            }
        }

        try {
            const response = await fetch('/api/mcp/add', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(request)
            });
            const result = await response.json();

            if (result.success) {
                UIManager.hideModal(elements.mcpModal);
                elements.mcpForm.reset();
                this.loadMcpServers();
                ToolManager.loadTools();
            } else {
                alert(t('addMcpFailed') + ': ' + result.error);
            }
        } catch (error) {
            alert(t('error') + ': ' + error.message);
        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = originalText;
        }
    },

    async removeMcpServer(name) {
        if (!confirm(t('confirmRemoveMcp').replace('{name}', name))) return;
        try {
            const response = await fetch(`/api/mcp/${encodeURIComponent(name)}`, { method: 'DELETE' });
            const result = await response.json();
            if (result.success) {
                this.loadMcpServers();
                ToolManager.loadTools();
            } else {
                alert(t('removeMcpFailed') + ': ' + result.error);
            }
        } catch (error) {
            alert(t('error') + ': ' + error.message);
        }
    },

    updateTransportOptions() {
        const transport = elements.mcpTransport.value;
        elements.stdioOptions.classList.toggle('hidden', transport !== 'STDIO');
        elements.httpOptions.classList.toggle('hidden', transport === 'STDIO');
    }
};

// 工具管理模块
const ToolManager = {
    async loadTools() {
        try {
            const response = await fetch('/api/tools');
            const tools = await response.json();
            state.availableTools = new Set(tools);
            this.renderToolsList(tools);
            this.renderDangerousToolsList();
        } catch (error) {
            console.error('Load tools failed:', error);
        }
    },

    renderToolsList(tools) {
        if (tools.length === 0) {
            elements.toolsList.innerHTML = `<div class="tool-item" style="color: var(--text-muted);">${t('noTools')}</div>`;
            return;
        }
        elements.toolsList.innerHTML = tools.map(name => `
            <div class="tool-item">${escapeHtml(name)}</div>
        `).join('');
    },

    async loadDangerousTools() {
        try {
            const response = await fetch('/api/settings/dangerous-tools');
            const tools = await response.json();
            state.dangerousTools = new Set(tools);
            this.renderDangerousToolsList();
        } catch (error) {
            console.error('Load dangerous tools failed:', error);
        }
    },

    renderDangerousToolsList() {
        const tools = Array.from(state.availableTools);
        if (tools.length === 0) {
            elements.dangerousToolsList.innerHTML = `<div class="dangerous-tool-item"><label style="color: var(--text-muted);">${t('noTools')}</label></div>`;
            return;
        }
        elements.dangerousToolsList.innerHTML = tools.map(name => {
            const isDangerous = state.dangerousTools.has(name);
            return `
                <div class="dangerous-tool-item ${isDangerous ? 'is-dangerous' : ''}">
                    <input type="checkbox" id="dangerous-${escapeHtml(name)}"
                           ${isDangerous ? 'checked' : ''}
                           onchange="ToolManager.toggleDangerousTool('${escapeHtml(name)}', this.checked)">
                    <label for="dangerous-${escapeHtml(name)}">${escapeHtml(name)}</label>
                </div>
            `;
        }).join('');
    },

    toggleDangerousTool(name, isDangerous) {
        if (isDangerous) {
            state.dangerousTools.add(name);
        } else {
            state.dangerousTools.delete(name);
        }
        this.renderDangerousToolsList();
    },

    async saveDangerousTools() {
        try {
            const response = await fetch('/api/settings/dangerous-tools', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(Array.from(state.dangerousTools))
            });
            const result = await response.json();
            if (result.success) {
                alert(t('dangerousToolsSaved'));
            } else {
                alert(t('saveDangerousToolsFailed'));
            }
        } catch (error) {
            alert(t('error') + ': ' + error.message);
        }
    },

    filterTools() {
        const searchTerm = elements.toolsSearch.value.toLowerCase();
        const toolItems = elements.toolsList.querySelectorAll('.tool-item');
        toolItems.forEach(item => {
            const toolName = item.textContent.toLowerCase();
            item.style.display = toolName.includes(searchTerm) ? 'block' : 'none';
        });
    },

    filterDangerousTools() {
        const searchTerm = elements.dangerousToolsSearch.value.toLowerCase();
        const toolItems = elements.dangerousToolsList.querySelectorAll('.dangerous-tool-item');
        toolItems.forEach(item => {
            const toolName = item.querySelector('label').textContent.toLowerCase();
            item.style.display = toolName.includes(searchTerm) ? 'flex' : 'none';
        });
    }
};

// 初始化和事件监听
function setupEventListeners() {
    // 聊天相关
    elements.sendBtn.addEventListener('click', () => ChatManager.sendMessage());
    elements.messageInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            ChatManager.sendMessage();
        }
    });
    elements.stopBtn.addEventListener('click', () => ChatManager.stopGeneration());

    // MCP服务器相关
    elements.addMcpBtn.addEventListener('click', () => UIManager.showModal(elements.mcpModal));
    elements.cancelMcpBtn.addEventListener('click', () => UIManager.hideModal(elements.mcpModal));
    elements.cancelMcpFormBtn.addEventListener('click', () => UIManager.hideModal(elements.mcpModal));
    elements.mcpForm.addEventListener('submit', (e) => MCPManager.addMcpServer(e));
    elements.mcpTransport.addEventListener('change', () => MCPManager.updateTransportOptions());

    // 工具相关
    elements.saveDangerousToolsBtn.addEventListener('click', () => ToolManager.saveDangerousTools());
    elements.toolsSearch.addEventListener('input', () => ToolManager.filterTools());
    elements.dangerousToolsSearch.addEventListener('input', () => ToolManager.filterDangerousTools());

    // 语言和侧边栏
    elements.langEn.addEventListener('click', () => UIManager.setLanguage('en'));
    elements.langZh.addEventListener('click', () => UIManager.setLanguage('zh'));
    elements.sidebarToggle.addEventListener('click', () => UIManager.toggleSidebar());
}

document.addEventListener('DOMContentLoaded', () => {
    MCPManager.loadMcpServers();
    ToolManager.loadTools();
    ToolManager.loadDangerousTools();
    setupEventListeners();
    UIManager.updateI18n();
});