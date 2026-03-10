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
 * Unit tests for JsonPointer class.
 * Based on RapidJSON's pointertest.cpp
 */
public class JsonPointerTest {

    // Test JSON from original RapidJSON tests
    private static final String TEST_JSON = "{\n" +
            "    \"foo\":[\"bar\", \"baz\"],\n" +
            "    \"\" : 0,\n" +
            "    \"a/b\" : 1,\n" +
            "    \"c%d\" : 2,\n" +
            "    \"e^f\" : 3,\n" +
            "    \"g|h\" : 4,\n" +
            "    \"i\\\\j\" : 5,\n" +
            "    \"k\\\"l\" : 6,\n" +
            "    \" \" : 7,\n" +
            "    \"m~n\" : 8\n" +
            "}";

    @Test
    public void testDefaultConstructor() {
        JsonPointer p = new JsonPointer();
        assertTrue(p.isValid());
        assertEquals(0, p.getTokenCount());
    }

    @Test
    public void testParseEmpty() {
        JsonPointer p = new JsonPointer("");
        assertTrue(p.isValid());
        assertEquals(0, p.getTokenCount());
    }

    @Test
    public void testParseRootSlash() {
        JsonPointer p = new JsonPointer("/");
        assertTrue(p.isValid());
        assertEquals(1, p.getTokenCount());
        assertEquals("", p.getToken(0));
    }

    @Test
    public void testParseSimplePath() {
        JsonPointer p = new JsonPointer("/foo");
        assertTrue(p.isValid());
        assertEquals(1, p.getTokenCount());
        assertEquals("foo", p.getToken(0));
    }

    @Test
    public void testParseNestedPath() {
        JsonPointer p = new JsonPointer("/foo/0");
        assertTrue(p.isValid());
        assertEquals(2, p.getTokenCount());
        assertEquals("foo", p.getToken(0));
        assertEquals("0", p.getToken(1));
        assertEquals(0, p.getTokenIndex(1));
    }

    @Test
    public void testParseUnescapeSlash() {
        // ~1 should be unescaped to /
        JsonPointer p = new JsonPointer("/a~1b");
        assertTrue(p.isValid());
        assertEquals(1, p.getTokenCount());
        assertEquals("a/b", p.getToken(0));
    }

    @Test
    public void testParseUnescapeTilde() {
        // ~0 should be unescaped to ~
        JsonPointer p = new JsonPointer("/m~0n");
        assertTrue(p.isValid());
        assertEquals(1, p.getTokenCount());
        assertEquals("m~n", p.getToken(0));
    }

    @Test
    public void testParseEmptyToken() {
        JsonPointer p = new JsonPointer("//a");
        assertTrue(p.isValid());
        assertEquals(2, p.getTokenCount());
        assertEquals("", p.getToken(0));
        assertEquals("a", p.getToken(1));
    }

    @Test
    public void testParseValidIndex() {
        JsonPointer p = new JsonPointer("/123");
        assertTrue(p.isValid());
        assertEquals(1, p.getTokenCount());
        assertEquals("123", p.getToken(0));
        assertEquals(123, p.getTokenIndex(0));
    }

    @Test
    public void testParseInvalidIndexLeadingZero() {
        // Leading zero makes it invalid as array index
        JsonPointer p = new JsonPointer("/01");
        assertTrue(p.isValid());
        assertEquals(1, p.getTokenCount());
        assertEquals("01", p.getToken(0));
        assertEquals(-1, p.getTokenIndex(0)); // Not a valid index
    }

    @Test
    public void testParseInvalidNoSlash() {
        JsonPointer p = new JsonPointer(" ");
        assertFalse(p.isValid());
    }

    @Test
    public void testParseInvalidEscape() {
        JsonPointer p = new JsonPointer("/~");
        assertFalse(p.isValid());
    }

    @Test
    public void testParseInvalidEscape2() {
        JsonPointer p = new JsonPointer("/~2");
        assertFalse(p.isValid());
    }

    // URI Fragment tests

    @Test
    public void testParseUriFragmentEmpty() {
        JsonPointer p = new JsonPointer("#");
        assertTrue(p.isValid());
        assertEquals(0, p.getTokenCount());
    }

