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
 * Main configuration class for RapidJSON Java.
 * Contains global settings and utility methods.
 */
public class RapidJson {

    // Version information
    public static final String VERSION = "1.0.0";
    public static final int VERSION_MAJOR = 1;
    public static final int VERSION_MINOR = 0;
    public static final int VERSION_PATCH = 0;

    // Default configuration values
    public static final int DEFAULT_MAX_DECIMAL_PLACES = 324;
    public static final int DEFAULT_STACK_CAPACITY = 1024;
    public static final int DEFAULT_STRING_BUFFER_CAPACITY = 256;
    public static final int DEFAULT_CHUNK_CAPACITY = 64 * 1024;
    public static final int DEFAULT_OBJECT_CAPACITY = 16;
    public static final int DEFAULT_ARRAY_CAPACITY = 16;

    // Feature flags
    public static final int FLAG_NONE = 0;

    // Parse flags - must match original RapidJSON behavior
    public static final int PARSE_DEFAULT_FLAGS = 0;
    public static final int PARSE_INSITU_FLAG = 1;
    public static final int PARSE_VALIDATE_ENCODING_FLAG = 2;
    public static final int PARSE_ITERATIVE_FLAG = 4;
    public static final int PARSE_STOP_WHEN_DONE_FLAG = 8;
    public static final int PARSE_FULL_PRECISION_FLAG = 16;
    public static final int PARSE_COMMENTS_FLAG = 32;
    public static final int PARSE_NUMBERS_AS_STRING_FLAG = 64;
    public static final int PARSE_TRAILING_COMMAS_FLAG = 128;
    public static final int PARSE_NAN_AND_INF_FLAG = 256;
    public static final int PARSE_ESCAPED_APOSTROPHE_FLAG = 512;

    // Write flags
    public static final int WRITE_DEFAULT_FLAGS = 0;
    public static final int WRITE_VALIDATE_ENCODING_FLAG = 1;
    public static final int WRITE_NAN_AND_INF_FLAG = 2;
    public static final int WRITE_NAN_AND_INF_NULL_FLAG = 4;

    /**
     * Check if a specific parse flag is set
     */
    public static boolean hasFlag(int flags, int flag) {
        return (flags & flag) != 0;
    }

    /**
     * Utility method to parse JSON string to Document
     */
    public static Document parse(String json) {
        Document doc = new Document();
        doc.parse(json);
        return doc;
    }

    /**
     * Utility method to parse JSON string with specific flags
     */
    public static Document parse(String json, int flags) {
        Document doc = new Document();
        doc.parse(json, flags);
        return doc;
    }

    /**
     * Utility method to stringify a Value to JSON
     */
    public static String stringify(Value value) {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);
        value.accept(writer);
        return buffer.toString();
    }

    /**
     * Utility method to stringify a Value with pretty formatting
     */
    public static String stringifyPretty(Value value) {
        StringBuffer buffer = new StringBuffer();
        PrettyWriter writer = new PrettyWriter(buffer);
        value.accept(writer);
        return buffer.toString();
    }
}
