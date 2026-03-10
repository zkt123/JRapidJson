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
 * Unit tests for Writer and PrettyWriter classes.
 */
public class WriterTest {

    @Test
    public void testWriteNull() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onNull();

        assertEquals("null", buffer.toString());
    }

    @Test
    public void testWriteBool() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onBool(true);

        assertEquals("true", buffer.toString());

        buffer.clear();
        writer.onBool(false);

        assertEquals("false", buffer.toString());
    }

    @Test
    public void testWriteInt() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onInt(42);

        assertEquals("42", buffer.toString());
    }

    @Test
    public void testWriteNegativeInt() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onInt64(-42);

        assertEquals("-42", buffer.toString());
    }

    @Test
    public void testWriteDouble() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onDouble(3.14159);

        String result = buffer.toString();
        assertTrue(result.startsWith("3.14"));
    }

    @Test
    public void testWriteString() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onString("hello", 5, false);

        assertEquals("\"hello\"", buffer.toString());
    }

    @Test
    public void testWriteStringWithEscapes() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onString("hello\nworld", 11, false);

        assertEquals("\"hello\\nworld\"", buffer.toString());
    }

    @Test
    public void testWriteStringWithQuotes() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onString("say \"hi\"", 8, false);

        assertEquals("\"say \\\"hi\\\"\"", buffer.toString());
    }

    @Test
    public void testWriteEmptyObject() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onStartObject();
        writer.onEndObject(0);

        assertEquals("{}", buffer.toString());
    }

    @Test
    public void testWriteEmptyArray() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onStartArray();
        writer.onEndArray(0);

        assertEquals("[]", buffer.toString());
    }

    @Test
    public void testWriteSimpleObject() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onStartObject();
        writer.onKey("name", 4, false);
        writer.onString("John", 4, false);
        writer.onEndObject(1);

        assertEquals("{\"name\":\"John\"}", buffer.toString());
    }

    @Test
    public void testWriteSimpleArray() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        writer.onStartArray();
        writer.onInt(1);
        writer.onInt(2);
        writer.onInt(3);
        writer.onEndArray(3);

        assertEquals("[1,2,3]", buffer.toString());
    }

    @Test
    public void testPrettyWriter() {
        StringBuffer buffer = new StringBuffer();
        PrettyWriter writer = new PrettyWriter(buffer);
        writer.onStartObject();
        writer.onKey("name", 4, false);
        writer.onString("John", 4, false);
        writer.onKey("age", 3, false);
        writer.onInt(30);
        writer.onEndObject(2);

        String result = buffer.toString();
        assertTrue(result.contains("{"));
        assertTrue(result.contains("}"));
        assertTrue(result.contains("\"name\""));
        assertTrue(result.contains("\"John\""));
        assertTrue(result.contains("\"age\""));
        assertTrue(result.contains("30"));
    }

    @Test
    public void testWriteComplexValue() {
        Value root = new Value();
        root.setObject();
        root.addMember("name", "Alice");
        root.addMember("age", 25);

        Value address = new Value();
        address.setObject();
        address.addMember("city", "NYC");
        address.addMember("zip", 10001);
        root.addMember("address", address);

        Value hobbies = new Value();
        hobbies.setArray();
        hobbies.pushBack("reading");
        hobbies.pushBack("coding");
        root.addMember("hobbies", hobbies);

        String json = RapidJson.stringify(root);

        assertTrue(json.contains("\"name\":\"Alice\""));
        assertTrue(json.contains("\"age\":25"));
        assertTrue(json.contains("\"city\":\"NYC\""));
        assertTrue(json.contains("\"reading\""));
    }

    @Test
    public void testRoundTrip() {
        String original = "{\"name\":\"John\",\"age\":30,\"active\":true,\"tags\":[\"a\",\"b\"],\"data\":null}";

        Document doc = new Document();
        doc.parse(original);
        assertFalse(doc.hasParseError());

        String reproduced = RapidJson.stringify(doc);
        assertEquals(original, reproduced);
    }

    @Test
    public void testIsComplete() {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);

        assertFalse(writer.isComplete());

        writer.onNull();
        assertTrue(writer.isComplete());
    }

    @Test
    public void testReset() {
        StringBuffer buffer1 = new StringBuffer();
        StringBuffer buffer2 = new StringBuffer();
        Writer writer = new Writer(buffer1);

        writer.onNull();
        assertEquals("null", buffer1.toString());

        writer.reset(buffer2);
        writer.onBool(true);
        assertEquals("true", buffer2.toString());
    }
}
