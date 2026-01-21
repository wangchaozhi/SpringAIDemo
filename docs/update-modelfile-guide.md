# 更新 Modelfile 指南

## 新的系统提示词结构

系统提示词已更新为**只包含描述和图表**的 md-editor-v3 示例结构。

### 输出格式要求

所有回答必须包含：

1. **描述部分**：Markdown 格式的文字描述
2. **图表部分**（如果适用）：Mermaid 或 ECharts 图表

## 重新创建模型

由于 Modelfile 已更新，需要重新创建模型：

```bash
# 1. 删除旧模型（可选，如果想保留可以跳过）
ollama rm my-gemma3:4b

# 2. 使用更新后的 Modelfile 重新创建模型
ollama create my-gemma3:4b -f Modelfile.example

# 3. 验证模型
ollama list
ollama show my-gemma3:4b
```

## 示例输出格式

更新后，AI 的回答格式如下：

```markdown
## 问题标题

这里是详细的文字描述，可以包含：
- 列表项
- **加粗文本**
- *斜体文本*

### 流程图

```mermaid
flowchart TD
    A[开始] --> B[处理]
    B --> C[结束]
```

### 数据可视化

```echarts
{
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: ['A', 'B', 'C'] },
  yAxis: { type: 'value' },
  series: [{ data: [120, 200, 150], type: 'line' }]
}
```
```

## 注意事项

1. **必须包含描述**：每个回答都要有文字描述部分
2. **图表可选但推荐**：如果问题适合用图表展示，会添加相应的图表
3. **Markdown 格式**：确保所有输出都是有效的 Markdown 格式
4. **中文回答**：使用中文回答问题

## 测试

重新创建模型后，可以测试以下问题：

- "解释一下 HTTP 请求流程"（应该包含流程图）
- "展示最近一周的销售数据"（应该包含 ECharts 图表）
- "什么是单例模式？"（应该包含描述和可能的类图）
