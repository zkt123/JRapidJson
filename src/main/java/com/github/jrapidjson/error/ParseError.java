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

package com.github.jrapidjson.error;

import com.github.jrapidjson.ParseErrorCode;

/**
 * English error messages for parse errors.
 * Corresponds to rapidjson::GetParseError_En in the C++ version.
 */
public class ParseError {

    private static final String[] ERROR_MESSAGES = {
            "No error",                                              // NONE
            "The document is empty.",                                  // DOCUMENT_EMPTY
            "The document root must not follow by other values.",      // DOCUMENT_ROOT_NOT_SINGULAR
            "Invalid value.",                                          // VALUE_INVALID
            "Missing a name for object member.",                       // OBJECT_MISS_NAME
            "Missing a colon after a name of object member.",          // OBJECT_MISS_COLON
            "Missing a comma or '}' after an object member.",          // OBJECT_MISS_COMMA_OR_CURLY_BRACKET
            "Missing a comma or ']' after an array element.",          // ARRAY_MISS_COMMA_OR_SQUARE_BRACKET
            "Incorrect hex digit after \\u escape in string.",         // STRING_UNICODE_ESCAPE_INVALID_HEX
            "The surrogate pair in string is invalid.",                // STRING_UNICODE_SURROGATE_INVALID
            "Invalid escape character in string.",                     // STRING_ESCAPE_INVALID
            "Missing a closing quotation mark in string.",             // STRING_MISS_QUOTATION_MARK
            "Invalid encoding in string.",                             // STRING_INVALID_ENCODING
            "Number too big to be stored in double.",                  // NUMBER_TOO_BIG
            "Miss fraction part in number.",                           // NUMBER_MISS_FRACTION
            "Miss exponent in number.",                                // NUMBER_MISS_EXPONENT
            "Parsing was terminated.",                                 // TERMINATION
            "Unspecific syntax error.",                                // UNSPECIFIC_SYNTAX_ERROR
            "Number exceeds valid range.",                             // NUMBER_OUT_OF_RANGE (CVE-2024-38517 fix)
            "Buffer overflow detected.",                               // BUFFER_OVERFLOW (Heap overflow fix)
            "Invalid UTF-8 sequence."                                  // INVALID_UTF8
    };

    /**
     * Get error message for a parse error code
     */
    public static String getMessage(ParseErrorCode code) {
        int index = code.ordinal();
        if (index >= 0 && index < ERROR_MESSAGES.length) {
            return ERROR_MESSAGES[index];
        }
        return "Unknown error.";
    }

    /**
     * Get error message with offset information
     */
    public static String getMessage(ParseErrorCode code, long offset) {
        return getMessage(code) + " at offset " + offset;
    }

    /**
     * Get error message for a code value
     */
    public static String getMessage(int code) {
        return getMessage(ParseErrorCode.fromCode(code));
    }
}
