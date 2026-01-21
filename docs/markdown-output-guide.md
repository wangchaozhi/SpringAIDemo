# Markdown 输出格式指南

## 概述

AI 助手已配置为使用 **Markdown 格式**输出所有回答，支持 md-editor-v3 的所有特性。

## 支持的 Markdown 特性

### 1. 基础语法

- **加粗文本**：`**加粗**` → **加粗**
- *斜体文本*：`*斜体*` → *斜体*
- ~~删除线~~：`~~删除线~~` → ~~删除线~~
- `行内代码`：`` `代码` `` → `代码`
- [超链接](https://github.com)：`[文本](URL)` → [文本](URL)
- 上标：`x^2^` → x^2^
- 下标：`H~2~O` → H~2~O

### 2. 标题

```markdown
# 一级标题
## 二级标题
### 三级标题
```

### 3. 列表

**有序列表：**
```markdown
1. 第一项
2. 第二项
3. 第三项
```

**无序列表：**
```markdown
- 项目 1
- 项目 2
- 项目 3
```

**任务列表：**
```markdown
- [ ] 未完成任务
- [x] 已完成任务
```

### 4. 代码块

**行内代码：**
`` `code` ``

**代码块（带语法高亮）：**
````markdown
```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello World");
    }
}
```
````

### 5. 引用

```markdown
> 这是一段引用文本
> 可以多行
```

### 6. 表格

```markdown
| 列1 | 列2 | 列3 |
|:---|:---:|---:|
| 左对齐 | 居中 | 右对齐 |
| 数据1 | 数据2 | 数据3 |
```

### 7. 数学公式

**行内公式：**
```markdown
这是行内公式：$E = mc^2$
```

**块级公式：**
```markdown
$$
\int_{-\infty}^{\infty} e^{-x^2} dx = \sqrt{\pi}
$$
```

### 8. Mermaid 图表

**流程图：**
````markdown
```mermaid
flowchart TD
    A[开始] --> B{判断}
    B -->|是| C[执行A]
    B -->|否| D[执行B]
    C --> E[结束]
    D --> E
```
````

**时序图：**
````markdown
```mermaid
sequenceDiagram
    participant A as 用户
    participant B as 系统
    A->>B: 请求
    B-->>A: 响应
```
````

### 9. ECharts 图表

````markdown
```echarts
{
  tooltip: {
    trigger: 'axis'
  },
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
  },
  yAxis: {
    type: 'value'
  },
  series: [{
    data: [150, 230, 224, 218, 135, 147, 260],
    type: 'line'
  }]
}
```
````

### 10. 提示框（Admonitions）

````markdown
!!! note 提示
这是一个提示框
!!!

!!! warning 警告
这是一个警告框
!!!

!!! success 成功
操作成功完成
!!!
````

支持的类型：note、abstract、info、tip、success、question、warning、failure、danger、bug、example、quote、hint、caution、error、attention

### 11. 图片

```markdown
![图片描述](图片URL)
```

## 配置说明

### 系统提示词

系统提示词已配置为要求 AI 使用 Markdown 格式输出。可以在以下位置修改：

1. **Modelfile**（如果使用自定义模型）：
   ```bash
   SYSTEM """你是一个专业的AI助手，必须使用 Markdown 格式输出回答..."""
   ```

2. **application.yml**：
   ```yaml
   spring:
     ai:
       chat:
         system-prompt: |
           你是一个专业的AI助手，必须使用 Markdown 格式输出回答...
   ```

### 前端配置

前端已配置为使用 `github` 预览主题，支持所有 Markdown 特性：

```vue
<MdPreview 
  :modelValue="message.content"
  :theme="'light'"
  :previewTheme="'github'"
  :codeTheme="'github'"
  :mermaidConfig="{ theme: 'default' }"
  :sanitize="false"
/>
```

## 使用示例

### 示例 1：技术问题回答

**用户提问：**
```
如何实现单例模式？
```

**AI 回答（Markdown 格式）：**
```markdown
## 单例模式实现

单例模式确保一个类只有一个实例。以下是几种实现方式：

### 1. 饿汉式

```java
public class Singleton {
    private static final Singleton instance = new Singleton();
    
    private Singleton() {}
    
    public static Singleton getInstance() {
        return instance;
    }
}
```

### 2. 懒汉式（线程安全）

```java
public class Singleton {
    private static volatile Singleton instance;
    
    private Singleton() {}
    
    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
}
```

### 对比

| 方式 | 优点 | 缺点 |
|:---|:---|:---|
| 饿汉式 | 线程安全，实现简单 | 类加载时就创建，可能浪费内存 |
| 懒汉式 | 延迟加载，节省内存 | 需要同步，性能略低 |
```

### 示例 2：流程图说明

**用户提问：**
```
解释一下用户登录流程
```

**AI 回答（包含 Mermaid 图表）：**
```markdown
## 用户登录流程

```mermaid
flowchart TD
    A[用户输入账号密码] --> B{验证格式}
    B -->|格式错误| C[提示格式错误]
    B -->|格式正确| D[查询数据库]
    D --> E{用户是否存在}
    E -->|不存在| F[提示用户不存在]
    E -->|存在| G{密码是否正确}
    G -->|错误| H[提示密码错误]
    G -->|正确| I[生成 Token]
    I --> J[返回登录成功]
```
```

## 注意事项

1. **代码块语言标识**：使用代码块时，务必指定语言类型（如 `java`、`python`、`javascript` 等），以便正确高亮
2. **数学公式**：使用 `$` 包裹行内公式，`$$` 包裹块级公式
3. **图表语法**：Mermaid 和 ECharts 需要使用对应的代码块类型
4. **表格对齐**：使用 `:---`、`:---:`、`---:` 分别表示左对齐、居中、右对齐

## 测试

你可以尝试以下问题来测试 Markdown 输出：

1. "用 Markdown 格式解释一下 Spring Boot 的自动配置原理"
2. "画一个流程图说明 HTTP 请求处理过程"
3. "用表格对比一下 Java 和 Python 的优缺点"
4. "写一个单例模式的代码示例"

AI 会以完整的 Markdown 格式回答这些问题。
