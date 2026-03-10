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
 * Output stream interface for JSON writing.
 * Corresponds to rapidjson::OutputStream concept in the C++ version.
 */
public interface OutputStream {

    /**
     * Put a character to the stream
     * @param c the character to write
     */
    void put(char c);

    /**
     * Flush the stream
     */
    void flush();

    /**
     * Put multiple characters
     * @param chars the characters to write
     * @param offset the starting offset
     * @param length the number of characters
     */
    default void put(char[] chars, int offset, int length) {
        for (int i = 0; i < length; i++) {
            put(chars[offset + i]);
        }
    }

    /**
     * Put a string
     * @param str the string to write
     */
    default void put(String str) {
        int len = str.length();
        for (int i = 0; i < len; i++) {
            put(str.charAt(i));
        }
    }
}
