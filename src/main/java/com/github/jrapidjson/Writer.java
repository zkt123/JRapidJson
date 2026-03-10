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

import java.math.BigDecimal;

/**
 * JSON writer implementation.
 * Generates JSON text by events.
 * Corresponds to rapidjson::Writer in the C++ version.
 *
 * <h2>Thread Safety</h2>
 * <p>Writer instances are <b>NOT thread-safe</b>. If multiple threads need to write JSON,
 * create separate Writer instances or synchronize external access.</p>
 *
 * <p><b>Thread-safe usage example:</b></p>
 * <pre>
 * // Good: One writer per thread
 * StringBuffer buffer = new StringBuffer();
 * Writer writer = new Writer(buffer);
 * writer.onStartObject();
 * writer.onKey("name");
 * writer.onString("value");
 * writer.onEndObject();
 *
 * // Bad: Shared writer without synchronization
 * // sharedWriter.onString("value"); // WARNING: Race condition
 * </pre>
 */
public class Writer implements Handler {

    private static final int DEFAULT_MAX_DECIMAL_PLACES = 324;
    private static final int DEFAULT_LEVEL_DEPTH = 32;

    protected OutputStream stream;
    protected int[] levelStack;
    protected int levelStackSize;
    protected int maxDecimalPlaces;
    protected boolean hasRoot;

    /**
     * Constructor with output stream
     */
    public Writer(OutputStream stream) {
        this.stream = stream;
        this.levelStack = new int[DEFAULT_LEVEL_DEPTH];
        this.levelStackSize = 0;
        this.maxDecimalPlaces = DEFAULT_MAX_DECIMAL_PLACES;
        this.hasRoot = false;
    }

    /**
     * Reset the writer with a new stream
     */
    public void reset(OutputStream stream) {
        this.stream = stream;
        this.levelStackSize = 0;
        this.hasRoot = false;
    }

    /**
     * Check if output is complete
     */
    public boolean isComplete() {
        return hasRoot && levelStackSize == 0;
    }

    /**
     * Get max decimal places
     */
    public int getMaxDecimalPlaces() {
        return maxDecimalPlaces;
    }

    /**
     * Set max decimal places
     */
    public void setMaxDecimalPlaces(int maxDecimalPlaces) {
        this.maxDecimalPlaces = maxDecimalPlaces;
    }

    // ==================== Handler implementation ====================

    @Override
    public boolean onNull() {
        writePrefix();
        writeNull();
        return true;
    }

    @Override
    public boolean onBool(boolean value) {
        writePrefix();
        writeBool(value);
        return true;
    }

    @Override
    public boolean onInt(int value) {
        writePrefix();
        writeInt(value);
        return true;
    }

    @Override
    public boolean onUint(long value) {
        writePrefix();
        writeUint(value);
        return true;
    }

    @Override
    public boolean onInt64(long value) {
        writePrefix();
        writeInt64(value);
        return true;
    }

    @Override
    public boolean onUint64(long value) {
        writePrefix();
        writeUint64(value);
        return true;
    }

    @Override
    public boolean onDouble(double value) {
        writePrefix();
        writeDouble(value);
        return true;
    }

    /**
     * Handle a BigDecimal value - writes as number string to preserve precision.
     * @param value the BigDecimal value
     * @return true to continue
     */
    @Override
    public boolean onBigDecimal(BigDecimal value) {
        writePrefix();
        // Write BigDecimal as plain string to preserve full precision
        stream.put(value.toString());
        return true;
    }

    @Override
    public boolean onRawNumber(String str, int length, boolean copy) {
        writePrefix();
        writeRawNumber(str, length);
        return true;
    }

    @Override
    public boolean onString(String str, int length, boolean copy) {
        writePrefix();
        writeString(str, length);
        return true;
    }

    @Override
    public boolean onStartObject() {
        writePrefix();
        writeStartObject();
        pushLevel(OBJECT_FLAG);
        return true;
    }

    @Override
    public boolean onKey(String str, int length, boolean copy) {
        writeKeyPrefix();
        writeKey(str, length);
        return true;
    }

    @Override
    public boolean onEndObject(int memberCount) {
        writeEndObject();
        popLevel();
        return true;
    }

    @Override
    public boolean onStartArray() {
        writePrefix();
        writeStartArray();
        pushLevel(ARRAY_FLAG);
        return true;
    }

    @Override
    public boolean onEndArray(int elementCount) {
        writeEndArray();
        popLevel();
        return true;
    }

    // ==================== Protected write methods ====================

    protected static final int OBJECT_FLAG = 1;
    protected static final int ARRAY_FLAG = 2;
    protected static final int IN_OBJECT_FLAG = 1;
    protected static final int FIRST_ENTRY_FLAG = 2;
    protected static final int AFTER_KEY_FLAG = 4;  // Set after writing a key, cleared after writing value

    protected void writePrefix() {
        if (levelStackSize > 0) {
            int level = levelStack[levelStackSize - 1];
            // If we just wrote a key, don't write comma (value follows key directly)
            if ((level & AFTER_KEY_FLAG) != 0) {
                levelStack[levelStackSize - 1] &= ~AFTER_KEY_FLAG;
                return;
            }
            if ((level & IN_OBJECT_FLAG) != 0) {
                // In object: comma before key (not before value)
                if ((level & FIRST_ENTRY_FLAG) != 0) {
                    levelStack[levelStackSize - 1] &= ~FIRST_ENTRY_FLAG;
                } else {
                    stream.put(',');
                }
            } else if ((level & FIRST_ENTRY_FLAG) == 0) {
                // In array: comma before value
                stream.put(',');
            } else {
                levelStack[levelStackSize - 1] &= ~FIRST_ENTRY_FLAG;
            }
        } else if (!hasRoot) {
            hasRoot = true;
        }
    }

