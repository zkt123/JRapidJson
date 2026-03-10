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

import java.util.Arrays;

/**
 * C-runtime style allocator using Java byte arrays.
 * Corresponds to rapidjson::CrtAllocator in the C++ version.
 */
public class CrtAllocator implements Allocator {

    @Override
    public byte[] malloc(int size) {
        if (size <= 0) {
            return null;
        }
        return new byte[size];
    }

    @Override
    public byte[] realloc(byte[] original, int originalSize, int newSize) {
        if (newSize <= 0) {
            return null;
        }
        if (original == null) {
            return new byte[newSize];
        }
        byte[] newArray = new byte[newSize];
        int copySize = Math.min(originalSize, newSize);
        System.arraycopy(original, 0, newArray, 0, copySize);
        return newArray;
    }

    @Override
    public void free(byte[] ptr) {
        // In Java, GC handles this
    }

    @Override
    public boolean needsFree() {
        return false;
    }
}
