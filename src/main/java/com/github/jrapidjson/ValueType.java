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
 * Type of a JSON value.
 * Corresponds to rapidjson::Type in the C++ version.
 */
public enum ValueType {
    /**
     * null value
     */
    NULL_TYPE(0),

    /**
     * false value
     */
    FALSE_TYPE(1),

    /**
     * true value
     */
    TRUE_TYPE(2),

    /**
     * object value
     */
    OBJECT_TYPE(3),

    /**
     * array value
     */
    ARRAY_TYPE(4),

    /**
     * string value
     */
    STRING_TYPE(5),

    /**
     * number value (signed integer)
     */
    NUMBER_TYPE_INT(6),

    /**
     * number value (unsigned integer)
     */
    NUMBER_TYPE_UINT(7),

    /**
     * number value (64-bit integer)
     */
    NUMBER_TYPE_INT64(8),

    /**
     * number value (unsigned 64-bit integer)
     */
    NUMBER_TYPE_UINT64(9),

    /**
     * number value (double)
     */
    NUMBER_TYPE_DOUBLE(10);

    private final int type;

    ValueType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    /**
     * Check if this is a null type
     */
    public boolean isNull() {
        return this == NULL_TYPE;
    }

    /**
     * Check if this is a boolean type (true or false)
     */
    public boolean isBool() {
        return this == TRUE_TYPE || this == FALSE_TYPE;
    }

    /**
     * Check if this is an object type
     */
    public boolean isObject() {
        return this == OBJECT_TYPE;
    }

    /**
     * Check if this is an array type
     */
    public boolean isArray() {
        return this == ARRAY_TYPE;
    }

    /**
     * Check if this is a string type
     */
    public boolean isString() {
        return this == STRING_TYPE;
    }

    /**
     * Check if this is a number type
     */
    public boolean isNumber() {
        return this == NUMBER_TYPE_INT ||
               this == NUMBER_TYPE_UINT ||
               this == NUMBER_TYPE_INT64 ||
               this == NUMBER_TYPE_UINT64 ||
               this == NUMBER_TYPE_DOUBLE ||
               this == NUMBER_TYPE_BIGDECIMAL;
    }

    /** BigDecimal number type for arbitrary precision */
    public static final ValueType NUMBER_TYPE_BIGDECIMAL;
    static {
        NUMBER_TYPE_BIGDECIMAL = new ValueType("NUMBER_TYPE_BIGDECIMAL");
    }
}