    @Test
    public void testParseUriFragment() {
        JsonPointer p = new JsonPointer("#/foo");
        assertTrue(p.isValid());
        assertEquals(1, p.getTokenCount());
        assertEquals("foo", p.getToken(0));
    }

    @Test
    public void testParseUriFragmentWithIndex() {
        JsonPointer p = new JsonPointer("#/foo/0");
        assertTrue(p.isValid());
        assertEquals(2, p.getTokenCount());
        assertEquals("foo", p.getToken(0));
        assertEquals("0", p.getToken(1));
        assertEquals(0, p.getTokenIndex(1));
    }

    @Test
    public void testParseUriFragmentUnescape() {
        JsonPointer p = new JsonPointer("#/a~1b");
        assertTrue(p.isValid());
        assertEquals("a/b", p.getToken(0));
    }

    @Test
    public void testParseUriFragmentPercentEncoding() {
        // %20 should decode to space
        JsonPointer p = new JsonPointer("#/%20");
        assertTrue(p.isValid());
        assertEquals(" ", p.getToken(0));
    }

    // Get tests

    @Test
    public void testGetRoot() {
        Document d = new Document();
        d.parse(TEST_JSON);
        assertTrue(d.hasParseError() == false);

        JsonPointer p = new JsonPointer("");
        Value v = p.get(d);
        assertSame(d, v);
    }

    @Test
    public void testGetSimple() {
        Document d = new Document();
        d.parse(TEST_JSON);

        JsonPointer p = new JsonPointer("/foo");
        Value v = p.get(d);
        assertNotNull(v);
        assertTrue(v.isArray());
        assertEquals(2, v.getSize());
    }

    @Test
    public void testGetArrayElement() {
        Document d = new Document();
        d.parse(TEST_JSON);

        JsonPointer p = new JsonPointer("/foo/0");
        Value v = p.get(d);
        assertNotNull(v);
        assertEquals("bar", v.getString());
    }

    @Test
    public void testGetEmptyKey() {
        Document d = new Document();
        d.parse(TEST_JSON);

        JsonPointer p = new JsonPointer("/");
        Value v = p.get(d);
        assertNotNull(v);
        assertEquals(0, v.getInt());
    }

    @Test
    public void testGetSlashInKey() {
        Document d = new Document();
        d.parse(TEST_JSON);

        JsonPointer p = new JsonPointer("/a~1b");
        Value v = p.get(d);
        assertNotNull(v);
        assertEquals(1, v.getInt());
    }

    @Test
    public void testGetTildeInKey() {
        Document d = new Document();
        d.parse(TEST_JSON);

        JsonPointer p = new JsonPointer("/m~0n");
        Value v = p.get(d);
        assertNotNull(v);
        assertEquals(8, v.getInt());
    }

    @Test
    public void testGetNonExistent() {
        Document d = new Document();
        d.parse(TEST_JSON);

        JsonPointer p = new JsonPointer("/abc");
        Value v = p.get(d);
        assertNull(v);
    }

    @Test
    public void testGetOutOfRange() {
        Document d = new Document();
        d.parse(TEST_JSON);

        JsonPointer p = new JsonPointer("/foo/2");
        Value v = p.get(d);
        assertNull(v); // Out of range
    }

    @Test
    public void testGetArrayByString() {
        Document d = new Document();
        d.parse(TEST_JSON);

        JsonPointer p = new JsonPointer("/foo/a");
        Value v = p.get(d);
        assertNull(v); // Can't access array by string
    }

    // Set tests

    @Test
    public void testSet() {
        Document d = new Document();
        d.parse(TEST_JSON);

        Value newVal = new Value(999);
        JsonPointer p = new JsonPointer("/foo/0");
        assertTrue(p.set(d, newVal));

        assertEquals(999, d.get("foo").get(0).getInt());
    }

    @Test
    public void testSetNewMember() {
        Document d = new Document();
        d.parse("{\"a\":1}");

        Value newVal = new Value(2);
        JsonPointer p = new JsonPointer("/b");
        assertTrue(p.set(d, newVal));

        assertEquals(2, d.get("b").getInt());
    }

    // Create tests

    @Test
    public void testCreateRoot() {
        Document d = new Document();
        d.setObject();

        JsonPointer p = new JsonPointer("/foo");
        Value newVal = new Value(123);
        p.create(d, newVal);

        assertEquals(123, d.get("foo").getInt());
    }

