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
 * Default implementation of Handler interface.
 * All methods return true by default. Override as needed.
 * Corresponds to rapidjson::BaseReaderHandler in the C++ version.
 */
public class BaseHandler implements Handler {

    @Override
    public boolean onNull() {
        return true;
    }

    @Override
    public boolean onBool(boolean value) {
        return true;
    }

    @Override
    public boolean onInt(int value) {
        return true;
    }

    @Override
    public boolean onUint(long value) {
        return true;
    }

    @Override
    public boolean onInt64(long value) {
        return true;
    }

    @Override
    public boolean onUint64(long value) {
        return true;
    }

    @Override
    public boolean onDouble(double value) {
        return true;
    }

    @Override
    public boolean onBigDecimal(BigDecimal value) {
        return true;
    }

    @Override
    public boolean onRawNumber(String str, int length, boolean copy) {
        return true;
    }

    @Override
    public boolean onString(String str, int length, boolean copy) {
        return true;
    }

    @Override
    public boolean onStartObject() {
        return true;
    }

    @Override
    public boolean onKey(String str, int length, boolean copy) {
        return true;
    }

    @Override
    public boolean onEndObject(int memberCount) {
        return true;
    }

    @Override
    public boolean onStartArray() {
        return true;
    }

    @Override
    public boolean onEndArray(int elementCount) {
        return true;
    }
}
