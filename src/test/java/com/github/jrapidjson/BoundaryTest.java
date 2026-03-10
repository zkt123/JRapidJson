package com.github.jrapidjson;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Boundary condition tests for RapidJSON Java.
 * Tests edge cases, security limits, and error handling.
 */
public class BoundaryTest {

    // ==================== Nesting Depth Tests ====================

    @Test
    public void testMaxNestingDepth() {
        // Create JSON at exactly max depth (1000)
        StringBuilder json = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            json.append("{\"a\":");
        }
        json.append("null");
        for (int i = 0; i < 1000; i++) {
            json.append("}");
        }

        Document doc = new Document();
        doc.parse(json.toString());
        assertFalse("Should parse at max depth", doc.hasParseError());
    }

    @Test
    public void testExceedMaxNestingDepth() {
        // Create JSON exceeding max depth (1001)
        StringBuilder json = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            json.append("{\"a\":");
        }
        json.append("null");
        for (int i = 0; i < 1001; i++) {
            json.append("}");
        }

        Document doc = new Document();
        doc.parse(json.toString());
        assertTrue("Should fail at depth > max", doc.hasParseError());
        assertEquals(ParseErrorCode.TERMINATION, doc.getParseError());
    }

    @Test
    public void testMaxArrayNestingDepth() {
        // Create JSON with arrays at exactly max depth
        StringBuilder json = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            json.append("[");
        }
        json.append("null");
        for (int i = 0; i < 1000; i++) {
            json.append("]");
        }

        Document doc = new Document();
        doc.parse(json.toString());
        assertFalse("Should parse at max depth", doc.hasParseError());
    }

    // ==================== Number Boundary Tests ====================

    @Test
    public void testMaxIntValue() {
        String json = String.valueOf(Integer.MAX_VALUE);
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isNumber());
        assertEquals(Integer.MAX_VALUE, doc.getInt());
    }

    @Test
    public void testMinIntValue() {
        String json = String.valueOf(Integer.MIN_VALUE);
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isNumber());
        assertEquals(Integer.MIN_VALUE, doc.getInt());
    }

    @Test
    public void testMaxLongValue() {
        String json = String.valueOf(Long.MAX_VALUE);
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isNumber());
        assertEquals(Long.MAX_VALUE, doc.getInt64());
    }

    @Test
    public void testMinLongValue() {
        String json = String.valueOf(Long.MIN_VALUE);
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isNumber());
        assertEquals(Long.MIN_VALUE, doc.getInt64());
    }

    @Test
    public void testLargePositiveNumber() {
        // Number larger than Long.MAX_VALUE should be parsed as double
        String json = "9223372036854775808"; // Long.MAX_VALUE + 1
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isNumber());
    }

    @Test
    public void testVeryLargeNumber() {
        // Very large number that overflows long
        String json = "999999999999999999999999999999";
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isDouble());
    }

    @Test
    public void testNumberWithLeadingZero() {
        // Leading zeros are not allowed in JSON
        String json = "0123";
        Document doc = new Document();
        doc.parse(json);
        assertTrue("Should reject number with leading zero", doc.hasParseError());
    }

    @Test
    public void testNegativeZero() {
        String json = "-0";
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isNumber());
    }

    @Test
    public void testVerySmallDouble() {
        String json = "1.7976931348623157E308"; // Near Double.MAX_VALUE
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isDouble());
    }

    @Test
    public void testNegativeExponent() {
        String json = "1.0E-308";
        Document doc = new Document();
        doc.parse(json);
        assertFalse(doc.hasParseError());
        assertTrue(doc.isDouble());
    }

    // ==================== String Boundary Tests ====================

    @Test
    public void testEmptyString() {
        Document doc = new Document();
        doc.parse("\"\"");
        assertFalse(doc.hasParseError());
        assertTrue(doc.isString());
        assertEquals("", doc.getString());
    }

    @Test
    public void testStringLength() {
        StringBuilder sb = new StringBuilder();
        sb.append("\"");
        for (int i = 0; i < 10000; i++) {
            sb.append("a");
        }
        sb.append("\"");

        Document doc = new Document();
        doc.parse(sb.toString());
        assertFalse(doc.hasParseError());
        assertTrue(doc.isString());
        assertEquals(10000, doc.getStringLength());
    }

    @Test
    public void testAllEscapeSequences() {
        Document doc = new Document();
        doc.parse("\"\\\"\\\\\\/\\b\\f\\n\\r\\t\"");
        assertFalse(doc.hasParseError());
        assertEquals("\"\\/\b\f\n\r\t", doc.getString());
    }

    @Test
    public void testUnicodeEscape() {
        Document doc = new Document();
        doc.parse("\"\\u0041\\u0042\\u0043\""); // ABC
        assertFalse(doc.hasParseError());
        assertEquals("ABC", doc.getString());
    }

    @Test
    public void testUnicodeEscapeSurrogatePair() {
        Document doc = new Document();
        // Emoji: 😀 = U+1F600, encoded as surrogate pair \uD83D\uDE00
        doc.parse("\"\\uD83D\\uDE00\"");
        assertFalse(doc.hasParseError());
        assertEquals("\uD83D\uDE00", doc.getString());
    }

    @Test
    public void testInvalidUnicodeEscape() {
        Document doc = new Document();
        doc.parse("\"\\uGGGG\"");
        assertTrue("Should reject invalid unicode escape", doc.hasParseError());
    }

    @Test
    public void testUnterminatedString() {
        Document doc = new Document();
        doc.parse("\"unterminated");
        assertTrue("Should reject unterminated string", doc.hasParseError());
    }

    @Test
    public void testControlCharacterInString() {
        // Control characters (except those with escape sequences) are not allowed
        Document doc = new Document();
        doc.parse("\"\u0001\""); // SOH control character
        assertTrue("Should reject control character", doc.hasParseError());
    }

    // ==================== Object Boundary Tests ====================

    @Test
    public void testEmptyObject() {
        Document doc = new Document();
        doc.parse("{}");
        assertFalse(doc.hasParseError());
        assertTrue(doc.isObject());
        assertEquals(0, doc.getSize());
    }

    @Test
    public void testLargeObject() {
        StringBuilder json = new StringBuilder("{");
        for (int i = 0; i < 1000; i++) {
            if (i > 0) json.append(",");
            json.append("\"key").append(i).append("\":").append(i);
        }
        json.append("}");

        Document doc = new Document();
        doc.parse(json.toString());
        assertFalse(doc.hasParseError());
        assertTrue(doc.isObject());
        assertEquals(1000, doc.getSize());
    }

    @Test
    public void testDuplicateKeys() {
        // JSON allows duplicate keys (RFC 8259)
        Document doc = new Document();
        doc.parse("{\"a\":1,\"a\":2}");
        assertFalse(doc.hasParseError());
        // Last value wins
        assertEquals(2, doc.get("a").getInt());
    }

    @Test
    public void testNestedObjects() {
        Document doc = new Document();
        doc.parse("{\"a\":{\"b\":{\"c\":{\"d\":1}}}}");
        assertFalse(doc.hasParseError());
        assertEquals(1, doc.get("a").get("b").get("c").get("d").getInt());
    }

    // ==================== Array Boundary Tests ====================

    @Test
    public void testEmptyArray() {
        Document doc = new Document();
        doc.parse("[]");
        assertFalse(doc.hasParseError());
        assertTrue(doc.isArray());
        assertEquals(0, doc.getSize());
    }

    @Test
    public void testLargeArray() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < 10000; i++) {
            if (i > 0) json.append(",");
            json.append(i);
        }
        json.append("]");

        Document doc = new Document();
        doc.parse(json.toString());
        assertFalse(doc.hasParseError());
        assertTrue(doc.isArray());
        assertEquals(10000, doc.getSize());
    }

    @Test
    public void testMixedArray() {
        Document doc = new Document();
        doc.parse("[null, true, false, 42, 3.14, \"hello\", [], {}]");
        assertFalse(doc.hasParseError());
        assertTrue(doc.isArray());
        assertEquals(8, doc.getSize());
    }

    // ==================== Error Handling Tests ====================

    @Test
    public void testEmptyDocument() {
        Document doc = new Document();
        doc.parse("");
        assertTrue("Should reject empty document", doc.hasParseError());
    }

    @Test
    public void testWhitespaceOnly() {
        Document doc = new Document();
        doc.parse("   \t\n\r   ");
        assertTrue("Should reject whitespace-only document", doc.hasParseError());
    }

    @Test
    public void testTrailingCommaInObject() {
        Document doc = new Document();
        doc.parse("{\"a\":1,}");
        // Standard JSON doesn't allow trailing commas
        assertTrue("Should reject trailing comma", doc.hasParseError());
    }

    @Test
    public void testTrailingCommaInArray() {
        Document doc = new Document();
        doc.parse("[1,]");
        assertTrue("Should reject trailing comma", doc.hasParseError());
    }

    @Test
    public void testMissingValueInObject() {
        Document doc = new Document();
        doc.parse("{\"key\":}");
        assertTrue("Should reject missing value", doc.hasParseError());
    }

    @Test
    public void testMissingKeyInObject() {
        Document doc = new Document();
        doc.parse("{:1}");
        assertTrue("Should reject missing key", doc.hasParseError());
    }

    @Test
    public void testUnquotedKey() {
        Document doc = new Document();
        doc.parse("{key:1}");
        assertTrue("Should reject unquoted key", doc.hasParseError());
    }

    @Test
    public void testSingleQuotedString() {
        Document doc = new Document();
        doc.parse("'hello'");
        assertTrue("Should reject single-quoted string", doc.hasParseError());
    }

    @Test
    public void testTrailingData() {
        Document doc = new Document();
        doc.parse("{} extra");
        assertTrue("Should reject trailing data", doc.hasParseError());
    }

    @Test
    public void testMultipleRootValues() {
        Document doc = new Document();
        doc.parse("{}{}");
        assertTrue("Should reject multiple root values", doc.hasParseError());
    }

    // ==================== Type Validation Tests ====================

    @Test(expected = IllegalStateException.class)
    public void testGetIntFromString() {
        Value v = new Value("not a number");
        v.getInt();
    }

    @Test(expected = IllegalStateException.class)
    public void testGetStringFromNumber() {
        Value v = new Value(42);
        v.getString();
    }

    @Test(expected = IllegalStateException.class)
    public void testGetBoolFromNull() {
        Value v = new Value();
        v.getBool();
    }

    @Test(expected = IllegalStateException.class)
    public void testGetDoubleFromObject() {
        Value v = new Value(ValueType.OBJECT_TYPE);
        v.getDouble();
    }

    // ==================== canConvert Tests ====================

    @Test
    public void testCanConvertToInt() {
        Value small = new Value(42);
        assertTrue(small.canConvertToInt());

        Value large = new Value(Long.MAX_VALUE);
        assertFalse(large.canConvertToInt());

        Value dbl = new Value(3.14);
        assertFalse(dbl.canConvertToInt());

        Value str = new Value("42");
        assertFalse(str.canConvertToInt());
    }

    @Test
    public void testCanConvertToInt64() {
        Value small = new Value(42);
        assertTrue(small.canConvertToInt64());

        Value large = new Value(Long.MAX_VALUE);
        assertTrue(large.canConvertToInt64());

        Value dbl = new Value(3.14);
        assertFalse(dbl.canConvertToInt64());

        Value exactDbl = new Value(42.0);
        assertTrue(exactDbl.canConvertToInt64());
    }

    @Test
    public void testCanConvertToDouble() {
        Value num = new Value(42);
        assertTrue(num.canConvertToDouble());

        Value dbl = new Value(3.14);
        assertTrue(dbl.canConvertToDouble());

        Value str = new Value("3.14");
        assertFalse(str.canConvertToDouble());
    }

    // ==================== Special Value Tests ====================

    @Test
    public void testNullValue() {
        Document doc = new Document();
        doc.parse("null");
        assertFalse(doc.hasParseError());
        assertTrue(doc.isNull());
    }

    @Test
    public void testTrueValue() {
        Document doc = new Document();
        doc.parse("true");
        assertFalse(doc.hasParseError());
        assertTrue(doc.isBool());
        assertTrue(doc.getBool());
    }

    @Test
    public void testFalseValue() {
        Document doc = new Document();
        doc.parse("false");
        assertFalse(doc.hasParseError());
        assertTrue(doc.isBool());
        assertFalse(doc.getBool());
    }

    @Test
    public void testInvalidLiteral() {
        Document doc = new Document();
        doc.parse("nul");
        assertTrue("Should reject 'nul'", doc.hasParseError());

        doc = new Document();
        doc.parse("tru");
        assertTrue("Should reject 'tru'", doc.hasParseError());

        doc = new Document();
        doc.parse("fals");
        assertTrue("Should reject 'fals'", doc.hasParseError());
    }

    // ==================== Whitespace Tests ====================

    @Test
    public void testWhitespaceAroundValue() {
        Document doc = new Document();
        doc.parse("  \t\n  42  \t\n  ");
        assertFalse(doc.hasParseError());
        assertEquals(42, doc.getInt());
    }

    @Test
    public void testNoWhitespaceBetweenTokens() {
        Document doc = new Document();
        doc.parse("{\"key\":\"value\"}");
        assertFalse(doc.hasParseError());
    }

    // ==================== MemoryPoolAllocator Tests ====================

    @Test
    public void testAllocatorMalloc() {
        MemoryPoolAllocator allocator = new MemoryPoolAllocator();
        byte[] bytes = allocator.malloc(100);
        assertNotNull(bytes);
        assertEquals(104, bytes.length); // Aligned to 8 bytes: (100 + 7) & ~7 = 104
    }

    @Test
    public void testAllocatorMallocRef() {
        MemoryPoolAllocator allocator = new MemoryPoolAllocator();
        BufferRef ref = allocator.mallocRef(100);
        assertNotNull(ref);
        assertEquals(104, ref.getLength()); // Aligned to 8 bytes
    }

    @Test
    public void testAllocatorReuse() {
        MemoryPoolAllocator allocator = new MemoryPoolAllocator(1024);

        // First allocation
        BufferRef ref1 = allocator.mallocRef(100);
        ref1.set(0, (byte) 42);

        // Second allocation should use same chunk
        BufferRef ref2 = allocator.mallocRef(100);
        ref2.set(0, (byte) 84);

        // Verify values
        assertEquals(42, ref1.get(0));
        assertEquals(84, ref2.get(0));

        // Clear and reuse
        allocator.clear();
        BufferRef ref3 = allocator.mallocRef(100);
        // Memory should be reset but still allocated from pool
        assertNotNull(ref3);
    }

    @Test
    public void testAllocatorLargeAllocation() {
        MemoryPoolAllocator allocator = new MemoryPoolAllocator(1024);

        // Allocation larger than chunk capacity should create new chunk
        BufferRef ref = allocator.mallocRef(2048);
        assertNotNull(ref);
        assertEquals(2048, ref.getLength());
    }

    @Test
    public void testBufferRefOperations() {
        MemoryPoolAllocator allocator = new MemoryPoolAllocator();
        BufferRef ref = allocator.mallocRef(10);

        // Test set/get
        for (int i = 0; i < 10; i++) {
            ref.set(i, (byte) i);
        }
        for (int i = 0; i < 10; i++) {
            assertEquals(i, ref.get(i));
        }

        // Test copyFrom
        byte[] src = {10, 11, 12};
        ref.copyFrom(src, 0, 0, 3);
        assertEquals(10, ref.get(0));
        assertEquals(11, ref.get(1));
        assertEquals(12, ref.get(2));

        // Test copyTo
        byte[] dest = new byte[3];
        ref.copyTo(0, dest, 0, 3);
        assertArrayEquals(src, dest);

        // Test toArray
        byte[] copy = ref.toArray();
        assertEquals(16, copy.length); // Aligned size
    }
}
