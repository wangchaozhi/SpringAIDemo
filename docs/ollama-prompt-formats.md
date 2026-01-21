# Ollama 提示词格式说明

## 支持的提示词格式

### 1. **System Prompt + Messages（当前使用）**

这是最常用的格式，类似于 OpenAI 的聊天 API。使用 `system`、`user`、`assistant` 等角色标记消息。

**当前实现方式：**
```java
// Spring AI 会自动处理消息格式
List<Message> messages = new ArrayList<>();
messages.add(new SystemMessage("你是一个有用的AI助手..."));
messages.add(new UserMessage("用户的问题"));
```

**Ollama API 格式：**
```json
{
  "model": "gemma3:4b",
  "messages": [
    {"role": "system", "content": "你是一个有用的AI助手..."},
    {"role": "user", "content": "用户的问题"}
  ]
}
```

### 2. **Modelfile 中的 SYSTEM 指令**

可以在 Modelfile 中设置默认的系统提示词，这样每次调用模型都会自动包含这个提示。

**创建 Modelfile：**
```bash
# 创建 Modelfile
cat > Modelfile << EOF
FROM gemma3:4b

SYSTEM """你是一个专业的AI助手，具有以下特点：
1. 用中文回答问题
2. 回答要准确、清晰、有帮助
3. 保持友好和专业的语气"""
EOF

# 使用 Modelfile 创建自定义模型
ollama create my-gemma3:4b -f Modelfile
```

**使用自定义模型：**
```yaml
spring:
  ai:
    ollama:
      chat:
        options:
          model: my-gemma3:4b  # 使用自定义模型
```

### 3. **TEMPLATE 模板系统**

Ollama 支持自定义模板来构造 prompt。可以在 Modelfile 中使用 `TEMPLATE` 定义 prompt 的格式。

**示例模板：**
```
TEMPLATE """{{- if .System }}<|start_header_id|>system<|end_header_id|>
{{ .System }}<|eot_id|>
{{- end }}
{{- range .Messages }}<|start_header_id|>{{ .Role }}<|end_header_id|>
{{ .Content }}<|eot_id|>
{{- end }}<|start_header_id|>assistant<|end_header_id|>
"""
```

**模板变量：**
- `.System` - 系统提示词
- `.Messages` - 消息列表
- `.Role` - 消息角色（system/user/assistant）
- `.Content` - 消息内容

### 4. **Few-Shot 示例式提示**

在提示词中包含示例，让模型学习特定的回答格式或风格。

**示例：**
```
你是一个代码审查助手。请按照以下格式回答问题：

示例1：
用户：这段代码有什么问题？
助手：代码问题：缺少空值检查。建议：添加 if (obj != null) 判断。

示例2：
用户：如何优化这个函数？
助手：优化建议：1. 使用缓存 2. 减少循环嵌套
```

### 5. **结构化输出（JSON Schema）**

Ollama 支持结构化输出，可以指定 JSON schema 让模型按照特定格式返回。

**注意：** 这需要模型支持，并且可能需要通过 Ollama API 直接调用，Spring AI 可能不完全支持。

## 当前项目使用的格式

你的项目当前使用的是 **System Prompt + Messages** 格式，这是最标准和兼容的方式：

1. ✅ **系统提示词**：通过 `SystemMessage` 设置
2. ✅ **用户消息**：通过 `UserMessage` 设置
3. ✅ **对话历史**：可以扩展支持多轮对话（需要保存历史消息）

## 如何扩展支持多轮对话

如果需要支持对话历史，可以这样修改：

```java
private Prompt createPrompt(String userMessage, String systemPrompt, List<Message> history) {
    List<Message> messages = new ArrayList<>();
    
    // 添加系统提示词
    String finalSystemPrompt = systemPrompt != null && !systemPrompt.trim().isEmpty() 
            ? systemPrompt 
            : defaultSystemPrompt;
    messages.add(new SystemMessage(finalSystemPrompt));
    
    // 添加历史消息
    if (history != null) {
        messages.addAll(history);
    }
    
    // 添加当前用户消息
    messages.add(new UserMessage(userMessage));
    
    return new Prompt(messages);
}
```

## 提示词最佳实践

1. **明确角色**：清楚地定义 AI 的角色和职责
2. **具体指令**：给出具体的行为要求，而不是模糊的描述
3. **格式要求**：如果需要特定格式，在提示词中明确说明
4. **示例引导**：使用 Few-Shot 示例来引导模型行为
5. **长度控制**：系统提示词不宜过长，建议在 500 字以内

## 示例提示词

### 编程助手
```
你是一个专业的编程助手。请遵循以下规则：
1. 用中文回答问题
2. 提供完整、可运行的代码示例
3. 解释代码的关键部分
4. 如果代码有问题，指出并给出修复建议
```

### 翻译助手
```
你是一个专业的翻译助手。请：
1. 准确翻译中英文内容
2. 保持原文的语气和风格
3. 对专业术语提供解释
4. 如果原文有歧义，提供多种翻译选项
```

### 写作助手
```
你是一个创意写作助手。请：
1. 帮助用户进行文章创作、修改和润色
2. 保持文章的逻辑性和可读性
3. 提供具体的改进建议
4. 尊重用户的写作风格
```
