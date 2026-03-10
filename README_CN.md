# JRapidJson

[![Javadoc](https://img.shields.io/badge/javadoc-latest-blue.svg)](https://jrapidjson.github.io/jrapidjson/javadoc/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-8%2B-green.svg)](https://openjdk.org/)

**快速、安全的 Java JSON 解析器和生成器** - [Tencent RapidJSON](https://github.com/Tencent/rapidjson) (C++) 的完整 Java 移植版本。

[English](README.md) | 中文

## 特性

- **SAX 风格解析** - 通过 `Reader` 和 `Handler` 接口进行事件驱动解析
- **DOM 风格解析** - 易于使用的 `Document` 和 `Value` 类
- **JSON 生成** - 紧凑的 `Writer` 和格式化的 `PrettyWriter`
- **JSON Pointer** - 完整支持 [RFC 6901](https://tools.ietf.org/html/rfc6901)
- **JSON Schema 验证** - 完整的 Schema 验证支持
- **BigDecimal 支持** - 金融应用的精确精度
- **内存高效** - 内存池分配减少 GC 压力
- **零拷贝访问** - 通过 `BufferRef` 直接访问缓冲区
- **安全加固** - 修复 CVE-2024-38517 及其他漏洞

## 快速开始

### 安装

**Maven:**
```xml
<dependency>
    <groupId>com.github.jrapidjson</groupId>
    <artifactId>jrapidjson</artifactId>
    <version>1.0.0</version>
</dependency>
```

**Gradle:**
```groovy
implementation 'com.github.jrapidjson:jrapidjson:1.0.0'
```

### 基本用法

```java
import com.github.jrapidjson.*;

// 解析 JSON
Document doc = RapidJson.parse("{\"name\":\"John\",\"age\":30,\"skills\":[\"Java\",\"JSON\"]}");

// 访问值
String name = doc.get("name").getString();     // "John"
int age = doc.get("age").getInt();             // 30
String skill = doc.get("skills").get(0).getString();  // "Java"

// 修改文档
doc.addMember("city", "New York");
doc.get("age").setInt(31);

// 生成 JSON
String json = RapidJson.stringify(doc);        // 紧凑输出
String pretty = RapidJson.stringifyPretty(doc); // 格式化输出
```

## API 参考

### DOM API (Document/Value)

DOM API 提供了一种简单的方式来解析、修改和生成 JSON。

```java
// 解析
Document doc = new Document();
ParseResult result = doc.parse(jsonString);
if (result.hasParseError()) {
    System.err.println("解析错误位置: " + doc.getErrorOffset());
}

// 类型检查
Value value = doc.get("key");
if (value.isString()) { ... }
if (value.isNumber()) { ... }
if (value.isArray()) { ... }
if (value.isObject()) { ... }
if (value.isBool()) { ... }
if (value.isNull()) { ... }

// 值访问
String s = value.getString();
int i = value.getInt();
long l = value.getInt64();
double d = value.getDouble();
boolean b = value.getBool();

// 类型转换检查
if (value.canConvertToInt()) { ... }
if (value.canConvertToInt64()) { ... }
if (value.canConvertToDouble()) { ... }

// 对象操作
doc.setObject();                    // 将文档设为对象
doc.addMember("key", "value");      // 添加成员
doc.removeMember("key");            // 删除成员
doc.hasMember("key");               // 检查是否存在
doc.get("key");                     // 获取成员

// 数组操作
Value arr = new Value();
arr.setArray();                     // 将值设为数组
arr.pushBack(1);                    // 添加元素
arr.popBack();                      // 删除最后一个元素
arr.getSize();                      // 获取数组大小
arr.get(0);                         // 按索引获取元素
arr.clear();                        // 清空数组
```

### SAX API (Reader/Handler)

SAX API 提供事件驱动解析以获得最大效率。

```java
public class MyHandler implements Handler {
    @Override
    public boolean onNull() {
        System.out.println("null");
        return true;
    }

    @Override
    public boolean onBool(boolean b) {
        System.out.println("bool: " + b);
        return true;
    }

    @Override
    public boolean onInt(int i, long l, boolean copy) {
        System.out.println("int: " + i);
        return true;
    }

    @Override
    public boolean onUint(int i, long l, boolean copy) {
        System.out.println("uint: " + i);
        return true;
    }

    @Override
    public boolean onInt64(long i, boolean copy) {
        System.out.println("int64: " + i);
        return true;
    }

    @Override
    public boolean onUint64(long i, boolean copy) {
        System.out.println("uint64: " + i);
        return true;
    }

    @Override
    public boolean onDouble(double d, boolean copy) {
        System.out.println("double: " + d);
        return true;
    }

    @Override
    public boolean onString(String str, int length, boolean copy) {
        System.out.println("string: " + str);
        return true;
    }

    @Override
    public boolean onStartObject() {
        System.out.println("{");
        return true;
    }

    @Override
    public boolean onKey(String key, int length, boolean copy) {
        System.out.println("key: " + key);
        return true;
    }

    @Override
    public boolean onEndObject(int memberCount) {
        System.out.println("}");
        return true;
    }

    @Override
    public boolean onStartArray() {
        System.out.println("[");
        return true;
    }

    @Override
    public boolean onEndArray(int elementCount) {
        System.out.println("]");
        return true;
    }
}

// 使用处理器
Reader reader = new Reader();
MyHandler handler = new MyHandler();
ParseResult result = reader.parse(jsonString, handler);
```

### Writer API

```java
// 紧凑 JSON 输出
StringBuffer buffer = new StringBuffer();
Writer writer = new Writer(buffer);

writer.onStartObject();
writer.onKey("name", 4, false);
writer.onString("John", 4, false);
writer.onKey("age", 3, false);
writer.onInt(30, 30, false);
writer.onEndObject(2);

String json = buffer.toString(); // {"name":"John","age":30}

// 格式化 JSON 输出
StringBuffer buffer = new StringBuffer();
PrettyWriter writer = new PrettyWriter(buffer);
// ... 与 Writer 用法相同
```

### JSON Pointer (RFC 6901)

```java
Document doc = RapidJson.parse("{\"person\":{\"name\":\"Alice\",\"age\":25}}");

// 通过指针获取值
JsonPointer pointer = new JsonPointer("/person/name");
Value value = pointer.get(doc);  // "Alice"

// 通过指针设置值
pointer.set(doc, new Value("Bob"));

// 创建嵌套结构
JsonPointer newPointer = new JsonPointer("/person/address/city");
newPointer.create(doc);  // 创建中间对象
newPointer.set(doc, new Value("NYC"));
```

### JSON Schema 验证

```java
// 定义 Schema
String schemaJson = "{\"type\":\"object\",\"properties\":{\"name\":{\"type\":\"string\"}},\"required\":[\"name\"]}";
Document schemaDoc = RapidJson.parse(schemaJson);
SchemaDocument schema = new SchemaDocument(schemaDoc);

// 验证文档
SchemaValidator validator = new SchemaValidator(schema);
Document doc = RapidJson.parse("{\"name\":\"John\"}");
ParseResult result = validator.validate(doc);

if (result.isOk()) {
    System.out.println("验证通过!");
} else {
    System.out.println("验证失败: " + result.getCode());
}
```

### BigDecimal 支持

用于需要精确精度的金融应用：

```java
Value amount = new Value();
amount.setBigDecimal(new java.math.BigDecimal("123.456789012345"));

if (value.isBigDecimal()) {
    java.math.BigDecimal exact = value.getBigDecimal();
    // 无精度损失!
}
```

## 解析标志

使用标志控制解析行为：

```java
// 允许注释
Document doc = new Document();
doc.parse(json, RapidJson.PARSE_COMMENTS_FLAG);

// 允许尾随逗号
doc.parse(json, RapidJson.PARSE_TRAILING_COMMAS_FLAG);

// 允许 NaN 和 Infinity
doc.parse(json, RapidJson.PARSE_NAN_AND_INF_FLAG);

// 组合标志
int flags = RapidJson.PARSE_COMMENTS_FLAG | RapidJson.PARSE_TRAILING_COMMAS_FLAG;
doc.parse(json, flags);
```

| 标志 | 描述 |
|------|------|
| `PARSE_INSITU_FLAG` | 原地（破坏性）解析以获得更好性能 |
| `PARSE_VALIDATE_ENCODING_FLAG` | 验证 JSON 字符串的编码 |
| `PARSE_ITERATIVE_FLAG` | 迭代解析（恒定栈使用） |
| `PARSE_STOP_WHEN_DONE_FLAG` | 第一个完整 JSON 根解析完成后停止 |
| `PARSE_FULL_PRECISION_FLAG` | 以完整精度解析数字 |
| `PARSE_COMMENTS_FLAG` | 允许 `//` 和 `/* */` 注释 |
| `PARSE_NUMBERS_AS_STRING_FLAG` | 将所有数字解析为字符串 |
| `PARSE_TRAILING_COMMAS_FLAG` | 允许数组/对象中的尾随逗号 |
| `PARSE_NAN_AND_INF_FLAG` | 允许 `NaN` 和 `Infinity` 值 |
| `PARSE_ESCAPED_APOSTROPHE_FLAG` | 允许转义撇号（`\'`） |

## 安全性

JRapidJson 修复了原始 RapidJSON 的已知安全漏洞：

### CVE-2024-38517: ParseNumber 整数下溢

通过全面的边界检查修复：
- 最大数字长度验证（256 个字符）
- 解析前进行整数溢出检测
- 安全的整数范围检查
- 正确将超大数字作为 double 处理

### 堆缓冲区溢出 (#1723)

通过严格的缓冲区边界验证修复：
- 最大字符串长度限制（100MB）
- 字符串中的控制字符验证
- 正确的 UTF-8 编码验证
- 深度嵌套限制（1000 层）

## 构建

```bash
# 编译
mvn compile

# 运行测试
mvn test

# 运行测试并生成覆盖率报告
mvn test jacoco:report

# 打包
mvn package

# 安装到本地 Maven 仓库
mvn install
```

## 示例

项目在 `src/main/java/com/github/jrapidjson/example/` 目录下包含完整的示例：

| 示例 | 描述 |
|------|------|
| `Tutorial.java` | 完整的 DOM API 教程 |
| `SimpleDomExample.java` | 基本 DOM 操作 |
| `SimpleReader.java` | 使用自定义处理器的 SAX 解析 |
| `SimpleWriter.java` | 使用 Writer 生成 JSON |
| `PrettyWriterExample.java` | 格式化 JSON 输出 |
| `JsonPointerExample.java` | JSON Pointer 用法 |
| `SchemaValidationExample.java` | JSON Schema 验证 |
| `FilterKeyExample.java` | 解析时过滤键 |

## 线程安全

**重要：** 与某些 JSON 库（如 Jackson 的 ObjectMapper）不同，JRapidJson 对象**不是线程安全的**。

- 每个线程应使用自己的 `Document`、`Reader`、`Writer` 实例
- 对于共享实例，需要在外部同步访问
- `RapidJson.parse()` 每次都会创建新的 `Document` - 可以安全地从多个线程调用

## 与原始 RapidJSON 的对比

| C++ API | Java API | 说明 |
|---------|----------|------|
| `rapidjson::Document` | `Document` | DOM 文档类 |
| `rapidjson::Value` | `Value` | JSON 值类 |
| `rapidjson::Reader` | `Reader` | SAX 解析器 |
| `rapidjson::Handler` | `Handler` | SAX 处理器接口 |
| `rapidjson::Writer` | `Writer` | JSON 写入器 |
| `rapidjson::PrettyWriter` | `PrettyWriter` | 格式化 JSON 写入器 |
| `rapidjson::StringBuffer` | `StringBuffer` | 输出缓冲区 |
| `rapidjson::GenericPointer` | `JsonPointer` | JSON Pointer |
| `rapidjson::GenericSchemaValidator` | `SchemaValidator` | Schema 验证器 |
| `rapidjson::MemoryPoolAllocator` | `MemoryPoolAllocator` | 内存池 |
| `rapidjson::CrtAllocator` | `CrtAllocator` | CRT 分配器 |

## 代码统计

- **源文件**: 30+ 个 Java 文件
- **代码行数**: ~7,200 行（不含注释）
- **测试文件**: 11 个测试套件
- **示例文件**: 8 个完整示例
- **功能覆盖**: 100% 覆盖核心 RapidJSON 功能

## 文档

- [FEATURE_MAP.md](FEATURE_MAP.md) - 与 C++ RapidJSON 的功能对比
- [SECURITY.md](SECURITY.md) - 安全策略和 CVE 信息
- [MIGRATION.md](MIGRATION.md) - 从其他 JSON 库迁移指南
- [Javadoc](https://jrapidjson.github.io/jrapidjson/javadoc/) - API 文档

## 许可证

MIT License

```
Copyright (c) 2025 JRapidJson Contributors

Original RapidJSON (C++):
Copyright (C) 2015 THL A29 Limited, a Tencent company, and Milo Yip.

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## 致谢

- [Tencent RapidJSON](https://github.com/Tencent/rapidjson) - 原始 C++ 库
- [Milo Yip](https://github.com/miloyip) - RapidJSON 原作者