    protected void writeKeyPrefix() {
        // Called by onKey to write comma before key (if needed)
        if (levelStackSize > 0) {
            int level = levelStack[levelStackSize - 1];
            if ((level & FIRST_ENTRY_FLAG) != 0) {
                levelStack[levelStackSize - 1] &= ~FIRST_ENTRY_FLAG;
            } else {
                stream.put(',');
            }
            // Mark that we just wrote a key, so next value shouldn't write comma
            levelStack[levelStackSize - 1] |= AFTER_KEY_FLAG;
        }
    }

    protected void pushLevel(int type) {
        if (levelStackSize >= levelStack.length) {
            int[] newStack = new int[levelStack.length * 2];
            System.arraycopy(levelStack, 0, newStack, 0, levelStackSize);
            levelStack = newStack;
        }
        levelStack[levelStackSize++] = type | FIRST_ENTRY_FLAG | (type == OBJECT_FLAG ? IN_OBJECT_FLAG : 0);
    }

    protected void popLevel() {
        if (levelStackSize > 0) {
            levelStackSize--;
        }
    }

    protected void writeNull() {
        stream.put('n');
        stream.put('u');
        stream.put('l');
        stream.put('l');
    }

    protected void writeBool(boolean value) {
        if (value) {
            stream.put('t');
            stream.put('r');
            stream.put('u');
            stream.put('e');
        } else {
            stream.put('f');
            stream.put('a');
            stream.put('l');
            stream.put('s');
            stream.put('e');
        }
    }

    protected void writeInt(int value) {
        writeInt64(value);
    }

    protected void writeUint(long value) {
        writeUint64(value);
    }

    protected void writeInt64(long value) {
        if (value < 0) {
            stream.put('-');
            value = -value;
        }
        writeUint64(value);
    }

    protected void writeUint64(long value) {
        // Convert to string and write
        String str = Long.toString(value);
        for (int i = 0; i < str.length(); i++) {
            stream.put(str.charAt(i));
        }
    }

    protected void writeDouble(double value) {
        // Handle special values
        if (Double.isNaN(value)) {
            stream.put('n');
            stream.put('u');
            stream.put('l');
            stream.put('l');
            return;
        }
        if (Double.isInfinite(value)) {
            stream.put('n');
            stream.put('u');
            stream.put('l');
            stream.put('l');
            return;
        }

        // Format double with limited decimal places
        String str = formatDouble(value);
        for (int i = 0; i < str.length(); i++) {
            stream.put(str.charAt(i));
        }
    }

    protected String formatDouble(double value) {
        if (value == (long) value) {
            return String.format("%d.0", (long) value);
        }

        // Use scientific notation for very large/small numbers
        if (Math.abs(value) >= 1e15 || (Math.abs(value) < 1e-10 && value != 0)) {
            return String.format("%." + maxDecimalPlaces + "e", value)
                    .replaceAll("0+e", "e")
                    .replaceAll("\\.e", ".0e");
        }

        // Regular decimal notation
        String str = String.format("%." + maxDecimalPlaces + "f", value);
        // Remove trailing zeros
        str = str.replaceAll("0+$", "");
        if (str.endsWith(".")) {
            str = str + "0";
        }
        return str;
    }

    protected void writeRawNumber(String str, int length) {
        for (int i = 0; i < length; i++) {
            stream.put(str.charAt(i));
        }
    }

    protected void writeString(String str, int length) {
        stream.put('"');
        for (int i = 0; i < length; i++) {
            char c = str.charAt(i);
            writeStringChar(c);
        }
        stream.put('"');
    }

    protected void writeStringChar(char c) {
        switch (c) {
            case '"':
                stream.put('\\');
                stream.put('"');
                break;
            case '\\':
                stream.put('\\');
                stream.put('\\');
                break;
            case '\b':
                stream.put('\\');
                stream.put('b');
                break;
            case '\f':
                stream.put('\\');
                stream.put('f');
                break;
            case '\n':
                stream.put('\\');
                stream.put('n');
                break;
            case '\r':
                stream.put('\\');
                stream.put('r');
                break;
            case '\t':
                stream.put('\\');
                stream.put('t');
                break;
            default:
                if (c < 0x20) {
                    // Write as unicode escape \\uXXXX
                    stream.put('\\');
                    stream.put('u');
                    stream.put('0');
                    stream.put('0');
                    stream.put(HEX_CHARS[(c >> 4) & 0xF]);
                    stream.put(HEX_CHARS[c & 0xF]);
                } else {
                    stream.put(c);
                }
                break;
        }
    }

    protected static final char[] HEX_CHARS = "0123456789ABCDEF".toCharArray();

    protected void writeKey(String str, int length) {
        writeString(str, length);
        stream.put(':');
    }

    protected void writeStartObject() {
        stream.put('{');
    }

    protected void writeEndObject() {
        stream.put('}');
    }

    protected void writeStartArray() {
        stream.put('[');
    }

    protected void writeEndArray() {
        stream.put(']');
    }
}
