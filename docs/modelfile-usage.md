# 使用 Modelfile 创建自定义模型

## 什么是 Modelfile

Modelfile 是 Ollama 用来创建自定义模型的配置文件。你可以在其中设置：
- **SYSTEM** - 系统提示词（会在每次调用时自动包含）
- **TEMPLATE** - 自定义 prompt 模板格式
- **PARAMETER** - 模型参数（temperature、top_p 等）

## 使用步骤

### 1. 创建 Modelfile

创建 `Modelfile` 文件（或使用项目中的 `Modelfile.example`）：

```bash
# 创建 Modelfile
cat > Modelfile << EOF
FROM gemma3:4b

SYSTEM """你是一个专业的AI助手，具有以下特点：
1. 用中文回答问题
2. 回答要准确、清晰、有帮助
3. 保持友好和专业的语气"""
EOF
```

或者使用项目中的示例文件：
```bash
cp Modelfile.example Modelfile
# 根据需要编辑 Modelfile
```

### 2. 使用 Modelfile 创建自定义模型

```bash
# 创建自定义模型（模型名：my-gemma3:4b）
ollama create my-gemma3:4b -f Modelfile

# 验证模型是否创建成功
ollama list
```

### 3. 在 Spring Boot 中使用自定义模型

修改 `application.yml`：

```yaml
spring:
  ai:
    ollama:
      chat:
        options:
          model: my-gemma3:4b  # 使用自定义模型
```

### 4. 注意事项

#### ⚠️ 系统提示词的处理

如果使用 Modelfile 中的 `SYSTEM` 指令，需要注意：

1. **Modelfile 的 SYSTEM 会与代码中的 SystemMessage 叠加**
   - Modelfile 中的 SYSTEM 会在模型层面自动添加
   - 代码中的 `SystemMessage` 也会添加
   - 这可能导致系统提示词重复

2. **推荐方案**：

   **方案 A：使用 Modelfile 的 SYSTEM（推荐）**
   - 在 Modelfile 中设置系统提示词
   - 在代码中不添加 SystemMessage
   - 优点：提示词固化在模型中，不需要每次传递

   **方案 B：使用代码中的 SystemMessage**
   - 不在 Modelfile 中设置 SYSTEM
   - 在代码中动态设置 SystemMessage
   - 优点：可以动态修改提示词

   **方案 C：两者结合**
   - Modelfile 中设置基础角色定义
   - 代码中设置具体的任务指令
   - 需要确保两者不冲突

### 5. 修改代码以支持 Modelfile

如果你想在使用 Modelfile 模型时避免重复的系统提示词，可以这样修改：

```java
// 在 application.yml 中添加配置
// use-modelfile-system: true  # 如果为 true，则不添加代码中的 SystemMessage

@Value("${spring.ai.chat.use-modelfile-system:false}")
private boolean useModelfileSystem;

private Prompt createPrompt(String userMessage, String systemPrompt) {
    List<Message> messages = new ArrayList<>();
    
    // 如果使用 Modelfile 的 SYSTEM，且没有自定义 systemPrompt，则不添加 SystemMessage
    if (!useModelfileSystem || (systemPrompt != null && !systemPrompt.trim().isEmpty())) {
        String finalSystemPrompt = systemPrompt != null && !systemPrompt.trim().isEmpty() 
                ? systemPrompt 
                : defaultSystemPrompt;
        messages.add(new SystemMessage(finalSystemPrompt));
    }
    
    messages.add(new UserMessage(userMessage));
    return new Prompt(messages);
}
```

## Modelfile 完整示例

### 编程助手模型

```bash
FROM gemma3:4b

SYSTEM """你是一个专业的编程助手。请遵循以下规则：
1. 用中文回答问题
2. 提供完整、可运行的代码示例
3. 解释代码的关键部分
4. 如果代码有问题，指出并给出修复建议
5. 对于不同编程语言，使用相应的最佳实践"""

PARAMETER temperature 0.7
PARAMETER top_p 0.9
```

### 翻译助手模型

```bash
FROM gemma3:4b

SYSTEM """你是一个专业的翻译助手。请：
1. 准确翻译中英文内容
2. 保持原文的语气和风格
3. 对专业术语提供解释
4. 如果原文有歧义，提供多种翻译选项"""
```

### 写作助手模型

```bash
FROM gemma3:4b

SYSTEM """你是一个创意写作助手。请：
1. 帮助用户进行文章创作、修改和润色
2. 保持文章的逻辑性和可读性
3. 提供具体的改进建议
4. 尊重用户的写作风格"""
```

## 管理自定义模型

```bash
# 查看所有模型（包括自定义模型）
ollama list

# 删除自定义模型
ollama rm my-gemma3:4b

# 查看模型信息
ollama show my-gemma3:4b

# 复制模型
ollama cp my-gemma3:4b my-gemma3:4b-backup
```

## 优势

使用 Modelfile 的优势：
1. ✅ **提示词固化**：系统提示词内置在模型中，不需要每次传递
2. ✅ **参数预设**：可以预设 temperature、top_p 等参数
3. ✅ **模板定制**：可以自定义 prompt 模板格式
4. ✅ **模型复用**：创建一次，多处使用
5. ✅ **版本管理**：可以为不同场景创建不同的模型版本

## 当前项目建议

对于当前项目，建议：

1. **如果提示词固定不变**：使用 Modelfile 的 SYSTEM
2. **如果需要动态修改提示词**：使用代码中的 SystemMessage
3. **如果需要两者结合**：Modelfile 设置基础角色，代码设置具体任务
