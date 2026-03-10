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

/**
 * String buffer for JSON output.
 * Corresponds to rapidjson::StringBuffer in the C++ version.
 */
public class StringBuffer implements OutputStream {

    private static final int DEFAULT_CAPACITY = 256;

    private char[] buffer;
    private int size;
    private int capacity;

    /**
     * Default constructor
     */
    public StringBuffer() {
        this(DEFAULT_CAPACITY);
    }

    /**
     * Constructor with initial capacity
     */
    public StringBuffer(int capacity) {
        this.capacity = Math.max(capacity, DEFAULT_CAPACITY);
        this.buffer = new char[this.capacity];
        this.size = 0;
    }

    /**
     * Put a character
     */
    @Override
    public void put(char c) {
        ensureCapacity(size + 1);
        buffer[size++] = c;
    }

    /**
     * Put multiple characters
     */
    public void put(char[] chars) {
        put(chars, 0, chars.length);
    }

    /**
     * Put characters from array
     */
    public void put(char[] chars, int offset, int length) {
        ensureCapacity(size + length);
        System.arraycopy(chars, offset, buffer, size, length);
        size += length;
    }

    /**
     * Put a string
     */
    public void put(String str) {
        int len = str.length();
        ensureCapacity(size + len);
        str.getChars(0, len, buffer, size);
        size += len;
    }

    /**
     * Flush the buffer (no-op for string buffer)
     */
    @Override
    public void flush() {
        // No-op
    }

    /**
     * Clear the buffer
     */
    public void clear() {
        size = 0;
    }

    /**
     * Get the buffer contents as string
     */
    @Override
    public String toString() {
        return new String(buffer, 0, size);
    }

    /**
     * Get buffer size
     */
    public int getSize() {
        return size;
    }

    /**
     * Get buffer length (alias for size)
     */
    public int getLength() {
        return size;
    }

    /**
     * Get buffer capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Reserve capacity
     */
    public void reserve(int newCapacity) {
        if (newCapacity > capacity) {
            char[] newBuffer = new char[newCapacity];
            System.arraycopy(buffer, 0, newBuffer, 0, size);
            buffer = newBuffer;
            capacity = newCapacity;
        }
    }

    /**
     * Shrink to fit current size
     */
    public void shrinkToFit() {
        if (size < capacity) {
            char[] newBuffer = new char[size];
            System.arraycopy(buffer, 0, newBuffer, 0, size);
            buffer = newBuffer;
            capacity = size;
        }
    }

    /**
     * Get raw buffer (for advanced use)
     */
    public char[] getBuffer() {
        return buffer;
    }

    private void ensureCapacity(int required) {
        if (required > capacity) {
            int newCapacity = capacity + (capacity >> 1); // Grow by 1.5x
            if (newCapacity < required) {
                newCapacity = required;
            }
            reserve(newCapacity);
        }
    }

    /**
     * Check if buffer is empty
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Get character at index
     */
    public char charAt(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return buffer[index];
    }

    /**
     * Set character at index
     */
    public void setCharAt(int index, char c) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        buffer[index] = c;
    }

    /**
     * Append a substring
     */
    public StringBuffer append(String str) {
        put(str);
        return this;
    }

    /**
     * Append a character
     */
    public StringBuffer append(char c) {
        put(c);
        return this;
    }

    /**
     * Append an integer
     */
    public StringBuffer append(int value) {
        put(Integer.toString(value));
        return this;
    }

    /**
     * Append a long
     */
    public StringBuffer append(long value) {
        put(Long.toString(value));
        return this;
    }

    /**
     * Append a double
     */
    public StringBuffer append(double value) {
        put(Double.toString(value));
        return this;
    }
}
