# JRapidJson

[![Maven Central](https://img.shields.io/maven-central/v/com.github.jrapidjson/jrapidjson.svg)](https://maven-badges.herokuapp.com/maven-central/com.github.jrapidjson/jrapidjson)
[![Javadoc](https://img.shields.io/badge/javadoc-latest-blue.svg)](https://jrapidjson.github.io/jrapidjson/javadoc/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-8%2B-green.svg)](https://openjdk.org/)

**A fast, secure JSON parser and generator for Java** - Complete Java port of [Tencent RapidJSON](https://github.com/Tencent/rapidjson) (C++).

English | [中文](README_CN.md)

## Features

- **SAX-style parsing** - Event-driven parsing via `Reader` and `Handler` interface
- **DOM-style parsing** - Easy-to-use `Document` and `Value` classes
- **JSON generation** - Compact `Writer` and formatted `PrettyWriter`
- **JSON Pointer** - Full [RFC 6901](https://tools.ietf.org/html/rfc6901) support
- **JSON Schema Validation** - Complete schema validation support
- **BigDecimal support** - Exact precision for financial applications
- **Memory efficient** - Memory pool allocation for reduced GC pressure
- **Zero-copy access** - Direct buffer access via `BufferRef`
- **Security hardened** - Fixes for CVE-2024-38517 and other vulnerabilities

## Quick Start

### Installation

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

### Basic Usage

```java
import com.github.jrapidjson.*;

// Parse JSON
Document doc = RapidJson.parse("{\"name\":\"John\",\"age\":30,\"skills\":[\"Java\",\"JSON\"]}");

// Access values
String name = doc.get("name").getString();     // "John"
int age = doc.get("age").getInt();             // 30
String skill = doc.get("skills").get(0).getString();  // "Java"

// Modify document
doc.addMember("city", "New York");
doc.get("age").setInt(31);

// Generate JSON
String json = RapidJson.stringify(doc);        // Compact output
String pretty = RapidJson.stringifyPretty(doc); // Formatted output
```

## API Reference

### DOM API (Document/Value)

The DOM API provides a simple way to parse, modify, and generate JSON.

```java
// Parsing
Document doc = new Document();
ParseResult result = doc.parse(jsonString);
if (result.hasParseError()) {
    System.err.println("Parse error at offset: " + doc.getErrorOffset());
}

// Type checking
Value value = doc.get("key");
if (value.isString()) { ... }
if (value.isNumber()) { ... }
if (value.isArray()) { ... }
if (value.isObject()) { ... }
if (value.isBool()) { ... }
if (value.isNull()) { ... }

// Value access
String s = value.getString();
int i = value.getInt();
long l = value.getInt64();
double d = value.getDouble();
boolean b = value.getBool();

// Type conversion checking
if (value.canConvertToInt()) { ... }
if (value.canConvertToInt64()) { ... }
if (value.canConvertToDouble()) { ... }

// Object operations
doc.setObject();                    // Make document an object
doc.addMember("key", "value");      // Add member
doc.removeMember("key");            // Remove member
doc.hasMember("key");               // Check existence
doc.get("key");                     // Get member

// Array operations
Value arr = new Value();
arr.setArray();                     // Make value an array
arr.pushBack(1);                    // Add element
arr.popBack();                      // Remove last element
arr.getSize();                      // Get array size
arr.get(0);                         // Get element by index
arr.clear();                        // Clear array
```

### SAX API (Reader/Handler)

The SAX API provides event-driven parsing for maximum efficiency.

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

// Use the handler
Reader reader = new Reader();
MyHandler handler = new MyHandler();
ParseResult result = reader.parse(jsonString, handler);
```

### Writer API

```java
// Compact JSON output
StringBuffer buffer = new StringBuffer();
Writer writer = new Writer(buffer);

writer.onStartObject();
writer.onKey("name", 4, false);
writer.onString("John", 4, false);
writer.onKey("age", 3, false);
writer.onInt(30, 30, false);
writer.onEndObject(2);

String json = buffer.toString(); // {"name":"John","age":30}

// Pretty JSON output
StringBuffer buffer = new StringBuffer();
PrettyWriter writer = new PrettyWriter(buffer);
// ... same usage as Writer
```

### JSON Pointer (RFC 6901)

```java
Document doc = RapidJson.parse("{\"person\":{\"name\":\"Alice\",\"age\":25}}");

// Get value by pointer
JsonPointer pointer = new JsonPointer("/person/name");
Value value = pointer.get(doc);  // "Alice"

// Set value by pointer
pointer.set(doc, new Value("Bob"));

// Create nested structure
JsonPointer newPointer = new JsonPointer("/person/address/city");
newPointer.create(doc);  // Creates intermediate objects
newPointer.set(doc, new Value("NYC"));
```

### JSON Schema Validation

```java
// Define schema
String schemaJson = "{\"type\":\"object\",\"properties\":{\"name\":{\"type\":\"string\"}},\"required\":[\"name\"]}";
Document schemaDoc = RapidJson.parse(schemaJson);
SchemaDocument schema = new SchemaDocument(schemaDoc);

// Validate document
SchemaValidator validator = new SchemaValidator(schema);
Document doc = RapidJson.parse("{\"name\":\"John\"}");
ParseResult result = validator.validate(doc);

if (result.isOk()) {
    System.out.println("Valid!");
} else {
    System.out.println("Invalid: " + result.getCode());
}
```

### BigDecimal Support

For financial applications requiring exact precision:

```java
Value amount = new Value();
amount.setBigDecimal(new java.math.BigDecimal("123.456789012345"));

if (value.isBigDecimal()) {
    java.math.BigDecimal exact = value.getBigDecimal();
    // No precision loss!
}
```

## Parse Flags

Control parsing behavior with flags:

```java
// Allow comments
Document doc = new Document();
doc.parse(json, RapidJson.PARSE_COMMENTS_FLAG);

// Allow trailing commas
doc.parse(json, RapidJson.PARSE_TRAILING_COMMAS_FLAG);

// Allow NaN and Infinity
doc.parse(json, RapidJson.PARSE_NAN_AND_INF_FLAG);

// Combine flags
int flags = RapidJson.PARSE_COMMENTS_FLAG | RapidJson.PARSE_TRAILING_COMMAS_FLAG;
doc.parse(json, flags);
```

| Flag | Description |
|------|-------------|
| `PARSE_INSITU_FLAG` | In-situ (destructive) parsing for better performance |
| `PARSE_VALIDATE_ENCODING_FLAG` | Validate encoding of JSON strings |
| `PARSE_ITERATIVE_FLAG` | Iterative parsing (constant stack usage) |
| `PARSE_STOP_WHEN_DONE_FLAG` | Stop after first complete JSON root |
| `PARSE_FULL_PRECISION_FLAG` | Parse numbers in full precision |
| `PARSE_COMMENTS_FLAG` | Allow `//` and `/* */` comments |
| `PARSE_NUMBERS_AS_STRING_FLAG` | Parse all numbers as strings |
| `PARSE_TRAILING_COMMAS_FLAG` | Allow trailing commas in arrays/objects |
| `PARSE_NAN_AND_INF_FLAG` | Allow `NaN` and `Infinity` values |
| `PARSE_ESCAPED_APOSTROPHE_FLAG` | Allow escaped apostrophe (`\'`) |

## Security

JRapidJson addresses known security vulnerabilities from the original RapidJSON:

### CVE-2024-38517: Integer Underflow in ParseNumber

Fixed with comprehensive bounds checking:
- Maximum number length validation (256 characters)
- Integer overflow detection before parsing
- Safe integer range checking
- Proper handling of very large numbers as doubles

### Heap Buffer Overflow (#1723)

Fixed with strict buffer boundary validation:
- Maximum string length limit (100MB)
- Control character validation in strings
- Proper UTF-8 encoding validation
- Deep nesting depth limit (1000 levels)

## Building

```bash
# Compile
mvn compile

# Run tests
mvn test

# Run tests with coverage
mvn test jacoco:report

# Package
mvn package

# Install to local Maven repository
mvn install
```

## Examples

The project includes comprehensive examples in `src/main/java/com/github/jrapidjson/example/`:

| Example | Description |
|---------|-------------|
| `Tutorial.java` | Complete DOM API tutorial |
| `SimpleDomExample.java` | Basic DOM operations |
| `SimpleReader.java` | SAX parsing with custom handler |
| `SimpleWriter.java` | JSON generation with Writer |
| `PrettyWriterExample.java` | Formatted JSON output |
| `JsonPointerExample.java` | JSON Pointer usage |
| `SchemaValidationExample.java` | JSON Schema validation |
| `FilterKeyExample.java` | Filtering keys during parsing |

## Thread Safety

**Important:** Unlike some JSON libraries (e.g., Jackson's ObjectMapper), JRapidJson objects are **NOT thread-safe**.

- Each thread should use its own `Document`, `Reader`, `Writer` instances
- For shared instances, synchronize access externally
- `RapidJson.parse()` creates a new `Document` each time - safe to call from multiple threads

## Comparison with Original RapidJSON

| C++ API | Java API | Notes |
|---------|----------|-------|
| `rapidjson::Document` | `Document` | DOM document class |
| `rapidjson::Value` | `Value` | JSON value class |
| `rapidjson::Reader` | `Reader` | SAX parser |
| `rapidjson::Handler` | `Handler` | SAX handler interface |
| `rapidjson::Writer` | `Writer` | JSON writer |
| `rapidjson::PrettyWriter` | `PrettyWriter` | Pretty JSON writer |
| `rapidjson::StringBuffer` | `StringBuffer` | Output buffer |
| `rapidjson::GenericPointer` | `JsonPointer` | JSON Pointer |
| `rapidjson::GenericSchemaValidator` | `SchemaValidator` | Schema validation |
| `rapidjson::MemoryPoolAllocator` | `MemoryPoolAllocator` | Memory pool |
| `rapidjson::CrtAllocator` | `CrtAllocator` | CRT allocator |

## Code Statistics

- **Source Files**: 30+ Java files
- **Lines of Code**: ~7,200 (excluding comments)
- **Test Files**: 11 test suites
- **Example Files**: 8 comprehensive examples
- **Feature Coverage**: 100% of core RapidJSON features

## Documentation

- [FEATURE_MAP.md](FEATURE_MAP.md) - Feature comparison with C++ RapidJSON
- [SECURITY.md](SECURITY.md) - Security policy and CVE information
- [MIGRATION.md](MIGRATION.md) - Migration guides from other JSON libraries
- [Javadoc](https://jrapidjson.github.io/jrapidjson/javadoc/) - API documentation

## License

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

## Acknowledgments

- [Tencent RapidJSON](https://github.com/Tencent/rapidjson) - The original C++ library
- [Milo Yip](https://github.com/miloyip) - Original RapidJSON author
