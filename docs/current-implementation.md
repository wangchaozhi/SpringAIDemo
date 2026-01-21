# 当前实现说明

## 当前使用的格式

### ✅ 当前实现：**仅使用 SYSTEM**

当前实现**只使用了 Modelfile 中的 SYSTEM 指令**，TEMPLATE 是被注释掉的。

**Modelfile.example 中的配置：**
```bash
FROM gemma3:4b

SYSTEM """你是一个专业的AI助手，必须使用 Markdown 格式输出回答..."""

# TEMPLATE 被注释掉了，未使用
# TEMPLATE """..."""
```

### 工作原理

1. **Modelfile 层面**：
   - 使用 `SYSTEM` 指令设置系统提示词
   - `TEMPLATE` 未定义，使用 Ollama 的默认模板

2. **Spring AI 层面**：
   - Spring AI 会自动将 `SystemMessage` 和 `UserMessage` 转换为 Ollama API 格式
   - 当 `use-modelfile-system: true` 时，代码中不添加 `SystemMessage`
   - Ollama 使用 Modelfile 中的 `SYSTEM` 提示词

3. **Ollama 层面**：
   - 如果没有自定义 TEMPLATE，Ollama 使用模型默认的模板格式
   - 对于 gemma3:4b，它会自动处理 system、user、assistant 消息

## SYSTEM + TEMPLATE 组合使用

如果你想同时使用 SYSTEM + TEMPLATE，可以这样做：

### 1. 启用 TEMPLATE

取消注释 Modelfile.example 中的 TEMPLATE：

```bash
FROM gemma3:4b

SYSTEM """你是一个专业的AI助手..."""

# 启用自定义模板
TEMPLATE """{{- if .System }}<|start_header_id|>system<|end_header_id|>
{{ .System }}<|eot_id|>
{{- end }}
{{- range .Messages }}<|start_header_id|>{{ .Role }}<|end_header_id|>
{{ .Content }}<|eot_id|>
{{- end }}<|start_header_id|>assistant<|end_header_id|>
"""
```

### 2. 重新创建模型

```bash
# 删除旧模型（可选）
ollama rm my-gemma3:4b

# 使用更新后的 Modelfile 重新创建
ollama create my-gemma3:4b -f Modelfile.example
```

### 3. TEMPLATE 的作用

TEMPLATE 定义了如何将消息组合成最终的 prompt：

- **`.System`** - Modelfile 中的 SYSTEM 内容
- **`.Messages`** - Spring AI 传递的消息列表（system、user、assistant）
- **`.Role`** - 消息角色
- **`.Content`** - 消息内容

### 4. 使用 TEMPLATE 的场景

**需要自定义 TEMPLATE 的情况：**
- 模型需要特定的 prompt 格式（如某些模型需要特殊的角色标记）
- 需要自定义消息之间的分隔符
- 需要特定的 prompt 结构

**不需要 TEMPLATE 的情况（当前）：**
- 使用标准模型（如 gemma3:4b），它已经支持标准的消息格式
- Spring AI 会自动处理消息格式转换
- 只需要设置系统提示词

## 当前实现总结

| 项目 | 状态 | 说明 |
|:---|:---|:---|
| **SYSTEM** | ✅ 使用中 | Modelfile 中设置了系统提示词 |
| **TEMPLATE** | ❌ 未使用 | 使用 Ollama 的默认模板 |
| **Spring AI** | ✅ 使用中 | 自动处理消息格式转换 |
| **代码中的 SystemMessage** | ⚠️ 条件使用 | 仅在用户自定义提示词时添加 |

## 推荐配置

对于当前项目，**只使用 SYSTEM 就足够了**，因为：

1. ✅ gemma3:4b 支持标准的消息格式
2. ✅ Spring AI 会自动处理格式转换
3. ✅ 不需要自定义 prompt 结构
4. ✅ 配置更简单，维护更容易

如果需要特定的 prompt 格式，再考虑启用 TEMPLATE。
