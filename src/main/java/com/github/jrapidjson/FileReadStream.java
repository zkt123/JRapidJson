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

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.BufferedReader;

/**
 * File read stream for reading JSON from files.
 * Corresponds to rapidjson::FileReadStream in the C++ version.
 */
public class FileReadStream implements com.github.rapidjson.InputStream, AutoCloseable {

    private static final int DEFAULT_BUFFER_SIZE = 4096;

    private final java.io.InputStream inputStream;
    private final byte[] buffer;
    private int bufferPos;
    private int bufferEnd;
    private boolean eof;

    /**
     * Create a FileReadStream from a file path
     */
    public FileReadStream(String filename) throws FileNotFoundException {
        this(new FileInputStream(filename));
    }

    /**
     * Create a FileReadStream from an InputStream
     */
    public FileReadStream(java.io.InputStream inputStream) {
        this(inputStream, DEFAULT_BUFFER_SIZE);
    }

    /**
     * Create a FileReadStream with custom buffer size
     */
    public FileReadStream(java.io.InputStream inputStream, int bufferSize) {
        this.inputStream = inputStream;
        this.buffer = new byte[bufferSize];
        this.bufferPos = 0;
        this.bufferEnd = 0;
        this.eof = false;
    }

    @Override
    public int read() {
        if (bufferPos >= bufferEnd) {
            if (!fillBuffer()) {
                return -1;
            }
        }
        return buffer[bufferPos++] & 0xFF;
    }

    @Override
    public int read(byte[] b, int off, int len) {
        int totalRead = 0;
        while (totalRead < len) {
            if (bufferPos >= bufferEnd) {
                if (!fillBuffer()) {
                    return totalRead > 0 ? totalRead : -1;
                }
            }
            int available = bufferEnd - bufferPos;
            int toRead = Math.min(available, len - totalRead);
            System.arraycopy(buffer, bufferPos, b, off + totalRead, toRead);
            bufferPos += toRead;
            totalRead += toRead;
        }
        return totalRead;
    }

    @Override
    public boolean eof() {
        return eof && bufferPos >= bufferEnd;
    }

    private boolean fillBuffer() {
        try {
            bufferEnd = inputStream.read(buffer);
            bufferPos = 0;
            if (bufferEnd <= 0) {
                eof = true;
                return false;
            }
            return true;
        } catch (IOException e) {
            eof = true;
            return false;
        }
    }

    /**
     * Close the stream
     */
    public void close() {
        try {
            inputStream.close();
        } catch (IOException e) {
            // Ignore
        }
    }

    /**
     * Read entire file as string
     */
    public static String readFileAsString(String filename) throws IOException {
        try (FileReadStream stream = new FileReadStream(filename)) {
            StringBuilder sb = new StringBuilder();
            int c;
            while ((c = stream.read()) != -1) {
                sb.append((char) c);
            }
            return sb.toString();
        }
    }

    /**
     * Read entire file as UTF-8 string
     */
    public static String readFileAsUtf8String(String filename) throws IOException {
        try (java.io.InputStream is = new FileInputStream(filename);
             InputStreamReader reader = new InputStreamReader(is, "UTF-8");
             BufferedReader br = new BufferedReader(reader)) {
            StringBuilder sb = new StringBuilder();
            char[] buffer = new char[4096];
            int len;
            while ((len = br.read(buffer)) != -1) {
                sb.append(buffer, 0, len);
            }
            return sb.toString();
        }
    }
}
