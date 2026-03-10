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

import java.io.IOException;

/**
 * Input stream interface for JSON reading.
 * Corresponds to rapidjson::InputStream concept in the C++ version.
 */
public interface InputStream {

    /**
     * Read one character from the stream
     * @return the character read, or -1 if end of stream
     */
    int read() throws IOException;

    /**
     * Read multiple bytes into a buffer
     * @param buffer the buffer to read into
     * @param offset the starting offset in the buffer
     * @param length the maximum number of bytes to read
     * @return the number of bytes read, or -1 if end of stream
     */
    default int read(byte[] buffer, int offset, int length) throws IOException {
        int count = 0;
        while (count < length) {
            int ch = read();
            if (ch == -1) {
                return count > 0 ? count : -1;
            }
            buffer[offset + count] = (byte) ch;
            count++;
        }
        return count;
    }

    /**
     * Check if end of stream has been reached
     * @return true if at end of stream
     */
    boolean eof();

    /**
     * Close the stream
     */
    default void close() throws IOException {
        // Default: no-op
    }
}
