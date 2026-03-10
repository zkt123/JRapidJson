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
 * Unit tests for Reader class.
 */
public class ReaderTest {

    @Test
    public void testParseNull() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("null", handler);

        assertTrue(result.isOk());
        assertEquals("null", handler.lastValue);
    }

    @Test
    public void testParseTrue() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("true", handler);

        assertTrue(result.isOk());
        assertEquals("bool:true", handler.lastValue);
    }

    @Test
    public void testParseFalse() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("false", handler);

        assertTrue(result.isOk());
        assertEquals("bool:false", handler.lastValue);
    }

    @Test
    public void testParseNumber() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("42", handler);

        assertTrue(result.isOk());
        assertEquals("int:42", handler.lastValue);
    }

    @Test
    public void testParseNegativeNumber() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("-42", handler);

        assertTrue(result.isOk());
        assertEquals("int64:-42", handler.lastValue);
    }

    @Test
    public void testParseDouble() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("3.14159", handler);

        assertTrue(result.isOk());
        assertEquals("double:3.14159", handler.lastValue);
    }

    @Test
    public void testParseScientificNotation() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("1.5e10", handler);

        assertTrue(result.isOk());
        assertEquals("double:1.5E10", handler.lastValue);
    }

    @Test
    public void testParseString() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("\"hello world\"", handler);

        assertTrue(result.isOk());
        assertEquals("string:hello world", handler.lastValue);
    }

    @Test
    public void testParseStringWithEscapes() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("\"hello\\nworld\"", handler);

        assertTrue(result.isOk());
        assertEquals("string:hello\nworld", handler.lastValue);
    }

    @Test
    public void testParseEmptyArray() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("[]", handler);

        assertTrue(result.isOk());
        assertEquals("array:0", handler.lastValue);
    }

    @Test
    public void testParseArray() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("[1, 2, 3]", handler);

        assertTrue(result.isOk());
        assertEquals("array:3", handler.lastValue);
    }

    @Test
    public void testParseEmptyObject() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("{}", handler);

        assertTrue(result.isOk());
        assertEquals("object:0", handler.lastValue);
    }

    @Test
    public void testParseObject() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("{\"a\": 1, \"b\": 2}", handler);

        assertTrue(result.isOk());
        assertEquals("object:2", handler.lastValue);
    }

    @Test
    public void testParseComplexObject() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("{\"name\":\"John\",\"age\":30,\"active\":true}", handler);

        assertTrue(result.isOk());
        assertEquals("object:3", handler.lastValue);
    }

    @Test
    public void testParseNestedObject() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        String json = "{\"outer\":{\"inner\":{\"value\":42}}}";
        ParseResult result = reader.parse(json, handler);

        assertTrue(result.isOk());
    }

    @Test
    public void testParseWhitespace() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("  \n\t  42  \n\t  ", handler);

        assertTrue(result.isOk());
        assertEquals("int:42", handler.lastValue);
    }

    @Test
    public void testParseEmptyDocument() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("", handler);

        assertFalse(result.isOk());
        assertEquals(ParseErrorCode.DOCUMENT_EMPTY, result.getCode());
    }

    @Test
    public void testParseInvalidValue() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("invalid", handler);

        assertFalse(result.isOk());
        assertEquals(ParseErrorCode.VALUE_INVALID, result.getCode());
    }

    @Test
    public void testParseTrailingComma() {
        // Without trailing comma flag, should fail
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("[1, 2, 3,]", handler);

        assertFalse(result.isOk());

        // With trailing comma flag, should succeed
        reader = new Reader(RapidJson.PARSE_TRAILING_COMMAS_FLAG);
        handler = new TestHandler();
        result = reader.parse("[1, 2, 3,]", handler);

        assertTrue(result.isOk());
    }

    @Test
    public void testParseComments() {
        // Without comments flag, should fail
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();
        ParseResult result = reader.parse("{\"a\":1}//comment", handler);

        assertFalse(result.isOk());

        // With comments flag and stop when done, should succeed
        reader = new Reader(RapidJson.PARSE_COMMENTS_FLAG | RapidJson.PARSE_STOP_WHEN_DONE_FLAG);
        handler = new TestHandler();
        result = reader.parse("{\"a\":1}//comment\n", handler);

        assertTrue(result.isOk());
    }

    // Security tests for CVE-2024-38517

    @Test
    public void testIntegerOverflowProtection() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();

        // Very large number that would cause integer overflow in C++
        ParseResult result = reader.parse("999999999999999999999999999999", handler);

        // Should handle gracefully (either parse as double or report error)
        // Not crash or produce incorrect result
        assertTrue(result.isOk() || result.getCode() == ParseErrorCode.NUMBER_OUT_OF_RANGE ||
                   result.getCode() == ParseErrorCode.NUMBER_TOO_BIG);
    }

    @Test
    public void testNegativeIntegerOverflowProtection() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();

        // Very large negative number
        ParseResult result = reader.parse("-999999999999999999999999999999", handler);

        // Should handle gracefully
        assertTrue(result.isOk() || result.getCode() == ParseErrorCode.NUMBER_OUT_OF_RANGE ||
                   result.getCode() == ParseErrorCode.NUMBER_TOO_BIG);
    }

    @Test
    public void testMaxSafeInteger() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();

        // 2^53 - 1 (max safe integer)
        ParseResult result = reader.parse("9007199254740991", handler);

        assertTrue(result.isOk());
    }

    // Security tests for Heap buffer overflow (#1723)

    @Test
    public void testStringBoundaryCheck() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();

        // String with control characters should fail
        ParseResult result = reader.parse("\"\u0001\"", handler);

        assertFalse(result.isOk());
        assertEquals(ParseErrorCode.STRING_ESCAPE_INVALID, result.getCode());
    }

    @Test
    public void testUnicodeSurrogatePairValidation() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();

        // Valid surrogate pair
        ParseResult result = reader.parse("\"\\uD834\\uDD1E\"", handler);

        assertTrue(result.isOk());
    }

    @Test
    public void testInvalidSurrogatePair() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();

        // Low surrogate without high surrogate
        ParseResult result = reader.parse("\"\\uDD1E\"", handler);

        assertFalse(result.isOk());
        assertEquals(ParseErrorCode.STRING_UNICODE_SURROGATE_INVALID, result.getCode());
    }

    @Test
    public void testDeepNesting() {
        Reader reader = new Reader();
        TestHandler handler = new TestHandler();

        // Create deeply nested structure
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            sb.append("{\"a\":");
        }
        sb.append("1");
        for (int i = 0; i < 1001; i++) {
            sb.append("}");
        }

        ParseResult result = reader.parse(sb.toString(), handler);

        // Should fail with termination (nesting too deep)
        assertFalse(result.isOk());
        assertEquals(ParseErrorCode.TERMINATION, result.getCode());
    }

    /**
     * Test handler that records parse events
     */
    private static class TestHandler extends BaseHandler {
        String lastValue;

        @Override
        public boolean onNull() {
            lastValue = "null";
            return true;
        }

        @Override
        public boolean onBool(boolean value) {
            lastValue = "bool:" + value;
            return true;
        }

        @Override
        public boolean onInt(int value) {
            lastValue = "int:" + value;
            return true;
        }

        @Override
        public boolean onInt64(long value) {
            lastValue = "int64:" + value;
            return true;
        }

        @Override
        public boolean onDouble(double value) {
            lastValue = "double:" + value;
            return true;
        }

        @Override
        public boolean onString(String str, int length, boolean copy) {
            lastValue = "string:" + str;
            return true;
        }

        @Override
        public boolean onEndObject(int memberCount) {
            lastValue = "object:" + memberCount;
            return true;
        }

        @Override
        public boolean onEndArray(int elementCount) {
            lastValue = "array:" + elementCount;
            return true;
        }
    }
}
