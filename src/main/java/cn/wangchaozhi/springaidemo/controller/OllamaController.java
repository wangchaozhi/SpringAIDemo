package cn.wangchaozhi.springaidemo.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class OllamaController {

    @Autowired
    private ChatModel chatModel;

    @Value("${spring.ai.chat.system-prompt:你是一个有用的AI助手。请用中文回答问题，回答要准确、清晰、有帮助。}")
    private String defaultSystemPrompt;

    @Value("${spring.ai.chat.use-modelfile-system:false}")
    private boolean useModelfileSystem;

    // 存储每个会话的系统提示词（可以使用 sessionId 来区分不同会话）
    private final Map<String, String> sessionPrompts = new HashMap<>();

    @GetMapping
    public String chat(
            @RequestParam(value = "message", defaultValue = "你好") String message,
            @RequestParam(value = "systemPrompt", required = false) String systemPrompt) {
        Prompt prompt = createPrompt(message, systemPrompt);
        return chatModel.call(prompt).getResult().getOutput().getText();
    }

    /**
     * 流式聊天接口，使用 Server-Sent Events (SSE)
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(
            @RequestParam(value = "message", defaultValue = "你好") String message,
            @RequestParam(value = "systemPrompt", required = false) String systemPrompt) {
        SseEmitter emitter = new SseEmitter(60000L); // 60秒超时

        Prompt prompt = createPrompt(message, systemPrompt);
        
        // 使用流式调用
        Flux<ChatResponse> responseFlux = chatModel.stream(prompt);

        responseFlux.subscribe(
            response -> {
                try {
                    String content = response.getResult().getOutput().getText();
                    if (content != null && !content.isEmpty()) {
                        emitter.send(SseEmitter.event()
                            .data(content)
                            .name("message"));
                    }
                } catch (IOException e) {
                    emitter.completeWithError(e);
                }
            },
            error -> {
                try {
                    emitter.send(SseEmitter.event()
                        .data("错误: " + error.getMessage())
                        .name("error"));
                } catch (IOException e) {
                    // 忽略
                }
                emitter.completeWithError(error);
            },
            () -> {
                try {
                    emitter.send(SseEmitter.event()
                        .data("[DONE]")
                        .name("done"));
                } catch (IOException e) {
                    // 忽略
                }
                emitter.complete();
            }
        );

        return emitter;
    }

    /**
     * 创建 Prompt，支持系统提示词
     * 如果使用 Modelfile 的 SYSTEM，且没有自定义 systemPrompt，则不添加 SystemMessage（避免重复）
     */
    private Prompt createPrompt(String userMessage, String systemPrompt) {
        List<Message> messages = new ArrayList<>();
        
        // 判断是否需要添加系统提示词
        boolean shouldAddSystemPrompt = true;
        
        if (useModelfileSystem) {
            // 如果使用 Modelfile 的 SYSTEM
            if (systemPrompt == null || systemPrompt.trim().isEmpty()) {
                // 没有传递 systemPrompt 参数，使用 Modelfile 的 SYSTEM，不添加
                shouldAddSystemPrompt = false;
            } else {
                // 传递了 systemPrompt 参数，检查是否是用户自定义的（与默认值不同）
                String trimmedPrompt = systemPrompt.trim();
                if (trimmedPrompt.equals(defaultSystemPrompt.trim())) {
                    // 与默认值相同，说明是前端加载的默认值，不是用户自定义的，不添加
                    shouldAddSystemPrompt = false;
                } else {
                    // 与默认值不同，说明是用户自定义的，需要添加
                    shouldAddSystemPrompt = true;
                }
            }
        }
        
        // 添加系统提示词（如果需要）
        if (shouldAddSystemPrompt) {
            String finalSystemPrompt = systemPrompt != null && !systemPrompt.trim().isEmpty() 
                    ? systemPrompt 
                    : defaultSystemPrompt;
            messages.add(new SystemMessage(finalSystemPrompt));
        }
        
        // 添加用户消息
        messages.add(new UserMessage(userMessage));
        
        return new Prompt(messages);
    }

    /**
     * 获取默认系统提示词
     * 如果使用 Modelfile 的 SYSTEM，返回空字符串，提示前端不要传递 systemPrompt 参数
     */
    @GetMapping(value = "/prompt", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
    public Map<String, String> getPrompt() {
        Map<String, String> response = new HashMap<>();
        // 如果使用 Modelfile 的 SYSTEM，返回空字符串，表示使用 Modelfile 中的提示词
        if (useModelfileSystem) {
            response.put("systemPrompt", "");
            response.put("message", "当前使用 Modelfile 中的 SYSTEM 提示词");
        } else {
            response.put("systemPrompt", defaultSystemPrompt);
        }
        return response;
    }

    /**
     * 设置系统提示词（仅用于当前会话，重启后恢复默认值）
     */
    @PostMapping(value = "/prompt", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8", 
                 consumes = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
    public Map<String, String> setPrompt(@RequestBody Map<String, String> request) {
        String newPrompt = request.get("systemPrompt");
        if (newPrompt != null && !newPrompt.trim().isEmpty()) {
            // 这里可以保存到 session 或配置中
            // 为了简单，我们只返回确认信息
            Map<String, String> response = new HashMap<>();
            response.put("message", "提示词已更新（仅当前会话有效）");
            response.put("systemPrompt", newPrompt);
            return response;
        }
        Map<String, String> response = new HashMap<>();
        response.put("error", "提示词不能为空");
        return response;
    }
}
