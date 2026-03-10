# Migration Guide

This guide helps you migrate from other popular JSON libraries to JRapidJson.

## Table of Contents

- [From Jackson](#from-jackson)
- [From Gson](#from-gson)
- [From org.json](#from-orgjson)

---

## From Jackson

### Dependency

**Jackson:**
```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.15.0</version>
</dependency>
```

**JRapidJson:**
```xml
<dependency>
    <groupId>com.github.jrapidjson</groupId>
    <artifactId>jrapidjson</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Parsing JSON

**Jackson:**
```java
import com.fasterxml.jackson.databind.ObjectMapper;

ObjectMapper mapper = new ObjectMapper();
JsonNode root = mapper.readTree(jsonString);
String name = root.get("name").asText();
int age = root.get("age").asInt();
```

**JRapidJson:**
```java
import com.github.jrapidjson.Document;

Document doc = new Document();
doc.parse(jsonString);
String name = doc.get("name").getString();
int age = doc.get("age").getInt();
```

### Creating JSON

**Jackson:**
```java
ObjectMapper mapper = new ObjectMapper();
ObjectNode root = mapper.createObjectNode();
root.put("name", "John");
root.put("age", 30);
String json = mapper.writeValueAsString(root);
```

**JRapidJson:**
```java
Document doc = new Document();
doc.setObject();
doc.addMember("name", "John");
doc.addMember("age", 30);
String json = RapidJson.stringify(doc);
```

### Arrays

**Jackson:**
```java
ArrayNode array = mapper.createArrayNode();
array.add(1);
array.add(2);
array.add(3);
```

**JRapidJson:**
```java
Value array = new Value();
array.setArray();
array.pushBack(1);
array.pushBack(2);
array.pushBack(3);
```

### Nested Objects

**Jackson:**
```java
ObjectNode person = mapper.createObjectNode();
person.put("name", "John");

ObjectNode address = mapper.createObjectNode();
address.put("city", "New York");
person.set("address", address);
```

**JRapidJson:**
```java
Document person = new Document();
person.setObject();
person.addMember("name", "John");

Value address = new Value();
address.setObject();
address.set("city", "New York");
person.addMember("address", address);
```

### Type Checking

**Jackson:**
```java
if (node.isTextual()) { ... }
if (node.isInt()) { ... }
if (node.isArray()) { ... }
```

**JRapidJson:**
```java
if (value.isString()) { ... }
if (value.isInt()) { ... }
if (value.isArray()) { ... }
```

### Key Differences

| Feature | Jackson | JRapidJson |
|---------|---------|----------------|
| Thread Safety | ObjectMapper is thread-safe | Document/Reader are NOT thread-safe |
| Null Handling | `node.isNull()` | `value.isNull()` |
| Missing Key | Returns null node | `hasMember()` check first |
| Type Coercion | Automatic | Explicit, use `canConvertTo*()` |

---

## From Gson

### Dependency

**Gson:**
```xml
<dependency>
    <groupId>com.google.code.gson</groupId>
    <artifactId>gson</artifactId>
    <version>2.10.1</version>
</dependency>
```

**JRapidJson:**
```xml
<dependency>
    <groupId>com.github.jrapidjson</groupId>
    <artifactId>jrapidjson</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Parsing JSON

**Gson:**
```java
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

Gson gson = new Gson();
JsonObject root = JsonParser.parseString(jsonString).getAsJsonObject();
String name = root.get("name").getAsString();
int age = root.get("age").getAsInt();
```

**JRapidJson:**
```java
import com.github.jrapidjson.Document;

Document doc = new Document();
doc.parse(jsonString);
String name = doc.get("name").getString();
int age = doc.get("age").getInt();
```

### Object Binding

**Gson:**
```java
Gson gson = new Gson();
Person person = gson.fromJson(jsonString, Person.class);
String json = gson.toJson(person);
```

**JRapidJson:**
```java
// JRapidJson focuses on DOM/SAX APIs
// For object binding, manually construct:
Document doc = new Document();
doc.parse(jsonString);
Person person = new Person();
person.name = doc.get("name").getString();
person.age = doc.get("age").getInt();

// Or implement a Handler for SAX-style parsing
```

### Creating JSON

**Gson:**
```java
JsonObject root = new JsonObject();
root.addProperty("name", "John");
root.addProperty("age", 30);
String json = gson.toJson(root);
```

**JRapidJson:**
```java
Document doc = new Document();
doc.setObject();
doc.addMember("name", "John");
doc.addMember("age", 30);
String json = RapidJson.stringify(doc);
```

### Pretty Printing

**Gson:**
```java
Gson gson = new GsonBuilder().setPrettyPrinting().create();
String pretty = gson.toJson(object);
```

**JRapidJson:**
```java
String pretty = RapidJson.stringifyPretty(doc);
```

### Key Differences

| Feature | Gson | JRapidJson |
|---------|------|----------------|
| Object Binding | Built-in | Manual or custom |
| Thread Safety | Gson instance is thread-safe | Document is NOT thread-safe |
| Immutable | JsonElement is immutable | Value is mutable |
| Null Handling | `JsonNull.INSTANCE` | `value.isNull()` |

---

## From org.json

### Dependency

**org.json:**
```xml
<dependency>
    <groupId>org.json</groupId>
    <artifactId>json</artifactId>
    <version>20231013</version>
</dependency>
```

**JRapidJson:**
```xml
<dependency>
    <groupId>com.github.jrapidjson</groupId>
    <artifactId>jrapidjson</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Parsing JSON

**org.json:**
```java
import org.json.JSONObject;
import org.json.JSONArray;

JSONObject obj = new JSONObject(jsonString);
String name = obj.getString("name");
int age = obj.getInt("age");
JSONArray arr = obj.getJSONArray("items");
```

**JRapidJson:**
```java
import com.github.jrapidjson.Document;

Document doc = new Document();
doc.parse(jsonString);
String name = doc.get("name").getString();
int age = doc.get("age").getInt();
Value arr = doc.get("items");
```

### Creating JSON

**org.json:**
```java
JSONObject obj = new JSONObject();
obj.put("name", "John");
obj.put("age", 30);
String json = obj.toString();
```

**JRapidJson:**
```java
Document doc = new Document();
doc.setObject();
doc.addMember("name", "John");
doc.addMember("age", 30);
String json = RapidJson.stringify(doc);
```

### Arrays

**org.json:**
```java
JSONArray arr = new JSONArray();
arr.put(1);
arr.put(2);
arr.put(3);
int item = arr.getInt(0);
```

**JRapidJson:**
```java
Value arr = new Value();
arr.setArray();
arr.pushBack(1);
arr.pushBack(2);
arr.pushBack(3);
int item = arr.get(0).getInt();
```

### Key Checking

**org.json:**
```java
if (obj.has("name")) { ... }
if (obj.isNull("field")) { ... }
```

**JRapidJson:**
```java
if (doc.hasMember("name")) { ... }
if (doc.get("field").isNull()) { ... }
```

### Iteration

**org.json:**
```java
for (String key : obj.keySet()) {
    Object value = obj.get(key);
}
```

**JRapidJson:**
```java
for (String key : doc.getMemberNames()) {
    Value value = doc.get(key);
}
```

### Key Differences

| Feature | org.json | JRapidJson |
|---------|----------|----------------|
| Exception on Error | Throws JSONException | Returns error code |
| Type Safety | Runtime casts | Type check methods |
| Memory | Standard allocation | Memory pool option |
| SAX API | No | Yes (Reader/Handler) |

---

## Common Migration Patterns

### Error Handling

**Typical Pattern (other libraries):**
```java
try {
    // Parse and access
} catch (JsonException e) {
    // Handle error
}
```

**JRapidJson Pattern:**
```java
Document doc = new Document();
doc.parse(jsonString);

if (doc.hasParseError()) {
    System.err.println("Error at offset " + doc.getErrorOffset() +
                       ": " + doc.getErrorMessage());
    return;
}

// Safe to access values
```

### Type-Safe Access

**Recommended Pattern:**
```java
Value value = doc.get("amount");

// Check type before accessing
if (value.isNumber()) {
    // For financial data, use BigDecimal
    if (value.isBigDecimal()) {
        BigDecimal amount = value.getBigDecimal();
    } else if (value.canConvertToInt()) {
        int amount = value.getInt();
    } else {
        double amount = value.getDouble();
    }
}
```

### Thread Safety

**Important:** Unlike Jackson's ObjectMapper, JRapidJson objects are NOT thread-safe.

```java
// BAD: Shared instance without synchronization
private static final Document sharedDoc = new Document();

// GOOD: New instance per use
public void parseJson(String json) {
    Document doc = new Document();  // Create new instance
    doc.parse(json);
    // Use doc...
}

// ALSO GOOD: Synchronized access
private final Document sharedDoc = new Document();

public synchronized void parseJson(String json) {
    sharedDoc.parse(json);
    // Use sharedDoc...
}
```

---

## Need Help?

If you encounter issues during migration:

1. Check the [examples](src/main/java/com/github/rapidjson/example/) directory
2. Read the [REVIEW.md](REVIEW.md) for feature coverage
3. Review [SECURITY.md](SECURITY.md) for security considerations
4. Open an issue on GitHub
