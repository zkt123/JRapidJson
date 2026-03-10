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
import com.github.jrapidjson.RapidJson;
import java.util.HashSet;
import java.util.Set;

/**
 * FilterKey example - demonstrates filtering keys from JSON.
 *
 * <p>This example shows how to filter out specific keys from a JSON document,
 * similar to the filterkey example in the original RapidJSON C++ project.</p>
 */
public class FilterKeyExample {
    public static void main(String[] args) {
        // Sample JSON document
        String json = "{\n" +
                "  \"name\": \"John Doe\",\n" +
                "  \"age\": 30,\n" +
                "  \"email\": \"john@example.com\",\n" +
                "  \"password\": \"secret123\",\n" +
                "  \"address\": {\n" +
                "    \"street\": \"123 Main St\",\n" +
                "    \"city\": \"New York\",\n" +
                "    \"zip\": \"10001\"\n" +
                "  },\n" +
                "  \"phones\": [\n" +
                "    {\"type\": \"home\", \"number\": \"212-555-1234\"},\n" +
                "    {\"type\": \"work\", \"number\": \"646-555-4567\"}\n" +
                "  ],\n" +
                "  \"ssn\": \"123-45-6789\"\n" +
                "}";

        System.out.println("Original JSON:");
        System.out.println(json);
        System.out.println();

        // Example 1: Filter out sensitive keys
        System.out.println("=== Example 1: Filter Sensitive Keys ===");
        Set<String> sensitiveKeys = new HashSet<>();
        sensitiveKeys.add("password");
        sensitiveKeys.add("ssn");

        Document doc1 = new Document();
        doc1.parse(json);
        filterKeys(doc1, sensitiveKeys);

        System.out.println("After filtering password and ssn:");
        System.out.println(RapidJson.stringifyPretty(doc1));

        // Example 2: Keep only specific keys (whitelist)
        System.out.println("\n=== Example 2: Whitelist Keys ===");
        Set<String> allowedKeys = new HashSet<>();
        allowedKeys.add("name");
        allowedKeys.add("email");
        allowedKeys.add("address");

        Document doc2 = new Document();
        doc2.parse(json);
        whitelistKeys(doc2, allowedKeys);

        System.out.println("After keeping only name, email, address:");
        System.out.println(RapidJson.stringifyPretty(doc2));

        // Example 3: Rename keys
        System.out.println("\n=== Example 3: Rename Keys ===");
        Document doc3 = new Document();
        doc3.parse(json);
        renameKey(doc3, "email", "emailAddress");
        renameKey(doc3, "ssn", "socialSecurityNumber");

        System.out.println("After renaming email and ssn:");
        System.out.println(RapidJson.stringifyPretty(doc3));
    }

    /**
     * Recursively filter out keys from a JSON value.
     *
     * @param value The value to filter
     * @param keysToRemove Set of keys to remove
     */
    private static void filterKeys(Value value, Set<String> keysToRemove) {
        if (value.isObject()) {
            // Create a list of keys to remove (to avoid ConcurrentModificationException)
            Set<String> toRemove = new HashSet<>();
            for (String key : value.getMemberNames()) {
                if (keysToRemove.contains(key)) {
                    toRemove.add(key);
                }
            }

            // Remove the keys
            for (String key : toRemove) {
                value.removeMember(key);
            }

            // Recursively filter nested objects and arrays
            for (String key : value.getMemberNames()) {
                filterKeys(value.get(key), keysToRemove);
            }
        } else if (value.isArray()) {
            for (int i = 0; i < value.getSize(); i++) {
                filterKeys(value.get(i), keysToRemove);
            }
        }
    }

    /**
     * Keep only specified keys (whitelist approach).
     *
     * @param value The value to filter
     * @param allowedKeys Set of keys to keep
     */
    private static void whitelistKeys(Value value, Set<String> allowedKeys) {
        if (value.isObject()) {
            // Create a list of keys to remove
            Set<String> toRemove = new HashSet<>();
            for (String key : value.getMemberNames()) {
                if (!allowedKeys.contains(key)) {
                    toRemove.add(key);
                }
            }

            // Remove the keys
            for (String key : toRemove) {
                value.removeMember(key);
            }

            // Recursively filter nested objects and arrays
            for (String key : value.getMemberNames()) {
                whitelistKeys(value.get(key), allowedKeys);
            }
        } else if (value.isArray()) {
            for (int i = 0; i < value.getSize(); i++) {
                whitelistKeys(value.get(i), allowedKeys);
            }
        }
    }

    /**
     * Rename a key in an object.
     *
     * @param value The object value
     * @param oldKey The old key name
     * @param newKey The new key name
     */
    private static void renameKey(Value value, String oldKey, String newKey) {
        if (value.isObject()) {
            if (value.hasMember(oldKey)) {
                Value keyValue = value.get(oldKey);
                value.removeMember(oldKey);
                value.set(newKey, keyValue);
            }

            // Recursively rename in nested objects and arrays
            for (String key : value.getMemberNames()) {
                renameKey(value.get(key), oldKey, newKey);
            }
        } else if (value.isArray()) {
            for (int i = 0; i < value.getSize(); i++) {
                renameKey(value.get(i), oldKey, newKey);
            }
        }
    }
}
