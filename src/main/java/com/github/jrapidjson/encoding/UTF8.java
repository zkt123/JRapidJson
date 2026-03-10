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

package com.github.jrapidjson.encoding;

/**
 * UTF-8 encoding support.
 * Corresponds to rapidjson::UTF8 in the C++ version.
 */
public class UTF8 {

    /**
     * Validate a UTF-8 byte sequence
     */
    public static boolean validate(byte[] bytes, int offset, int length) {
        int end = offset + length;
        int i = offset;

        while (i < end) {
            byte b = bytes[i];

            if ((b & 0x80) == 0) {
                // 1-byte sequence (0xxxxxxx)
                i++;
            } else if ((b & 0xE0) == 0xC0) {
                // 2-byte sequence (110xxxxx 10xxxxxx)
                if (i + 1 >= end) return false;
                if ((bytes[i + 1] & 0xC0) != 0x80) return false;
                // Check for overlong encoding
                if ((b & 0x1E) == 0) return false;
                i += 2;
            } else if ((b & 0xF0) == 0xE0) {
                // 3-byte sequence (1110xxxx 10xxxxxx 10xxxxxx)
                if (i + 2 >= end) return false;
                if ((bytes[i + 1] & 0xC0) != 0x80) return false;
                if ((bytes[i + 2] & 0xC0) != 0x80) return false;
                // Check for overlong encoding
                if (b == (byte) 0xE0 && (bytes[i + 1] & 0x20) == 0) return false;
                // Check for surrogate range
                if (b == (byte) 0xED && (bytes[i + 1] & 0x20) != 0) return false;
                i += 3;
            } else if ((b & 0xF8) == 0xF0) {
                // 4-byte sequence (11110xxx 10xxxxxx 10xxxxxx 10xxxxxx)
                if (i + 3 >= end) return false;
                if ((bytes[i + 1] & 0xC0) != 0x80) return false;
                if ((bytes[i + 2] & 0xC0) != 0x80) return false;
                if ((bytes[i + 3] & 0xC0) != 0x80) return false;
                // Check for overlong encoding
                if (b == (byte) 0xF0 && (bytes[i + 1] & 0x30) == 0) return false;
                // Check for code point > U+10FFFF
                if (b > (byte) 0xF4) return false;
                if (b == (byte) 0xF4 && (bytes[i + 1] & 0x30) != 0) return false;
                i += 4;
            } else {
                return false;
            }
        }

        return true;
    }

    /**
     * Validate a Java char array as UTF-16
     */
    public static boolean validate(char[] chars, int offset, int length) {
        int end = offset + length;
        int i = offset;

        while (i < end) {
            char c = chars[i];

            if (Character.isHighSurrogate(c)) {
                // High surrogate must be followed by low surrogate
                if (i + 1 >= end) return false;
                if (!Character.isLowSurrogate(chars[i + 1])) return false;
                i += 2;
            } else if (Character.isLowSurrogate(c)) {
                // Low surrogate without high surrogate
                return false;
            } else {
                i++;
            }
        }

        return true;
    }

    /**
     * Encode a Unicode code point to UTF-8 bytes
     */
    public static byte[] encode(int codePoint) {
        if (codePoint < 0 || codePoint > 0x10FFFF) {
            throw new IllegalArgumentException("Invalid code point: " + codePoint);
        }

        if (codePoint <= 0x7F) {
            return new byte[]{(byte) codePoint};
        } else if (codePoint <= 0x7FF) {
            return new byte[]{
                    (byte) (0xC0 | (codePoint >> 6)),
                    (byte) (0x80 | (codePoint & 0x3F))
            };
        } else if (codePoint <= 0xFFFF) {
            return new byte[]{
                    (byte) (0xE0 | (codePoint >> 12)),
                    (byte) (0x80 | ((codePoint >> 6) & 0x3F)),
                    (byte) (0x80 | (codePoint & 0x3F))
            };
        } else {
            return new byte[]{
                    (byte) (0xF0 | (codePoint >> 18)),
                    (byte) (0x80 | ((codePoint >> 12) & 0x3F)),
                    (byte) (0x80 | ((codePoint >> 6) & 0x3F)),
                    (byte) (0x80 | (codePoint & 0x3F))
            };
        }
    }

    /**
     * Decode UTF-8 bytes to a Unicode code point
     */
    public static int decode(byte[] bytes, int offset) {
        byte b = bytes[offset];

        if ((b & 0x80) == 0) {
            return b & 0xFF;
        } else if ((b & 0xE0) == 0xC0) {
            return ((b & 0x1F) << 6) | (bytes[offset + 1] & 0x3F);
        } else if ((b & 0xF0) == 0xE0) {
            return ((b & 0x0F) << 12) |
                    ((bytes[offset + 1] & 0x3F) << 6) |
                    (bytes[offset + 2] & 0x3F);
        } else {
            return ((b & 0x07) << 18) |
                    ((bytes[offset + 1] & 0x3F) << 12) |
                    ((bytes[offset + 2] & 0x3F) << 6) |
                    (bytes[offset + 3] & 0x3F);
        }
    }

    /**
     * Get the number of bytes needed to encode a code point
     */
    public static int getEncodedLength(int codePoint) {
        if (codePoint <= 0x7F) return 1;
        if (codePoint <= 0x7FF) return 2;
        if (codePoint <= 0xFFFF) return 3;
        return 4;
    }

    /**
     * Count the number of UTF-8 characters in a byte sequence
     */
    public static int countChars(byte[] bytes, int offset, int length) {
        int count = 0;
        int end = offset + length;
        int i = offset;

        while (i < end) {
            byte b = bytes[i];
            if ((b & 0x80) == 0) {
                i++;
            } else if ((b & 0xE0) == 0xC0) {
                i += 2;
            } else if ((b & 0xF0) == 0xE0) {
                i += 3;
            } else {
                i += 4;
            }
            count++;
        }

        return count;
    }
}
