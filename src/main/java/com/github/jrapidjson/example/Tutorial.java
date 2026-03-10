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

import com.github.jrapidjson.Document;
import com.github.jrapidjson.Value;
import com.github.jrapidjson.ValueType;
import com.github.jrapidjson.RapidJson;

/**
 * Tutorial example showing basic usage of DOM-style API.
 * This is the Java equivalent of the C++ tutorial.cpp example.
 */
public class Tutorial {

    public static void main(String[] args) {
        //////////////////////////////////////////////////////////////////////////////
        // 1. Parse a JSON text string to a document.

        String json = " { \"hello\" : \"world\", \"t\" : true , \"f\" : false, \"n\": null, \"i\":123, \"pi\": 3.1416, \"a\":[1, 2, 3, 4] } ";
        System.out.println("Original JSON:\n " + json);

        Document document = new Document();

        // "normal" parsing, decode strings to new buffers.
        if (document.parse(json).hasParseError()) {
            System.err.println("Parse error at offset: " + document.getErrorOffset());
            return;
        }

        System.out.println("\nParsing to document succeeded.");

        //////////////////////////////////////////////////////////////////////////////
        // 2. Access values in document.

        System.out.println("\nAccess values in document:");
        assert document.isObject() : "Document is a JSON value represents the root of DOM. Root can be either an object or array.";

        assert document.hasMember("hello") : "Document should have 'hello' member";
        assert document.get("hello").isString() : "'hello' should be a string";
        System.out.println("hello = " + document.get("hello").getString());

        // Using single lookup to check the existing of member and its value:
        if (document.hasMember("hello") && document.get("hello").isString()) {
            System.out.println("hello = " + document.get("hello").getString());
        }

        assert document.get("t").isBool();
        System.out.println("t = " + document.get("t").getBool());

        assert document.get("f").isBool();
        System.out.println("f = " + document.get("f").getBool());

        System.out.println("n = " + (document.get("n").isNull() ? "null" : "not null"));

        assert document.get("i").isNumber();
        // In this case, IsUint()/IsInt64()/IsUint64() also return true.
        System.out.println("i = " + document.get("i").getInt());
        // Alternative: document.get("i").getInt64()

        assert document.get("pi").isNumber();
        assert document.get("pi").isDouble();
        System.out.println("pi = " + document.get("pi").getDouble());

        {
            Value a = document.get("a"); // Using a reference for consecutive access is handy and faster.
            assert a.isArray();
            for (int i = 0; i < a.getSize(); i++) {
                System.out.println("a[" + i + "] = " + a.get(i).getInt());
            }

            int y = a.get(0).getInt();
            // (void)y; // Suppress unused variable warning
        }

        //////////////////////////////////////////////////////////////////////////////
        // 3. Modify values in document.

        // Change i to a bigger number
        document.get("i").setInt(65535);
        // or document.get("i").setInt64(65535);

        // Add a new member
        document.addMember("newMember", "I am a new member");

        // Add a new array element
        Value a = document.get("a");
        a.pushBack(5);

        //////////////////////////////////////////////////////////////////////////////
        // 4. Making string values.

        // This version of setString() just store the pointer to the string.
        // So it is for literal and string that exists within value's life-cycle.
        {
            Value author;
            char[] buffer = "Milo Yip".toCharArray();
            // author.SetString(buffer, buffer.length, document.getAllocator());
            author.setString(new String(buffer));
            // Shorter but slower version:
            // author.SetString("Milo Yip");
            document.addMember("author", author);
        }

        //////////////////////////////////////////////////////////////////////////////
        // 5. Stringify JSON

        System.out.println("\nModified JSON:");
        System.out.println(RapidJson.stringify(document));

        System.out.println("\nPretty JSON:");
        System.out.println(RapidJson.stringifyPretty(document));
    }
}
