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
 * Cursor stream wrapper for counting line and column number.
 * Useful for error reporting with precise location information.
 * Corresponds to rapidjson::CursorStreamWrapper in the C++ version.
 */
public class CursorStreamWrapper {

    private final InputStream inputStream;
    private long line;
    private long column;

    /**
     * Constructor with input stream
     */
    public CursorStreamWrapper(InputStream inputStream) {
        this.inputStream = inputStream;
        this.line = 1;
        this.column = 0;
    }

    /**
     * Read one character and update cursor position
     */
    public int read() throws IOException {
        int ch = inputStream.read();
        if (ch == '\n') {
            line++;
            column = 0;
        } else if (ch != -1) {
            column++;
        }
        return ch;
    }

    /**
     * Peek one character without consuming it
     */
    public int peek() throws IOException {
        if (inputStream instanceof java.io.PushbackReader) {
            return ((java.io.PushbackReader) inputStream).read();
        }
        // Fallback: read and remember
        int ch = inputStream.read();
        if (ch != -1 && inputStream instanceof java.io.PushbackReader) {
            ((java.io.PushbackReader) inputStream).unread(ch);
        }
        return ch;
    }

    /**
     * Get current line number (1-based)
     */
    public long getLine() {
        return line;
    }

    /**
     * Get current column number (0-based)
     */
    public long getColumn() {
        return column;
    }

    /**
     * Get the current position as a string
     */
    public String getPosition() {
        return "line " + line + ", column " + column;
    }

    /**
     * Reset cursor to beginning
     */
    public void reset() {
        this.line = 1;
        this.column = 0;
    }

    /**
     * Close the underlying stream
     */
    public void close() throws IOException {
        inputStream.close();
    }

    /**
     * Create from a string
     */
    public static CursorStreamWrapper fromString(String json) {
        return new CursorStreamWrapper(new StringInputStream(json));
    }

    /**
     * Simple string input stream implementation
     */
    public static class StringInputStream implements InputStream {
        private final String str;
        private final int length;
        private int pos;

        public StringInputStream(String str) {
            this.str = str != null ? str : "";
            this.length = this.str.length();
            this.pos = 0;
        }

        @Override
        public int read() {
            if (pos >= length) {
                return -1;
            }
            return str.charAt(pos++);
        }

        @Override
        public int read(byte[] buffer, int offset, int length) {
            int count = 0;
            while (count < length && pos < this.length) {
                buffer[offset + count] = (byte) str.charAt(pos++);
                count++;
            }
            return count > 0 ? count : -1;
        }

        @Override
        public boolean eof() {
            return pos >= length;
        }
    }
}
