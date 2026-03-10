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
import com.github.jrapidjson.JsonPointer;
import com.github.jrapidjson.Value;
import com.github.jrapidjson.RapidJson;

/**
 * JsonPointer example - demonstrates JSON Pointer (RFC 6901) usage.
 *
 * <p>JSON Pointer is a standardized syntax for identifying a specific value
 * within a JSON document. It uses a string of tokens separated by '/' characters.</p>
 *
 * <p>Example: "/foo/0/bar" points to document["foo"][0]["bar"]</p>
 */
public class JsonPointerExample {
    public static void main(String[] args) {
        // Sample JSON document
        String json = "{\n" +
                "  \"name\": \"John\",\n" +
                "  \"age\": 30,\n" +
                "  \"address\": {\n" +
                "    \"street\": \"123 Main St\",\n" +
                "    \"city\": \"New York\"\n" +
                "  },\n" +
                "  \"phones\": [\n" +
                "    {\"type\": \"home\", \"number\": \"212-555-1234\"},\n" +
                "    {\"type\": \"work\", \"number\": \"646-555-4567\"}\n" +
                "  ]\n" +
                "}";

        System.out.println("Original JSON:");
        System.out.println(json);
        System.out.println();

        // Parse the document
        Document doc = new Document();
        doc.parse(json);

        if (doc.hasParseError()) {
            System.err.println("Parse error: " + doc.getErrorMessage());
            return;
        }

        // Example 1: Basic pointer access
        System.out.println("=== Basic Pointer Access ===");
        JsonPointer pointer1 = new JsonPointer("/name");
        Value name = pointer1.get(doc);
        System.out.println("/name = " + (name != null ? name.getString() : "null"));

        // Example 2: Nested object access
        System.out.println("\n=== Nested Object Access ===");
        JsonPointer pointer2 = new JsonPointer("/address/city");
        Value city = pointer2.get(doc);
        System.out.println("/address/city = " + (city != null ? city.getString() : "null"));

        // Example 3: Array access
        System.out.println("\n=== Array Access ===");
        JsonPointer pointer3 = new JsonPointer("/phones/0/number");
        Value phone = pointer3.get(doc);
        System.out.println("/phones/0/number = " + (phone != null ? phone.getString() : "null"));

        JsonPointer pointer4 = new JsonPointer("/phones/1/type");
        Value phoneType = pointer4.get(doc);
        System.out.println("/phones/1/type = " + (phoneType != null ? phoneType.getString() : "null"));

        // Example 4: Check existence
        System.out.println("\n=== Check Existence ===");
        JsonPointer pointer5 = new JsonPointer("/address/zip");
        System.out.println("/address/zip exists: " + pointer5.exists(doc));

        JsonPointer pointer6 = new JsonPointer("/address/city");
        System.out.println("/address/city exists: " + pointer6.exists(doc));

        // Example 5: Set value
        System.out.println("\n=== Set Value ===");
        JsonPointer pointer7 = new JsonPointer("/age");
        Value newAge = new Value();
        newAge.setInt(31);
        pointer7.set(doc, newAge);
        System.out.println("After setting /age to 31:");
        System.out.println(RapidJson.stringifyPretty(doc));

        // Example 6: Create new value with intermediate objects
        System.out.println("\n=== Create New Value ===");
        JsonPointer pointer8 = new JsonPointer("/address/zip");
        Value zipValue = new Value();
        zipValue.setString("10001");
        pointer8.create(doc, zipValue);
        System.out.println("After creating /address/zip:");
        System.out.println(RapidJson.stringifyPretty(doc));

        // Example 7: Erase value
        System.out.println("\n=== Erase Value ===");
        JsonPointer pointer9 = new JsonPointer("/phones/0");
        pointer9.erase(doc);
        System.out.println("After erasing /phones/0:");
        System.out.println(RapidJson.stringifyPretty(doc));

        // Example 8: Append to array (using "-" token)
        System.out.println("\n=== Append to Array ===");
        JsonPointer pointer10 = new JsonPointer("/phones/-");
        Value newPhone = new Value();
        newPhone.setObject();
        newPhone.set("type", "mobile");
        newPhone.set("number", "917-555-7890");
        pointer10.create(doc, newPhone);
        System.out.println("After appending to /phones/-:");
        System.out.println(RapidJson.stringifyPretty(doc));

        // Example 9: URI fragment notation
        System.out.println("\n=== URI Fragment Notation ===");
        JsonPointer pointer11 = new JsonPointer("#/name");
        Value name2 = pointer11.get(doc);
        System.out.println("#/name = " + (name2 != null ? name2.getString() : "null"));

        // Example 10: Build pointer dynamically
        System.out.println("\n=== Build Pointer Dynamically ===");
        JsonPointer dynamicPointer = new JsonPointer();
        dynamicPointer = dynamicPointer.append("phones");
        dynamicPointer = dynamicPointer.append(0);
        dynamicPointer = dynamicPointer.append("type");
        System.out.println("Dynamic pointer: " + dynamicPointer.toString());
        Value dynamicValue = dynamicPointer.get(doc);
        System.out.println("Value: " + (dynamicValue != null ? dynamicValue.getString() : "null"));

        // Example 11: Special character escaping
        System.out.println("\n=== Special Character Escaping ===");
        String jsonWithSpecialChars = "{\"a/b\": 1, \"c~d\": 2}";
        Document doc2 = new Document();
        doc2.parse(jsonWithSpecialChars);
        System.out.println("JSON with special keys: " + jsonWithSpecialChars);

        // Access key with "/" (escaped as ~1)
        JsonPointer pointer12 = new JsonPointer("/a~1b");
        Value val1 = pointer12.get(doc2);
        System.out.println("/a~1b (key 'a/b') = " + (val1 != null ? val1.getInt() : "null"));

        // Access key with "~" (escaped as ~0)
        JsonPointer pointer13 = new JsonPointer("/c~0d");
        Value val2 = pointer13.get(doc2);
        System.out.println("/c~0d (key 'c~d') = " + (val2 != null ? val2.getInt() : "null"));

        // Example 12: Get pointer as URI fragment
        System.out.println("\n=== Pointer as URI Fragment ===");
        JsonPointer pointer14 = new JsonPointer("/phones/0/number");
        System.out.println("Pointer: " + pointer14.toString());
        System.out.println("URI Fragment: " + pointer14.toUriFragment());
    }
}
