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

import com.github.jrapidjson.Handler;
import com.github.jrapidjson.Reader;
import com.github.jrapidjson.ParseResult;

/**
 * Simple SAX-style JSON reader example.
 * This example demonstrates how to use the SAX API to parse JSON.
 */
public class SimpleReader {

    /**
     * Custom handler that receives parsing events
     */
    static class MyHandler implements Handler {
        private int indent = 0;

        private void printIndent() {
            for (int i = 0; i < indent; i++) {
                System.out.print("  ");
            }
        }

        @Override
        public boolean onNull() {
            printIndent();
            System.out.println("Null()");
            return true;
        }

        @Override
        public boolean onBool(boolean value) {
            printIndent();
            System.out.println("Bool(" + value + ")");
            return true;
        }

        @Override
        public boolean onInt(int value) {
            printIndent();
            System.out.println("Int(" + value + ")");
            return true;
        }

        @Override
        public boolean onUint(long value) {
            printIndent();
            System.out.println("Uint(" + value + ")");
            return true;
        }

        @Override
        public boolean onInt64(long value) {
            printIndent();
            System.out.println("Int64(" + value + ")");
            return true;
        }

        @Override
        public boolean onUint64(long value) {
            printIndent();
            System.out.println("Uint64(" + value + ")");
            return true;
        }

        @Override
        public boolean onDouble(double value) {
            printIndent();
            System.out.println("Double(" + value + ")");
            return true;
        }

        @Override
        public boolean onRawNumber(String str, int length, boolean copy) {
            printIndent();
            System.out.println("RawNumber(" + str + ")");
            return true;
        }

        @Override
        public boolean onString(String str, int length, boolean copy) {
            printIndent();
            System.out.println("String(" + str + ")");
            return true;
        }

        @Override
        public boolean onStartObject() {
            printIndent();
            System.out.println("StartObject()");
            indent++;
            return true;
        }

        @Override
        public boolean onKey(String str, int length, boolean copy) {
            indent--; // Temporary decrease for key
            printIndent();
            System.out.println("Key(" + str + ")");
            indent++; // Restore indent
            return true;
        }

        @Override
        public boolean onEndObject(int memberCount) {
            indent--;
            printIndent();
            System.out.println("EndObject(" + memberCount + ")");
            return true;
        }

        @Override
        public boolean onStartArray() {
            printIndent();
            System.out.println("StartArray()");
            indent++;
            return true;
        }

        @Override
        public boolean onEndArray(int elementCount) {
            indent--;
            printIndent();
            System.out.println("EndArray(" + elementCount + ")");
            return true;
        }
    }

    public static void main(String[] args) {
        String json = " { \"hello\" : \"world\", \"t\" : true , \"f\" : false, \"n\": null, \"i\":123, \"pi\": 3.1416, \"a\":[1, 2, 3, 4] } ";

        System.out.println("Input JSON:");
        System.out.println(json);
        System.out.println();
        System.out.println("SAX Events:");

        MyHandler handler = new MyHandler();
        Reader reader = new Reader();
        ParseResult result = reader.parse(json, handler);

        if (!result.isOk()) {
            System.err.println("\nParse Error at offset " + result.getOffset() + ": " + result.getErrorMessage());
        }
    }
}
