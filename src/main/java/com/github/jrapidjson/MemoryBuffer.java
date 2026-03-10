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
 * Memory buffer for in-memory JSON writing.
 * Corresponds to rapidjson::MemoryBuffer in the C++ version.
 */
public class MemoryBuffer {

    private static final int DEFAULT_CAPACITY = 256;

    private byte[] buffer;
    private int size;
    private int capacity;

    /**
     * Default constructor
     */
    public MemoryBuffer() {
        this(DEFAULT_CAPACITY);
    }

    /**
     * Constructor with initial capacity
     */
    public MemoryBuffer(int capacity) {
        this.capacity = Math.max(capacity, DEFAULT_CAPACITY);
        this.buffer = new byte[this.capacity];
        this.size = 0;
    }

    /**
     * Put a byte
     */
    public void put(byte b) {
        ensureCapacity(size + 1);
        buffer[size++] = b;
    }

    /**
     * Put multiple bytes
     */
    public void put(byte[] data) {
        put(data, 0, data.length);
    }

    /**
     * Put bytes from array
     */
    public void put(byte[] data, int offset, int length) {
        ensureCapacity(size + length);
        System.arraycopy(data, offset, buffer, size, length);
        size += length;
    }

    /**
     * Clear the buffer
     */
    public void clear() {
        size = 0;
    }

    /**
     * Get buffer size
     */
    public int getSize() {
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
            byte[] newBuffer = new byte[newCapacity];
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
            byte[] newBuffer = new byte[size];
            System.arraycopy(buffer, 0, newBuffer, 0, size);
            buffer = newBuffer;
            capacity = size;
        }
    }

    /**
     * Get raw buffer
     */
    public byte[] getBuffer() {
        return buffer;
    }

    /**
     * Get buffer contents as byte array
     */
    public byte[] toByteArray() {
        byte[] result = new byte[size];
        System.arraycopy(buffer, 0, result, 0, size);
        return result;
    }

    /**
     * Get buffer contents as UTF-8 string
     */
    public String toString() {
        return new String(buffer, 0, size, java.nio.charset.StandardCharsets.UTF_8);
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
     * Pop last byte
     */
    public byte pop() {
        if (size > 0) {
            return buffer[--size];
        }
        throw new IllegalStateException("Buffer is empty");
    }

    /**
     * Get byte at index
     */
    public byte get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return buffer[index];
    }
}
