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

import java.util.Stack;

/**
 * A JSON document for DOM-style parsing and manipulation.
 * Corresponds to rapidjson::GenericDocument in the C++ version.
 *
 * <h2>Thread Safety</h2>
 * <p>Document instances are <b>NOT thread-safe</b>. Each thread should use its own
 * Document instance, or synchronize external access.</p>
 *
 * <p><b>Thread-safe usage example:</b></p>
 * <pre>
 * // Good: One document per thread
 * Document doc = new Document();
 * doc.parse(json);
 *
 * // Bad: Shared document without synchronization
 * // sharedDoc.parse(json); // Race condition!
 *
 * // Good: Read-only access from multiple threads (after parsing complete)
 * // If the document is not modified after parsing, reading is safe
 * </pre>
 *
 * <h2>Memory Management</h2>
 * <p>Documents use a MemoryPoolAllocator for efficient memory allocation.
 * For best performance with multiple documents, reuse the allocator:</p>
 * <pre>
 * MemoryPoolAllocator allocator = new MemoryPoolAllocator();
 * for (String json : jsonList) {
 *     Document doc = new Document(allocator);
 *     doc.parse(json);
 *     // Process doc
 *     allocator.clear(); // Reuse memory
 * }
 * </pre>
 */
public class Document extends Value {

    private Allocator allocator;
    private ParseResult parseResult;
    private Reader reader;

    // Stack for building DOM
    private Stack<Value> valueStack;
    private Stack<String> keyStack;
    private Stack<Integer> countStack;

    /**
     * Default constructor
     */
    public Document() {
        this(new MemoryPoolAllocator());
    }

    /**
     * Constructor with allocator
     */
    public Document(Allocator allocator) {
        super();
        this.allocator = allocator;
        this.parseResult = new ParseResult();
        this.reader = new Reader();
        this.valueStack = new Stack<>();
        this.keyStack = new Stack<>();
        this.countStack = new Stack<>();
    }

    /**
     * Constructor with parse flags
     */
    public Document(int parseFlags) {
        this();
        this.reader = new Reader(parseFlags);
    }

    // ==================== Parsing methods ====================

    /**
     * Parse JSON string
     */
    public Document parse(String json) {
        return parse(json, RapidJson.PARSE_DEFAULT_FLAGS);
    }

    /**
     * Parse JSON string with flags
     */
    public Document parse(String json, int flags) {
        // Reset state
        setNull();
        valueStack.clear();
        keyStack.clear();
        countStack.clear();
        parseResult.clear();

        // Create a handler that builds the DOM
        DocumentHandler handler = new DocumentHandler();

        // Parse
        reader = new Reader(flags);
        parseResult = reader.parse(json, handler);

        return this;
    }

    /**
     * Parse JSON string (static method)
     */
    public static Document parseString(String json) {
        Document doc = new Document();
        doc.parse(json);
        return doc;
    }

    /**
     * Parse JSON string with flags (static method)
     */
    public static Document parseString(String json, int flags) {
        Document doc = new Document(flags);
        doc.parse(json, flags);
        return doc;
    }

    // ==================== Parse result accessors ====================

    /**
     * Check if there was a parse error
     */
    public boolean hasParseError() {
        return parseResult.isError();
    }

    /**
     * Get parse error code
     */
    public ParseErrorCode getParseError() {
        return parseResult.getCode();
    }

    /**
     * Get parse error offset
     */
    public long getErrorOffset() {
        return parseResult.getOffset();
    }

    /**
     * Get parse result
     */
    public ParseResult getParseResult() {
        return parseResult;
    }

    /**
     * Get error message
     */
    public String getErrorMessage() {
        return parseResult.getErrorMessage();
    }

    // ==================== Allocator access ====================

    /**
     * Get allocator
     */
    public Allocator getAllocator() {
        return allocator;
    }

    // ==================== Document Handler ====================

    /**
     * Internal handler that builds the DOM structure
     */
    private class DocumentHandler implements Handler {

        @Override
        public boolean onNull() {
            Value v = new Value(ValueType.NULL_TYPE);
            addValue(v);
            return true;
        }

        @Override
        public boolean onBool(boolean value) {
            Value v = new Value(value);
            addValue(v);
            return true;
        }

        @Override
        public boolean onInt(int value) {
            Value v = new Value(value);
            addValue(v);
            return true;
        }

        @Override
        public boolean onUint(long value) {
            Value v = new Value(value);
            addValue(v);
            return true;
        }

        @Override
        public boolean onInt64(long value) {
            Value v = new Value(value);
            addValue(v);
            return true;
        }

        @Override
        public boolean onUint64(long value) {
            Value v = new Value(value);
            addValue(v);
            return true;
        }

        @Override
        public boolean onDouble(double value) {
            Value v = new Value(value);
            addValue(v);
            return true;
        }

        @Override
        public boolean onRawNumber(String str, int length, boolean copy) {
            Value v = new Value(str);
            addValue(v);
            return true;
        }

        @Override
        public boolean onString(String str, int length, boolean copy) {
            Value v = new Value(str);
            addValue(v);
            return true;
        }

        @Override
        public boolean onStartObject() {
            Value obj = new Value(ValueType.OBJECT_TYPE);
            valueStack.push(obj);
            countStack.push(0);
            return true;
        }

        @Override
        public boolean onKey(String str, int length, boolean copy) {
            keyStack.push(str);
            return true;
        }

        @Override
        public boolean onEndObject(int memberCount) {
            Value obj = valueStack.pop();
            countStack.pop();
            addValue(obj);
            return true;
        }

        @Override
        public boolean onStartArray() {
            Value arr = new Value(ValueType.ARRAY_TYPE);
            valueStack.push(arr);
            countStack.push(0);
            return true;
        }

        @Override
        public boolean onEndArray(int elementCount) {
            Value arr = valueStack.pop();
            countStack.pop();
            addValue(arr);
            return true;
        }

        private void addValue(Value v) {
            if (valueStack.isEmpty()) {
                // This is the root value
                copyFrom(v);
            } else {
                Value top = valueStack.peek();
                if (top.isObject()) {
                    // Add to object
                    String key = keyStack.pop();
                    top.set(key, v);
                } else if (top.isArray()) {
                    // Add to array
                    top.pushBack(v);
                }
            }
        }
    }

    // ==================== Utility methods ====================

    @Override
    public String toString() {
        return RapidJson.stringify(this);
    }

    /**
     * Get pretty-printed JSON string
     */
    public String toPrettyString() {
        return RapidJson.stringifyPretty(this);
    }
}
