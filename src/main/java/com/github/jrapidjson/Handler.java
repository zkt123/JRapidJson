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

import java.math.BigDecimal;

/**
 * Handler interface for SAX-style JSON parsing.
 * Corresponds to rapidjson::Handler concept in the C++ version.
 *
 * Users implement this interface to receive parsing events.
 * All methods should return true to continue parsing, or false to stop.
 */
public interface Handler {

    /**
     * Handle a null value
     * @return true to continue parsing, false to stop
     */
    boolean onNull();

    /**
     * Handle a boolean value
     * @param value the boolean value
     * @return true to continue parsing, false to stop
     */
    boolean onBool(boolean value);

    /**
     * Handle an integer value
     * @param value the integer value
     * @return true to continue parsing, false to stop
     */
    boolean onInt(int value);

    /**
     * Handle an unsigned integer value
     * @param value the unsigned integer value (as long for Java compatibility)
     * @return true to continue parsing, false to stop
     */
    boolean onUint(long value);

    /**
     * Handle a 64-bit integer value
     * @param value the 64-bit integer value
     * @return true to continue parsing, false to stop
     */
    boolean onInt64(long value);

    /**
     * Handle an unsigned 64-bit integer value
     * @param value the unsigned 64-bit integer value
     * @return true to continue parsing, false to stop
     */
    boolean onUint64(long value);

    /**
     * Handle a double value
     * @param value the double value
     * @return true to continue parsing, false to stop
     */
    boolean onDouble(double value);

    /**
     * Handle a BigDecimal value for arbitrary precision numbers.
     * This is an extension for financial applications.
     * @param value the BigDecimal value
     * @return true to continue parsing, false to stop
     */
    default boolean onBigDecimal(BigDecimal value) {
        return onDouble(value.doubleValue());
    }

    /**
     * Handle a raw number as string (when PARSE_NUMBERS_AS_STRING_FLAG is set)
     * @param str the number as string
     * @param length the length of the string
     * @param copy whether the string should be copied
     * @return true to continue parsing, false to stop
     */
    boolean onRawNumber(String str, int length, boolean copy);

    /**
     * Handle a string value
     * @param str the string value
     * @param length the length of the string
     * @param copy whether the string should be copied
     * @return true to continue parsing, false to stop
     */
    boolean onString(String str, int length, boolean copy);

    /**
     * Handle the start of an object
     * @return true to continue parsing, false to stop
     */
    boolean onStartObject();

    /**
     * Handle an object key (same as string but semantic difference)
     * @param str the key string
     * @param length the length of the key
     * @param copy whether the key should be copied
     * @return true to continue parsing, false to stop
     */
    boolean onKey(String str, int length, boolean copy);

    /**
     * Handle the end of an object
     * @param memberCount the number of members in the object
     * @return true to continue parsing, false to stop
     */
    boolean onEndObject(int memberCount);

    /**
     * Handle the start of an array
     * @return true to continue parsing, false to stop
     */
    boolean onStartArray();

    /**
     * Handle the end of an array
     * @param elementCount the number of elements in the array
     * @return true to continue parsing, false to stop
     */
    boolean onEndArray(int elementCount);
}
