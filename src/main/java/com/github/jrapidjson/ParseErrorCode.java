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
 * Error codes returned by the JSON parser.
 * Corresponds to rapidjson::ParseErrorCode in the C++ version.
 */
public enum ParseErrorCode {
    /**
     * No error.
     */
    NONE(0, "No error"),

    /**
     * The document is empty.
     */
    DOCUMENT_EMPTY(1, "The document is empty"),

    /**
     * The document root must not be followed by other values.
     */
    DOCUMENT_ROOT_NOT_SINGULAR(2, "The document root must not be followed by other values"),

    /**
     * Invalid value.
     */
    VALUE_INVALID(3, "Invalid value"),

    /**
     * Missing a name for object member.
     */
    OBJECT_MISS_NAME(4, "Missing a name for object member"),

    /**
     * Missing a colon after a name of object member.
     */
    OBJECT_MISS_COLON(5, "Missing a colon after a name of object member"),

    /**
     * Missing a comma or '}' after an object member.
     */
    OBJECT_MISS_COMMA_OR_CURLY_BRACKET(6, "Missing a comma or '}' after an object member"),

    /**
     * Missing a comma or ']' after an array element.
     */
    ARRAY_MISS_COMMA_OR_SQUARE_BRACKET(7, "Missing a comma or ']' after an array element"),

    /**
     * Incorrect hex digit after \\u escape in string.
     */
    STRING_UNICODE_ESCAPE_INVALID_HEX(8, "Incorrect hex digit after \\u escape in string"),

    /**
     * The surrogate pair in string is invalid.
     */
    STRING_UNICODE_SURROGATE_INVALID(9, "The surrogate pair in string is invalid"),

    /**
     * Invalid escape character in string.
     */
    STRING_ESCAPE_INVALID(10, "Invalid escape character in string"),

    /**
     * Missing a closing quotation mark in string.
     */
    STRING_MISS_QUOTATION_MARK(11, "Missing a closing quotation mark in string"),

    /**
     * Invalid encoding in string.
     */
    STRING_INVALID_ENCODING(12, "Invalid encoding in string"),

    /**
     * Number too big to be stored in double.
     */
    NUMBER_TOO_BIG(13, "Number too big to be stored in double"),

    /**
     * Miss fraction part in number.
     */
    NUMBER_MISS_FRACTION(14, "Miss fraction part in number"),

    /**
     * Miss exponent in number.
     */
    NUMBER_MISS_EXPONENT(15, "Miss exponent in number"),

    /**
     * Parsing was terminated.
     */
    TERMINATION(16, "Parsing was terminated"),

    /**
     * Unspecific syntax error.
     */
    UNSPECIFIC_SYNTAX_ERROR(17, "Unspecific syntax error"),

    /**
     * Number exceeds integer range - security fix for CVE-2024-38517
     */
    NUMBER_OUT_OF_RANGE(18, "Number exceeds valid range"),

    /**
     * Buffer overflow detected - security fix for heap buffer overflow
     */
    BUFFER_OVERFLOW(19, "Buffer overflow detected"),

    /**
     * Invalid UTF-8 sequence
     */
    INVALID_UTF8(20, "Invalid UTF-8 sequence");

    private final int code;
    private final String message;

    ParseErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Check if this error code indicates no error
     */
    public boolean isOk() {
        return this == NONE;
    }

    /**
     * Check if this error code indicates an error
     */
    public boolean isError() {
        return this != NONE;
    }

    /**
     * Get error code by integer value
     */
    public static ParseErrorCode fromCode(int code) {
        for (ParseErrorCode ec : values()) {
            if (ec.code == code) {
                return ec;
            }
        }
        return UNSPECIFIC_SYNTAX_ERROR;
    }
}
