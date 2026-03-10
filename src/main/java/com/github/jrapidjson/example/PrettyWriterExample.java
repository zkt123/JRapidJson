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

import com.github.jrapidjson.*;

/**
 * PrettyWriter example - demonstrates JSON pretty formatting.
 *
 * <p>This example shows how to generate formatted (pretty-printed) JSON output
 * using the PrettyWriter class.</p>
 */
public class PrettyWriterExample {
    public static void main(String[] args) {
        // Parse some JSON
        String json = "{\"name\":\"John\",\"age\":30,\"address\":{\"street\":\"123 Main St\",\"city\":\"New York\"},\"hobbies\":[\"reading\",\"swimming\",\"coding\"]}";

        System.out.println("Input JSON:");
        System.out.println(json);
        System.out.println();

        // Parse to document
        Document doc = new Document();
        doc.parse(json);

        if (doc.hasParseError()) {
            System.err.println("Parse error: " + doc.getErrorMessage());
            return;
        }

        // Output compact JSON
        System.out.println("Compact JSON:");
        System.out.println(RapidJson.stringify(doc));
        System.out.println();

        // Output pretty JSON
        System.out.println("Pretty JSON:");
        System.out.println(RapidJson.stringifyPretty(doc));
        System.out.println();

        // Using PrettyWriter directly
        System.out.println("Using PrettyWriter directly:");
        StringBuffer buffer = new StringBuffer();
        PrettyWriter writer = new PrettyWriter(buffer);

        writer.onStartObject();
        writer.onKey("application");
        writer.onString("RapidJSON Java");
        writer.onKey("version");
        writer.onString("1.0.0");
        writer.onKey("features");
        writer.onStartArray();
        writer.onString("Fast parsing");
        writer.onString("Memory efficient");
        writer.onString("Schema validation");
        writer.onString("JSON Pointer");
        writer.onEndArray(4);
        writer.onKey("stats");
        writer.onStartObject();
        writer.onKey("lines");
        writer.onInt(8000);
        writer.onKey("files");
        writer.onInt(45);
        writer.onEndObject(2);
        writer.onEndObject(3);

        System.out.println(buffer.toString());
    }
}