    @Test
    public void testCreateNested() {
        Document d = new Document();
        d.setObject();

        JsonPointer p = new JsonPointer("/foo/bar");
        Value newVal = new Value(456);
        p.create(d, newVal);

        assertEquals(456, d.get("foo").get("bar").getInt());
    }

    // Erase tests

    @Test
    public void testErase() {
        Document d = new Document();
        d.parse("{\"a\":1,\"b\":2}");

        JsonPointer p = new JsonPointer("/a");
        assertTrue(p.erase(d));
        assertFalse(d.hasMember("a"));
        assertEquals(1, d.getSize());
    }

    @Test
    public void testEraseArrayElement() {
        Document d = new Document();
        d.parse("[1,2,3]");

        JsonPointer p = new JsonPointer("/1");
        assertTrue(p.erase(d));
        assertEquals(2, d.getSize());
        assertEquals(1, d.get(0).getInt());
        assertEquals(3, d.get(1).getInt());
    }

    @Test
    public void testEraseRoot() {
        Document d = new Document();
        d.parse("{\"a\":1}");

        JsonPointer p = new JsonPointer("");
        assertFalse(p.erase(d)); // Cannot erase root
    }

    @Test
    public void testEraseNonExistent() {
        Document d = new Document();
        d.parse("{\"a\":1}");

        JsonPointer p = new JsonPointer("/b");
        assertFalse(p.erase(d));
    }

    // Append tests

    @Test
    public void testAppend() {
        JsonPointer p = new JsonPointer("/foo");
        JsonPointer p2 = p.append("bar");

        assertEquals("/foo/bar", p2.toString());
        assertEquals(2, p2.getTokenCount());
    }

    @Test
    public void testAppendIndex() {
        JsonPointer p = new JsonPointer("/foo");
        JsonPointer p2 = p.append(0);

        assertEquals("/foo/0", p2.toString());
    }

    @Test
    public void testAppendEmpty() {
        JsonPointer p = new JsonPointer();
        JsonPointer p2 = p.append("foo");

        assertEquals("/foo", p2.toString());
    }

    // Equality tests

    @Test
    public void testEquality() {
        JsonPointer p1 = new JsonPointer("/foo/0");
        JsonPointer p2 = new JsonPointer("/foo/0");
        JsonPointer p3 = new JsonPointer("/foo/1");

        assertEquals(p1, p2);
        assertNotEquals(p1, p3);
    }

    @Test
    public void testInequality() {
        JsonPointer p1 = new JsonPointer("/foo/0");
        JsonPointer p2 = new JsonPointer("/foo/0/1");

        assertNotEquals(p1, p2);
    }

    // Stringify tests

    @Test
    public void testToString() {
        JsonPointer p = new JsonPointer("/foo/bar");
        assertEquals("/foo/bar", p.toString());
    }

    @Test
    public void testToStringWithEscapes() {
        JsonPointer p = new JsonPointer("/a~1b");
        assertEquals("/a~1b", p.toString());
    }

    @Test
    public void testToUriFragment() {
        JsonPointer p = new JsonPointer("/foo");
        assertEquals("#/foo", p.toUriFragment());
    }

    @Test
    public void testToUriFragmentEmpty() {
        JsonPointer p = new JsonPointer();
        assertEquals("#", p.toUriFragment());
    }

    // Edge cases

    @Test
    public void testAppendToken() {
        Document d = new Document();
        d.parse("{\"foo\":[\"bar\",\"baz\"]}");

        JsonPointer p = new JsonPointer("/foo/-");
        Value v = p.get(d);
        assertNull(v); // "-" refers to non-existent element
    }

    @Test
    public void testDeepNesting() {
        Document d = new Document();
        d.parse("{\"a\":{\"b\":{\"c\":{\"d\":42}}}}");

        JsonPointer p = new JsonPointer("/a/b/c/d");
        Value v = p.get(d);
        assertNotNull(v);
        assertEquals(42, v.getInt());
    }

    @Test
    public void testNullHandling() {
        Document d = new Document();
        d.parse("{\"a\":null}");

        JsonPointer p = new JsonPointer("/a");
        Value v = p.get(d);
        assertNotNull(v);
        assertTrue(v.isNull());
    }
}
