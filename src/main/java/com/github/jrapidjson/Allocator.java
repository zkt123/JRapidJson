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
 * Memory allocator interface.
 * Corresponds to rapidjson::Allocator concept in the C++ version.
 * In Java, memory management is handled by the JVM, so this is simplified.
 */
public interface Allocator {

    /**
     * Allocate a byte array
     * @param size the size in bytes
     * @return the allocated byte array
     */
    byte[] malloc(int size);

    /**
     * Reallocate a byte array
     * @param original the original array
     * @param originalSize the original size
     * @param newSize the new size
     * @return the reallocated byte array
     */
    byte[] realloc(byte[] original, int originalSize, int newSize);

    /**
     * Free a byte array (in Java, this is typically a no-op)
     * @param ptr the array to free
     */
    void free(byte[] ptr);

    /**
     * Check if this allocator needs explicit free calls
     * @return true if free() should be called
     */
    boolean needsFree();
}
