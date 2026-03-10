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
 * Memory stream for reading JSON from in-memory data.
 * Corresponds to rapidjson::MemoryStream in the C++ version.
 */
public class MemoryStream {

    private byte[] src;      // Source buffer
    private int size;         // Total size
    private int pos;          // Current position
    private int end;          // End position (for sub-streams)
    private byte take;

    /**
     * Constructor from byte array
     */
    public MemoryStream(byte[] src) {
        this(src, 0, src != null ? src.length : 0);
    }

    /**
     * Constructor from byte array with offset and length
     */
    public MemoryStream(byte[] src, int offset, int length) {
        this.src = src;
        this.size = src != null ? src.length : 0;
        this.pos = offset;
        this.end = offset + length;
        this.take = (src != null && pos < end) ? src[pos] : 0;
    }

    /**
     * Constructor from string
     */
    public MemoryStream(String str) {
        this(str != null ? str.getBytes(java.nio.charset.StandardCharsets.UTF_8) : null);
    }

    /**
     * Read one byte
     */
    public byte peek() {
        return take;
    }

    /**
     * Read and consume one byte
     */
    public byte take() {
        byte result = take;
        if (pos < end) {
            take = src[++pos];
        } else {
            take = 0;
        }
        return result;
    }

    /**
     * Put back one byte (undo last take)
     */
    public void putBack() {
        if (pos > 0) {
            take = src[--pos];
        }
    }

    /**
     * Get current position
     */
    public int tell() {
        return pos;
    }

    /**
     * Set position
     */
    public void seek(int newPos) {
        if (newPos >= 0 && newPos <= end) {
            pos = newPos;
            take = (pos < end) ? src[pos] : 0;
        }
    }

    /**
     * Get remaining length
     */
    public int getRemaining() {
        return end - pos;
    }

    /**
     * Check if at end
     */
    public boolean isEnd() {
        return pos >= end;
    }

    /**
     * Check if empty
     */
    public boolean isEmpty() {
        return pos >= end;
    }

    /**
     * Read multiple bytes
     */
    public int read(byte[] buffer, int offset, int length) {
        int toRead = Math.min(length, end - pos);
        if (toRead > 0) {
            System.arraycopy(src, pos, buffer, offset, toRead);
            pos += toRead;
            take = (pos < end) ? src[pos] : 0;
        }
        return toRead;
    }

    /**
     * Read remaining bytes
     */
    public byte[] readAll() {
        int remaining = end - pos;
        byte[] result = new byte[remaining];
        if (remaining > 0) {
            System.arraycopy(src, pos, result, 0, remaining);
            pos = end;
            take = 0;
        }
        return result;
    }

    /**
     * Read remaining as string
     */
    public String readAsString() {
        return new String(readAll(), java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * Get source buffer
     */
    public byte[] getBuffer() {
        return src;
    }

    /**
     * Get total size
     */
    public int getSize() {
        return size;
    }

    /**
     * Get end position
     */
    public int getEnd() {
        return end;
    }

    /**
     * Reset to beginning
     */
    public void reset() {
        pos = 0;
        take = (src != null && pos < end) ? src[pos] : 0;
    }

    /**
     * Create a sub-stream from current position
     */
    public MemoryStream subStream(int length) {
        int actualLength = Math.min(length, end - pos);
        return new MemoryStream(src, pos, actualLength);
    }

    /**
     * Skip bytes
     */
    public void skip(int count) {
        int newPos = Math.min(pos + count, end);
        int skipped = newPos - pos;
        pos = newPos;
        take = (pos < end) ? src[pos] : 0;
    }

    /**
     * Flush (no-op for memory stream)
     */
    public void flush() {
        // No-op for memory stream
    }
}
