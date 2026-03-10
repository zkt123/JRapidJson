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
 * Error codes for JSON Schema validation.
 * Corresponds to rapidjson::ValidateErrorCode in the C++ version.
 */
public enum ValidateErrorCode {
    // Top level error codes
    VALIDATE_ERRORS(-1, "Multiple validation errors"),
    VALIDATE_ERROR_NONE(0, "No error"),

    // Number validation errors
    VALIDATE_ERROR_MULTIPLE_OF(1, "Number is not a multiple of 'multipleOf'"),
    VALIDATE_ERROR_MAXIMUM(2, "Number is greater than 'maximum'"),
    VALIDATE_ERROR_EXCLUSIVE_MAXIMUM(3, "Number is greater than or equal to 'maximum'"),
    VALIDATE_ERROR_MINIMUM(4, "Number is less than 'minimum'"),
    VALIDATE_ERROR_EXCLUSIVE_MINIMUM(5, "Number is less than or equal to 'minimum'"),

    // String validation errors
    VALIDATE_ERROR_MAX_LENGTH(6, "String is longer than 'maxLength'"),
    VALIDATE_ERROR_MIN_LENGTH(7, "String is shorter than 'minLength'"),
    VALIDATE_ERROR_PATTERN(8, "String does not match 'pattern'"),

    // Array validation errors
    VALIDATE_ERROR_MAX_ITEMS(9, "Array has more items than 'maxItems'"),
    VALIDATE_ERROR_MIN_ITEMS(10, "Array has fewer items than 'minItems'"),
    VALIDATE_ERROR_UNIQUE_ITEMS(11, "Array has duplicate items but 'uniqueItems' is true"),
    VALIDATE_ERROR_ADDITIONAL_ITEMS(12, "Array has additional items not allowed by schema"),

    // Object validation errors
    VALIDATE_ERROR_MAX_PROPERTIES(13, "Object has more properties than 'maxProperties'"),
    VALIDATE_ERROR_MIN_PROPERTIES(14, "Object has fewer properties than 'minProperties'"),
    VALIDATE_ERROR_REQUIRED(15, "Object is missing required property"),
    VALIDATE_ERROR_ADDITIONAL_PROPERTIES(16, "Object has additional properties not allowed by schema"),
    VALIDATE_ERROR_PATTERN_PROPERTIES(17, "Pattern property validation failed"),
    VALIDATE_ERROR_DEPENDENCIES(18, "Dependency validation failed"),

    // Generic validation errors
    VALIDATE_ERROR_ENUM(19, "Value is not one of the allowed 'enum' values"),
    VALIDATE_ERROR_TYPE(20, "Value type does not match 'type'"),

    // Combination schema errors
    VALIDATE_ERROR_ONE_OF(21, "Value does not match any schema in 'oneOf'"),
    VALIDATE_ERROR_ONE_OF_MATCH(22, "Value matches more than one schema in 'oneOf'"),
    VALIDATE_ERROR_ALL_OF(23, "Value does not match all schemas in 'allOf'"),
    VALIDATE_ERROR_ANY_OF(24, "Value does not match any schema in 'anyOf'"),
    VALIDATE_ERROR_NOT(25, "Value matches schema in 'not'"),

    // Read/Write only errors
    VALIDATE_ERROR_READ_ONLY(26, "Property is read-only"),
    VALIDATE_ERROR_WRITE_ONLY(27, "Property is write-only");

    private final int code;
    private final String message;

    ValidateErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public boolean isError() {
        return this != VALIDATE_ERROR_NONE;
    }

    public boolean isOk() {
        return this == VALIDATE_ERROR_NONE;
    }

    public static ValidateErrorCode fromCode(int code) {
        for (ValidateErrorCode ec : values()) {
            if (ec.code == code) {
                return ec;
            }
        }
        return VALIDATE_ERROR_NONE;
    }
}
