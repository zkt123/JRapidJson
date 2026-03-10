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

import com.pholser.junit.quickcheck.Property;
import com.pholser.junit.quickcheck.generator.InRange;
import com.pholser.junit.quickcheck.runner.JUnitQuickcheck;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Fuzz tests using junit-quickcheck for property-based testing.
 * These tests generate random inputs to find edge cases that might be missed
 * by traditional example-based tests.
 */
@RunWith(JUnitQuickcheck.class)
public class FuzzTest {

    // ==================== String Parsing ====================

    /**
     * Property: Any valid string can be parsed and round-tripped
     */
    @Property(trials = 100)
    public void stringRoundTrip(String s) {
        // Skip strings with control characters (invalid in JSON)
        for (char c : s.toCharArray()) {
            if (c < 0x20) return;
        }

        Document doc = new Document();
        String json = "\"" + escapeJsonString(s) + "\"";
        doc.parse(json);

        if (!doc.hasParseError()) {
            String result = doc.getString();
            assertEquals(s, result);
        }
    }

    // ==================== Number Parsing ====================

    /**
     * Property: Integers round-trip correctly
     */
    @Property(trials = 100)
    public void intRoundTrip(int value) {
        Document doc = new Document();
        doc.parse(String.valueOf(value));

        assertFalse("Parse should succeed for: " + value, doc.hasParseError());
        assertEquals(value, doc.getInt());
    }

    /**
     * Property: Long integers round-trip correctly
     */
    @Property(trials = 100)
    public void longRoundTrip(long value) {
        Document doc = new Document();
        doc.parse(String.valueOf(value));

        assertFalse("Parse should succeed for: " + value, doc.hasParseError());

        // Check if value is within int range
        if (value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE) {
            assertEquals(value, doc.getInt());
        } else {
            assertEquals(value, doc.getInt64());
        }
    }

    /**
     * Property: Doubles round-trip with reasonable precision
     */
    @Property(trials = 100)
    public void doubleRoundTrip(double value) {
        // Skip special values that have specific JSON handling
        if (Double.isNaN(value) || Double.isInfinite(value)) return;

        Document doc = new Document();
        doc.parse(String.valueOf(value));

        assertFalse("Parse should succeed for: " + value, doc.hasParseError());

        double result = doc.getDouble();
        // Allow small floating-point error
        double relativeError = Math.abs(value - result) / Math.max(Math.abs(value), 1e-10);
        assertTrue("Relative error should be small for: " + value, relativeError < 1e-10);
    }

    // ==================== Array Properties ====================

    /**
     * Property: Arrays of integers maintain size and values
     */
    @Property(trials = 50)
    public void intArrayProperties(int[] values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(values[i]);
        }
        sb.append("]");

        Document doc = new Document();
        doc.parse(sb.toString());

        assertFalse("Parse should succeed", doc.hasParseError());
        assertTrue("Should be array", doc.isArray());
        assertEquals(values.length, doc.getSize());

        for (int i = 0; i < values.length; i++) {
            assertEquals(values[i], doc.get(i).getInt());
        }
    }

    // ==================== Object Properties ====================

    /**
     * Property: Objects with simple key-value pairs maintain structure
     */
    @Property(trials = 50)
    public void objectStructure(String key1, int value1, String key2, String value2) {
        // Skip invalid keys
        if (!isValidJsonKey(key1) || !isValidJsonKey(key2)) return;

        String json = "{\"" + escapeJsonString(key1) + "\":" + value1 +
                     ",\"" + escapeJsonString(key2) + "\":\"" + escapeJsonString(value2) + "\"}";

        Document doc = new Document();
        doc.parse(json);

        if (!doc.hasParseError()) {
            assertTrue("Should be object", doc.isObject());
            assertEquals(2, doc.getSize());
            assertEquals(value1, doc.get(key1).getInt());
            assertEquals(value2, doc.get(key2).getString());
        }
    }

    // ==================== Nesting Properties ====================

    /**
     * Property: Deeply nested structures parse correctly (within limits)
     */
    @Property(trials = 20)
    public void nestedStructure(@InRange(min = 1, max = 50) int depth) {
        StringBuilder json = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            json.append("{\"a\":");
        }
        json.append("1");
        for (int i = 0; i < depth; i++) {
            json.append("}");
        }

        Document doc = new Document();
        doc.parse(json.toString());

        assertFalse("Parse should succeed for depth " + depth, doc.hasParseError());

        // Navigate to the innermost value
        Value current = doc;
        for (int i = 0; i < depth; i++) {
            assertTrue("Should be object at level " + i, current.isObject());
            current = current.get("a");
        }
        assertEquals(1, current.getInt());
    }

    // ==================== Edge Cases ====================

    /**
     * Property: Empty structures are valid
     */
    @Property(trials = 10)
    public void emptyStructures(boolean isArray) {
        String json = isArray ? "[]" : "{}";
        Document doc = new Document();
        doc.parse(json);

        assertFalse("Parse should succeed", doc.hasParseError());
        assertEquals(0, doc.getSize());
        assertEquals(isArray, doc.isArray());
        assertEquals(!isArray, doc.isObject());
    }

    /**
     * Property: Whitespace around values is handled correctly
     */
    @Property(trials = 50)
    public void whitespaceHandling(int spacesBefore, int spacesAfter, int value) {
        // Limit spaces to avoid extremely long strings
        spacesBefore = Math.min(spacesBefore, 100);
        spacesAfter = Math.min(spacesAfter, 100);

        StringBuilder json = new StringBuilder();
        for (int i = 0; i < spacesBefore; i++) json.append(' ');
        json.append(value);
        for (int i = 0; i < spacesAfter; i++) json.append(' ');

        Document doc = new Document();
        doc.parse(json.toString());

        assertFalse("Parse should succeed", doc.hasParseError());
        assertEquals(value, doc.getInt());
    }

    // ==================== Helper Methods ====================

    private String escapeJsonString(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    private boolean isValidJsonKey(String key) {
        if (key == null || key.isEmpty()) return false;
        for (char c : key.toCharArray()) {
            if (c < 0x20) return false;
        }
        return true;
    }
}
