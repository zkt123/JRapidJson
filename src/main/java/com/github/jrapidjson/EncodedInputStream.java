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

import java.io.*;
import com.github.jrapidjson.encoding.Encoding;

/**
 * Encoded input stream that converts from one encoding to UTF-8.
 * Corresponds to rapidjson::EncodedInputStream in the C++ version.
 */
public class EncodedInputStream {

    private final java.io.InputStream stream;
    private final Encoding encoding;
    private final byte[] buffer;
    private int bufferPos;
    private int bufferLen;

    /**
     * Constructor with input stream and encoding
     */
    public EncodedInputStream(java.io.InputStream stream, Encoding encoding) {
        this.stream = stream;
        this.encoding = encoding;
        this.buffer = new byte[4096];
        this.bufferPos = 0;
        this.bufferLen = 0;
    }

    /**
     * Constructor with input stream (auto-detect encoding from BOM)
     */
    public EncodedInputStream(java.io.InputStream stream) {
        this.stream = stream;
        this.encoding = detectEncoding(stream);
        this.buffer = new byte[4096];
        this.bufferPos = 0;
        this.bufferLen = 0;
    }

    /**
     * Read one UTF-8 character
     */
    public int read() throws IOException {
        if (bufferPos >= bufferLen) {
            fillBuffer();
            if (bufferLen <= 0) {
                return -1;
            }
        }
        return buffer[bufferPos++] & 0xFF;
    }

    /**
     * Read multiple bytes
     */
    public int read(byte[] b, int offset, int length) throws IOException {
        int read = 0;
        while (read < length) {
            if (bufferPos >= bufferLen) {
                fillBuffer();
                if (bufferLen <= 0) {
                    return read > 0 ? read : -1;
                }
            }
            int toCopy = Math.min(length - read, bufferLen - bufferPos);
            System.arraycopy(buffer, bufferPos, b, offset + read, toCopy);
            bufferPos += toCopy;
            read += toCopy;
        }
        return read;
    }

    private void fillBuffer() throws IOException {
        bufferLen = stream.read(buffer);
        bufferPos = 0;

        // Convert to UTF-8 if needed
        if (bufferLen > 0 && encoding != Encoding.UTF_8) {
            byte[] converted = convertToUtf8(buffer, 0, bufferLen);
            System.arraycopy(converted, 0, buffer, 0, converted.length);
            bufferLen = converted.length;
        }
    }

    private byte[] convertToUtf8(byte[] data, int offset, int length) {
        String str = new String(data, offset, length, encoding.getCharset());
        return str.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * Close the stream
     */
    public void close() throws IOException {
        stream.close();
    }

    /**
     * Detect encoding from BOM
     */
    private static Encoding detectEncoding(java.io.InputStream stream) {
        try {
            stream.mark(4);
            byte[] bom = new byte[4];
            int read = stream.read(bom, 0, 4);
            stream.reset();

            if (read >= 3 && bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
                return Encoding.UTF_8;
            }
            if (read >= 2 && bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF) {
                return Encoding.UTF_16BE;
            }
            if (read >= 2 && bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
                if (read >= 4 && bom[2] == 0 && bom[3] == 0) {
                    return Encoding.UTF_32LE;
                }
                return Encoding.UTF_16LE;
            }
            if (read >= 4 && bom[0] == 0 && bom[1] == 0 && bom[2] == (byte) 0xFE && bom[3] == (byte) 0xFF) {
                return Encoding.UTF_32BE;
            }

            return Encoding.UTF_8; // Default
        } catch (IOException e) {
            return Encoding.UTF_8;
        }
    }

    /**
     * Get the detected/specified encoding
     */
    public Encoding getEncoding() {
        return encoding;
    }
}
