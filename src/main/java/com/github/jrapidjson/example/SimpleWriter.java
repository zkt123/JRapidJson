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

package com.github.jrapidjson.example;

import com.github.jrapidjson.Writer;
import com.github.jrapidjson.StringBuffer;

/**
 * SimpleWriter example - demonstrates JSON generation using Writer API.
 *
 * <p>This example shows how to generate JSON programmatically using the Writer class.</p>
 */
public class SimpleWriter {
    public static void main(String[] args) {
        StringBuffer buffer = new StringBuffer();
        Writer writer = new Writer(buffer);

        writer.onStartObject();               // Between onStartObject()/onEndObject()
        writer.onKey("hello");                // output a key,
        writer.onString("world");             // followed by a value.
        writer.onKey("t");
        writer.onBool(true);
        writer.onKey("f");
        writer.onBool(false);
        writer.onKey("n");
        writer.onNull();
        writer.onKey("i");
        writer.onUint(123);
        writer.onKey("pi");
        writer.onDouble(3.1416);
        writer.onKey("a");
        writer.onStartArray();                // Between onStartArray()/onEndArray()
        for (int i = 0; i < 4; i++)
            writer.onUint(i);                 // all values are elements of the array.
        writer.onEndArray(4);
        writer.onEndObject(7);                // 7 members in the object

        // {"hello":"world","t":true,"f":false,"n":null,"i":123,"pi":3.1416,"a":[0,1,2,3]}
        System.out.println(buffer.toString());
    }
}
