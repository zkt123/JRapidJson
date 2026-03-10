// RapidJSON Java - A fast JSON parser and generator for Java
// This is a Java rewrite of Tencent RapidJSON (C++)
//
// Copyright (C) 2025 RapidJSON Java Contributors
// Original C++ version: Copyright (C) 2015 THL A29 Limited, a Tencent company, and Milo Yip.
//
// Licensed under the MIT License (the "License"); you may not use this file except
// in compliance with the License. You may obtain a copy of the License at
//
// http://opensource.org/licenses/MIT
//
// Unless required by applicable law or agreed to in writing, software distributed
// under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR
// CONDITIONS OF ANY KIND, either express or implied. See the License for the
// specific language governing permissions and limitations under the License.

package com.github.jrapidjson;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for Document and Value classes.
 */
public class DocumentTest {

    @Test
    public void testParseSimpleObject() {
        Document doc = new Document();
        doc.parse("{\"name\":\"John\",\"age\":30}");

        assertFalse(doc.hasParseError());
        assertTrue(doc.isObject());
        assertEquals("John", doc.get("name").getString());
        assertEquals(30, doc.get("age").getInt());
    }

    @Test
    public void testParseSimpleArray() {
        Document doc = new Document();
        doc.parse("[1, 2, 3, 4, 5]");

        assertFalse(doc.hasParseError());
        assertTrue(doc.isArray());
        assertEquals(5, doc.getSize());
        assertEquals(1, doc.get(0).getInt());
        assertEquals(5, doc.get(4).getInt());
    }

    @Test
    public void testParseNestedStructure() {
        Document doc = new Document();
        doc.parse("{\"person\":{\"name\":\"Alice\",\"address\":{\"city\":\"NYC\"}}}");

        assertFalse(doc.hasParseError());
        assertEquals("Alice", doc.get("person").get("name").getString());
        assertEquals("NYC", doc.get("person").get("address").get("city").getString());
    }

    @Test
    public void testParseTypes() {
        Document doc = new Document();
        doc.parse("{\"null\":null,\"bool\":true,\"int\":42,\"double\":3.14,\"string\":\"hello\"}");

        assertFalse(doc.hasParseError());
        assertTrue(doc.get("null").isNull());
        assertTrue(doc.get("bool").getBool());
        assertEquals(42, doc.get("int").getInt());
        assertEquals(3.14, doc.get("double").getDouble(), 0.001);
        assertEquals("hello", doc.get("string").getString());
    }

    @Test
    public void testBuildObject() {
        Document doc = new Document();
        doc.setObject();
        doc.addMember("name", "John");
        doc.addMember("age", 30);
        doc.addMember("active", true);

        assertTrue(doc.isObject());
        assertEquals(3, doc.getSize());
        assertEquals("John", doc.get("name").getString());
        assertEquals(30, doc.get("age").getInt());
        assertTrue(doc.get("active").getBool());
    }

    @Test
    public void testBuildArray() {
        Document doc = new Document();
        doc.setArray();
        doc.pushBack(1);
        doc.pushBack(2);
        doc.pushBack("three");
        doc.pushBack(true);

        assertTrue(doc.isArray());
        assertEquals(4, doc.getSize());
        assertEquals(1, doc.get(0).getInt());
        assertEquals(2, doc.get(1).getInt());
        assertEquals("three", doc.get(2).getString());
        assertTrue(doc.get(3).getBool());
    }

    @Test
    public void testStringify() {
        Document doc = new Document();
        doc.parse("{\"name\":\"John\",\"age\":30}");

        String json = RapidJson.stringify(doc);
        assertEquals("{\"name\":\"John\",\"age\":30}", json);
    }

    @Test
    public void testPrettyStringify() {
        Document doc = new Document();
        doc.parse("{\"name\":\"John\",\"age\":30}");

        String json = RapidJson.stringifyPretty(doc);
        assertTrue(json.contains("\n"));
        assertTrue(json.contains("  "));
    }

