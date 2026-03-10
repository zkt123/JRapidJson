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
 * SimpleDom example - demonstrates basic DOM-style JSON manipulation.
 *
 * <p>This example shows how to parse JSON into a DOM tree and manipulate it.</p>
 */
public class SimpleDomExample {
    public static void main(String[] args) {
        // Example 1: Parse and query
        System.out.println("=== Example 1: Parse and Query ===");
        parseAndQuery();

        // Example 2: Create JSON programmatically
        System.out.println("\n=== Example 2: Create JSON Programmatically ===");
        createJsonProgrammatically();

        // Example 3: Modify existing JSON
        System.out.println("\n=== Example 3: Modify Existing JSON ===");
        modifyExistingJson();

        // Example 4: Traverse JSON tree
        System.out.println("\n=== Example 4: Traverse JSON Tree ===");
        traverseJsonTree();

        // Example 5: Type checking and conversion
        System.out.println("\n=== Example 5: Type Checking and Conversion ===");
        typeCheckingAndConversion();
    }

    private static void parseAndQuery() {
        String json = "{\"project\":\"RapidJSON\",\"stars\":100,\"active\":true}";
        System.out.println("Input: " + json);

        Document doc = new Document();
        doc.parse(json);

        if (doc.hasParseError()) {
            System.err.println("Parse error at offset " + doc.getErrorOffset());
            return;
        }

        // Query values
        System.out.println("project: " + doc.get("project").getString());
        System.out.println("stars: " + doc.get("stars").getInt());
        System.out.println("active: " + doc.get("active").getBool());

        // Check if member exists
        System.out.println("Has 'version': " + doc.hasMember("version"));
        System.out.println("Has 'stars': " + doc.hasMember("stars"));
    }

    private static void createJsonProgrammatically() {
        // Create an empty document with object root
        Document doc = new Document();
        doc.setObject();

        // Add string member
        doc.addMember("name", "John Doe");

        // Add number member
        doc.addMember("age", 30);

        // Add boolean member
        Value activeValue = new Value();
        activeValue.setBool(true);
        doc.addMember("active", activeValue);

        // Add nested object
        Value address = new Value();
        address.setObject();
        address.set("street", "123 Main St");
        address.set("city", "New York");
        doc.addMember("address", address);

        // Add array
        Value hobbies = new Value();
        hobbies.setArray();
        hobbies.pushBack("reading");
        hobbies.pushBack("coding");
        hobbies.pushBack("gaming");
        doc.addMember("hobbies", hobbies);

        // Output
        System.out.println("Created JSON:");
        System.out.println(RapidJson.stringifyPretty(doc));
    }

    private static void modifyExistingJson() {
        String json = "{\"name\":\"John\",\"age\":30,\"scores\":[85,90,78]}";
        System.out.println("Original: " + json);

        Document doc = new Document();
        doc.parse(json);

        // Modify simple value
        doc.get("name").setString("Jane");
        doc.get("age").setInt(25);

        // Add new member
        doc.addMember("city", "Boston");

        // Modify array
        Value scores = doc.get("scores");
        scores.set(0, 95);  // Change first score
        scores.pushBack(88); // Add new score

        // Remove member
        doc.removeMember("age");

        System.out.println("Modified: " + RapidJson.stringify(doc));
    }

    private static void traverseJsonTree() {
        String json = "[\n" +
                "  {\"name\":\"Alice\",\"age\":25},\n" +
                "  {\"name\":\"Bob\",\"age\":30},\n" +
                "  {\"name\":\"Charlie\",\"age\":35}\n" +
                "]";
        System.out.println("Input: " + json);

        Document doc = new Document();
        doc.parse(json);

        System.out.println("Traversing array of objects:");
        for (int i = 0; i < doc.getSize(); i++) {
            Value person = doc.get(i);
            String name = person.get("name").getString();
            int age = person.get("age").getInt();
            System.out.println("  [" + i + "] " + name + " (age " + age + ")");
        }

        // Traverse object members
        System.out.println("\nTraversing first person's properties:");
        Value firstPerson = doc.get(0);
        for (String key : firstPerson.getMemberNames()) {
            Value value = firstPerson.get(key);
            System.out.println("  " + key + " = " + valueToString(value));
        }
    }

    private static String valueToString(Value value) {
        if (value.isNull()) return "null";
        if (value.isBool()) return String.valueOf(value.getBool());
        if (value.isNumber()) return String.valueOf(value.getDouble());
        if (value.isString()) return "\"" + value.getString() + "\"";
        if (value.isArray()) return "[array of " + value.getSize() + " items]";
        if (value.isObject()) return "[object of " + value.getSize() + " members]";
        return "unknown";
    }

    private static void typeCheckingAndConversion() {
        String json = "[42, 3.14, \"hello\", true, null, [], {}]";
        System.out.println("Input: " + json);

        Document doc = new Document();
        doc.parse(json);

        System.out.println("\nType checking each element:");
        for (int i = 0; i < doc.getSize(); i++) {
            Value val = doc.get(i);
            System.out.print("  [" + i + "] ");

            if (val.isNull()) {
                System.out.println("NULL");
            } else if (val.isBool()) {
                System.out.println("BOOL: " + val.getBool());
            } else if (val.isInt()) {
                System.out.println("INT: " + val.getInt());
            } else if (val.isInt64()) {
                System.out.println("INT64: " + val.getInt64());
            } else if (val.isUint()) {
                System.out.println("UINT: " + val.getUint());
            } else if (val.isUint64()) {
                System.out.println("UINT64: " + val.getUint64());
            } else if (val.isDouble()) {
                System.out.println("DOUBLE: " + val.getDouble());
            } else if (val.isString()) {
                System.out.println("STRING: " + val.getString());
            } else if (val.isArray()) {
                System.out.println("ARRAY (size: " + val.getSize() + ")");
            } else if (val.isObject()) {
                System.out.println("OBJECT (size: " + val.getSize() + ")");
            } else {
                System.out.println("UNKNOWN");
            }
        }

        // Type conversion validation
        System.out.println("\nType conversion validation:");
        String numberJson = "[42, 2147483648, 3.14, 3.0]";
        Document numDoc = new Document();
        numDoc.parse(numberJson);

        for (int i = 0; i < numDoc.getSize(); i++) {
            Value num = numDoc.get(i);
            System.out.println("  Value: " + RapidJson.stringify(num));
            System.out.println("    canConvertToInt: " + num.canConvertToInt());
            System.out.println("    canConvertToInt64: " + num.canConvertToInt64());
            System.out.println("    canConvertToDouble: " + num.canConvertToDouble());
        }
    }
}
