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
 * A reference to a buffer region in a MemoryPoolAllocator.
 * This provides zero-copy access to pooled memory.
 *
 * <p>In Java, unlike C++, we cannot return a pointer into the middle of an array.
 * BufferRef solves this by holding a reference to the buffer along with offset
 * and length, allowing efficient access without copying.</p>
 *
 * <h2>Usage Example</h2>
 * <pre>
 * MemoryPoolAllocator allocator = new MemoryPoolAllocator();
 * BufferRef ref = allocator.mallocRef(100);
 *
 * // Write to buffer
 * for (int i = 0; i < ref.getLength(); i++) {
 *     ref.getBuffer()[ref.getOffset() + i] = (byte) i;
 * }
 *
 * // Read from buffer
 * byte value = ref.getBuffer()[ref.getOffset() + 0];
 * </pre>
 *
 * <h2>Thread Safety</h2>
 * <p>BufferRef instances are <b>NOT thread-safe</b>. Access must be synchronized
 * if shared between threads.</p>
 *
 * <h2>Memory Management</h2>
 * <p>BufferRef does not own memory - it references memory owned by the allocator.
 * The memory is freed when the allocator's clear() method is called or when
 * the allocator is garbage collected.</p>
 */
public class BufferRef {

    private final byte[] buffer;
    private final int offset;
    private final int length;

    /**
     * Create a buffer reference.
     *
     * @param buffer the underlying buffer
     * @param offset the offset into the buffer
     * @param length the length of the region
     */
    public BufferRef(byte[] buffer, int offset, int length) {
        if (buffer == null) {
            throw new IllegalArgumentException("Buffer cannot be null");
        }
        if (offset < 0 || length < 0 || offset + length > buffer.length) {
            throw new IllegalArgumentException("Invalid offset or length");
        }
        this.buffer = buffer;
        this.offset = offset;
        this.length = length;
    }

    /**
     * Get the underlying buffer.
     * Access elements at [offset, offset + length - 1].
     *
     * @return the underlying byte array
     */
    public byte[] getBuffer() {
        return buffer;
    }

    /**
     * Get the offset into the buffer where this region starts.
     *
     * @return the offset
     */
    public int getOffset() {
        return offset;
    }

    /**
     * Get the length of this buffer region.
     *
     * @return the length in bytes
     */
    public int getLength() {
        return length;
    }

    /**
     * Get a byte at the specified index within this region.
     *
     * @param index the index (0 to length-1)
     * @return the byte value
     * @throws IndexOutOfBoundsException if index is out of range
     */
    public byte get(int index) {
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException(
                "Index " + index + " out of bounds for length " + length);
        }
        return buffer[offset + index];
    }

    /**
     * Set a byte at the specified index within this region.
     *
     * @param index the index (0 to length-1)
     * @param value the byte value to set
     * @throws IndexOutOfBoundsException if index is out of range
     */
    public void set(int index, byte value) {
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException(
                "Index " + index + " out of bounds for length " + length);
        }
        buffer[offset + index] = value;
    }

    /**
     * Copy data from a byte array into this buffer region.
     *
     * @param src the source array
     * @param srcPos the starting position in the source array
     * @param destPos the starting position in this buffer region
     * @param len the number of bytes to copy
     */
    public void copyFrom(byte[] src, int srcPos, int destPos, int len) {
        if (destPos < 0 || destPos + len > length) {
            throw new IndexOutOfBoundsException("Destination out of bounds");
        }
        System.arraycopy(src, srcPos, buffer, offset + destPos, len);
    }

    /**
     * Copy data from this buffer region to a byte array.
     *
     * @param dest the destination array
     * @param srcPos the starting position in this buffer region
     * @param destPos the starting position in the destination array
     * @param len the number of bytes to copy
     */
    public void copyTo(int srcPos, byte[] dest, int destPos, int len) {
        if (srcPos < 0 || srcPos + len > length) {
            throw new IndexOutOfBoundsException("Source out of bounds");
        }
        System.arraycopy(buffer, offset + srcPos, dest, destPos, len);
    }

    /**
     * Extract this region as a new byte array (creates a copy).
     * Use only when you need an independent copy of the data.
     *
     * @return a new byte array containing the data
     */
    public byte[] toArray() {
        byte[] result = new byte[length];
        System.arraycopy(buffer, offset, result, 0, length);
        return result;
    }

    @Override
    public String toString() {
        return "BufferRef{offset=" + offset + ", length=" + length +
               ", bufferLength=" + buffer.length + "}";
    }
}