    @Test
    public void testParseEmptyObject() {
        Document doc = new Document();
        doc.parse("{}");

        assertFalse(doc.hasParseError());
        assertTrue(doc.isObject());
        assertEquals(0, doc.getSize());
    }

    @Test
    public void testParseEmptyArray() {
        Document doc = new Document();
        doc.parse("[]");

        assertFalse(doc.hasParseError());
        assertTrue(doc.isArray());
        assertEquals(0, doc.getSize());
    }

    @Test
    public void testParseEmptyString() {
        Document doc = new Document();
        doc.parse("");

        assertTrue(doc.hasParseError());
        assertEquals(ParseErrorCode.DOCUMENT_EMPTY, doc.getParseError());
    }

    @Test
    public void testParseInvalidJson() {
        Document doc = new Document();
        doc.parse("{invalid}");

        assertTrue(doc.hasParseError());
        assertEquals(ParseErrorCode.OBJECT_MISS_NAME, doc.getParseError());
    }

    @Test
    public void testUnicodeString() {
        Document doc = new Document();
        doc.parse("{\"text\":\"\\u0048\\u0065\\u006c\\u006c\\u006f\"}");

        assertFalse(doc.hasParseError());
        assertEquals("Hello", doc.get("text").getString());
    }

    @Test
    public void testEscapeSequences() {
        Document doc = new Document();
        doc.parse("{\"text\":\"Line1\\nLine2\\tTabbed\"}");

        assertFalse(doc.hasParseError());
        assertEquals("Line1\nLine2\tTabbed", doc.get("text").getString());
    }

    @Test
    public void testLargeNumber() {
        Document doc = new Document();
        doc.parse("{\"big\":9223372036854775807}");

        assertFalse(doc.hasParseError());
        assertEquals(Long.MAX_VALUE, doc.get("big").getInt64());
    }

    @Test
    public void testModifyObject() {
        Document doc = new Document();
        doc.parse("{\"a\":1}");

        doc.set("a", new Value(2));
        doc.addMember("b", 3);
        doc.removeMember("a");

        assertEquals(1, doc.getSize());
        assertEquals(3, doc.get("b").getInt());
        assertFalse(doc.hasMember("a"));
    }

    @Test
    public void testModifyArray() {
        Document doc = new Document();
        doc.parse("[1, 2, 3]");

        doc.set(1, new Value(20));
        doc.pushBack(4);
        doc.popBack();

        assertEquals(3, doc.getSize());
        assertEquals(1, doc.get(0).getInt());
        assertEquals(20, doc.get(1).getInt());
        assertEquals(3, doc.get(2).getInt());
    }

    @Test
    public void testValueEquality() {
        Value v1 = new Value(42);
        Value v2 = new Value(42);
        Value v3 = new Value(43);

        assertEquals(v1, v2);
        assertNotEquals(v1, v3);
    }

    @Test
    public void testValueCopy() {
        Value original = new Value();
        original.setObject();
        original.addMember("key", "value");

        Value copy = new Value(original);

        assertEquals(original, copy);
        // Modify original shouldn't affect copy
        original.addMember("key2", "value2");
        assertNotEquals(original.getSize(), copy.getSize());
    }

    @Test
    public void testJsonPointer() {
        Document doc = new Document();
        doc.parse("{\"person\":{\"name\":\"Alice\",\"age\":30}}");

        JsonPointer pointer = new JsonPointer("/person/name");
        Value value = pointer.get(doc);

        assertNotNull(value);
        assertEquals("Alice", value.getString());
    }

    @Test
    public void testJsonPointerArray() {
        Document doc = new Document();
        doc.parse("{\"items\":[\"a\",\"b\",\"c\"]}");

        JsonPointer pointer = new JsonPointer("/items/1");
        Value value = pointer.get(doc);

        assertNotNull(value);
        assertEquals("b", value.getString());
    }
}
