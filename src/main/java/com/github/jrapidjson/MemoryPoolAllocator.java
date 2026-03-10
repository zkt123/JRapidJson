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

import java.util.ArrayList;
import java.util.List;

/**
 * Memory pool allocator for efficient memory management.
 * Corresponds to rapidjson::MemoryPoolAllocator in the C++ version.
 *
 * <h2>Memory Management</h2>
 * <p>This allocator maintains a pool of memory chunks. Allocations are served
 * from these chunks, reducing garbage collection overhead for frequent allocations.</p>
 *
 * <h2>Zero-Copy Allocation</h2>
 * <p>Use {@link #mallocRef(int)} for zero-copy allocation that returns a
 * {@link BufferRef} referencing the pooled memory directly.</p>
 *
 * <h2>Thread Safety</h2>
 * <p>MemoryPoolAllocator instances are <b>NOT thread-safe</b>. Each thread should
 * use its own allocator instance, or synchronize external access.</p>
 *
 * <h2>Usage Example</h2>
 * <pre>
 * // Zero-copy allocation (recommended)
 * MemoryPoolAllocator allocator = new MemoryPoolAllocator();
 * BufferRef ref = allocator.mallocRef(100);
 * ref.set(0, (byte) 42);
 *
 * // Traditional allocation (creates copy)
 * byte[] bytes = allocator.malloc(100);
 *
 * // Reuse memory
 * allocator.clear();  // Reset all allocations
 * </pre>
 */
public class MemoryPoolAllocator implements Allocator {

    private static final int DEFAULT_CHUNK_CAPACITY = 64 * 1024;

    /**
     * Chunk header for memory management
     */
    private static class Chunk {
        byte[] buffer;
        int capacity;
        int size;

        Chunk(int capacity) {
            this.capacity = capacity;
            this.buffer = new byte[capacity];
            this.size = 0;
        }

        int available() {
            return capacity - size;
        }
    }

    private final List<Chunk> chunks;
    private final int chunkCapacity;
    private Chunk currentChunk;
    private byte[] userBuffer;
    private int userBufferSize;

    /**
     * Default constructor
     */
    public MemoryPoolAllocator() {
        this(DEFAULT_CHUNK_CAPACITY, null, 0);
    }

    /**
     * Constructor with chunk capacity
     */
    public MemoryPoolAllocator(int chunkCapacity) {
        this(chunkCapacity, null, 0);
    }

    /**
     * Constructor with user buffer
     */
    public MemoryPoolAllocator(byte[] userBuffer) {
        this(DEFAULT_CHUNK_CAPACITY, userBuffer, userBuffer != null ? userBuffer.length : 0);
    }

    /**
     * Full constructor
     */
    public MemoryPoolAllocator(int chunkCapacity, byte[] userBuffer, int userBufferSize) {
        this.chunkCapacity = chunkCapacity;
        this.chunks = new ArrayList<>();
        this.userBuffer = userBuffer;
        this.userBufferSize = userBufferSize;

        if (userBuffer != null && userBufferSize > 0) {
            currentChunk = new Chunk(userBufferSize);
            currentChunk.buffer = userBuffer;
        }
    }

    /**
     * Allocate memory from the pool.
     *
     * <p><b>Note:</b> This method creates a copy of the allocated memory region,
     * which reduces the benefit of memory pooling. For zero-copy allocation,
     * use {@link #mallocRef(int)} instead.</p>
     *
     * @param size the size in bytes
     * @return a new byte array containing a copy of the allocated memory
     */
    @Override
    public byte[] malloc(int size) {
        BufferRef ref = mallocRef(size);
        return ref != null ? ref.toArray() : null;
    }

    /**
     * Allocate memory from the pool without copying (zero-copy).
     *
     * <p>This method returns a {@link BufferRef} that references the pooled memory
     * directly, avoiding the copy overhead of {@link #malloc(int)}.</p>
     *
     * @param size the size in bytes
     * @return a BufferRef referencing the allocated memory region, or null if size &lt;= 0
     */
    public BufferRef mallocRef(int size) {
        if (size <= 0) {
            return null;
        }

        // Align size to 8-byte boundary
        size = (size + 7) & ~7;

        // Check if current chunk has enough space
        if (currentChunk != null && currentChunk.available() >= size) {
            int offset = currentChunk.size;
            currentChunk.size += size;
            return new BufferRef(currentChunk.buffer, offset, size);
        }

        // Need to allocate new chunk
        int newChunkCapacity = Math.max(chunkCapacity, size);
        Chunk newChunk = new Chunk(newChunkCapacity);
        chunks.add(newChunk);
        currentChunk = newChunk;

        int offset = currentChunk.size;
        currentChunk.size += size;
        return new BufferRef(currentChunk.buffer, offset, size);
    }

    @Override
    public byte[] realloc(byte[] original, int originalSize, int newSize) {
        if (newSize <= 0) {
            return null;
        }
        // Memory pool doesn't support real realloc, just allocate new
        byte[] newBuffer = malloc(newSize);
        if (original != null && originalSize > 0) {
            System.arraycopy(original, 0, newBuffer, 0, Math.min(originalSize, newSize));
        }
        return newBuffer;
    }

    @Override
    public void free(byte[] ptr) {
        // Memory pool doesn't free individual allocations
    }

    @Override
    public boolean needsFree() {
        return false;
    }

    /**
     * Get total capacity
     */
    public long getCapacity() {
        long total = 0;
        if (userBuffer != null) {
            total += userBufferSize;
        }
        for (Chunk chunk : chunks) {
            total += chunk.capacity;
        }
        return total;
    }

    /**
     * Get total used size
     */
    public long getSize() {
        long total = 0;
        if (userBuffer != null && !chunks.isEmpty() && chunks.get(0).buffer == userBuffer) {
            total += chunks.get(0).size;
        }
        for (Chunk chunk : chunks) {
            if (chunk.buffer != userBuffer) {
                total += chunk.size;
            }
        }
        return total;
    }

    /**
     * Clear all allocations
     */
    public void clear() {
        chunks.clear();
        if (userBuffer != null && userBufferSize > 0) {
            currentChunk = new Chunk(userBufferSize);
            currentChunk.buffer = userBuffer;
        } else {
            currentChunk = null;
        }
    }

    /**
     * Check if a pointer is from user buffer
     */
    public boolean isUserBuffer(byte[] ptr) {
        return ptr == userBuffer;
    }
}
