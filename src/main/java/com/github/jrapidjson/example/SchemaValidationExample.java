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
import com.github.jrapidjson.SchemaDocument;
import com.github.jrapidjson.SchemaValidator;
import com.github.jrapidjson.Value;
import com.github.jrapidjson.RapidJson;

/**
 * SchemaValidation example - demonstrates JSON Schema validation.
 *
 * <p>This example shows how to validate JSON documents against JSON Schemas
 * using the SchemaDocument and SchemaValidator classes.</p>
 */
public class SchemaValidationExample {
    public static void main(String[] args) {
        // Example 1: Basic type validation
        System.out.println("=== Example 1: Basic Type Validation ===");
        basicTypeValidation();

        // Example 2: Object schema with required properties
        System.out.println("\n=== Example 2: Object Schema ===");
        objectSchemaValidation();

        // Example 3: Array validation
        System.out.println("\n=== Example 3: Array Validation ===");
        arrayValidation();

        // Example 4: String constraints
        System.out.println("\n=== Example 4: String Constraints ===");
        stringConstraints();

        // Example 5: Number constraints
        System.out.println("\n=== Example 5: Number Constraints ===");
        numberConstraints();

        // Example 6: Combination schemas (allOf, anyOf, oneOf)
        System.out.println("\n=== Example 6: Combination Schemas ===");
        combinationSchemas();

        // Example 7: Complex nested schema
        System.out.println("\n=== Example 7: Complex Nested Schema ===");
        complexNestedSchema();
    }

    private static void basicTypeValidation() {
        // Schema that validates strings
        String schemaJson = "{\"type\": \"string\"}";
        SchemaDocument schema = new SchemaDocument(schemaJson);

        // Valid: string
        Document validDoc = new Document();
        validDoc.parse("\"hello\"");
        SchemaValidator validator = new SchemaValidator(schema);
        boolean valid = validator.validate(validDoc);
        System.out.println("\"hello\" is valid: " + valid);

        // Invalid: number
        Document invalidDoc = new Document();
        invalidDoc.parse("123");
        validator.reset();
        valid = validator.validate(invalidDoc);
        System.out.println("123 is valid: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }
    }

    private static void objectSchemaValidation() {
        // Schema with required properties
        String schemaJson = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": {\"type\": \"string\"},\n" +
                "    \"age\": {\"type\": \"integer\", \"minimum\": 0}\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}";
        SchemaDocument schema = new SchemaDocument(schemaJson);

        // Valid document
        String validJson = "{\"name\": \"John\", \"age\": 30}";
        Document validDoc = new Document();
        validDoc.parse(validJson);
        SchemaValidator validator = new SchemaValidator(schema);
        boolean valid = validator.validate(validDoc);
        System.out.println("Valid document: " + valid);

        // Invalid: missing required field
        String invalidJson = "{\"age\": 30}";
        Document invalidDoc = new Document();
        invalidDoc.parse(invalidJson);
        validator.reset();
        valid = validator.validate(invalidDoc);
        System.out.println("Missing required field: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }

        // Invalid: wrong type
        String invalidJson2 = "{\"name\": \"John\", \"age\": -5}";
        Document invalidDoc2 = new Document();
        invalidDoc2.parse(invalidJson2);
        validator.reset();
        valid = validator.validate(invalidDoc2);
        System.out.println("Negative age: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }
    }

    private static void arrayValidation() {
        // Schema for array of numbers
        String schemaJson = "{\n" +
                "  \"type\": \"array\",\n" +
                "  \"items\": {\"type\": \"number\"},\n" +
                "  \"minItems\": 1,\n" +
                "  \"maxItems\": 5\n" +
                "}";
        SchemaDocument schema = new SchemaDocument(schemaJson);

        // Valid array
        String validJson = "[1, 2, 3, 4, 5]";
        Document validDoc = new Document();
        validDoc.parse(validJson);
        SchemaValidator validator = new SchemaValidator(schema);
        boolean valid = validator.validate(validDoc);
        System.out.println("[1,2,3,4,5] is valid: " + valid);

        // Invalid: too many items
        String invalidJson = "[1, 2, 3, 4, 5, 6]";
        Document invalidDoc = new Document();
        invalidDoc.parse(invalidJson);
        validator.reset();
        valid = validator.validate(invalidDoc);
        System.out.println("[1,2,3,4,5,6] is valid: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }

        // Invalid: wrong item type
        String invalidJson2 = "[1, \"two\", 3]";
        Document invalidDoc2 = new Document();
        invalidDoc2.parse(invalidJson2);
        validator.reset();
        valid = validator.validate(invalidDoc2);
        System.out.println("[1,\"two\",3] is valid: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }
    }

    private static void stringConstraints() {
        // Schema with string constraints
        String schemaJson = "{\n" +
                "  \"type\": \"string\",\n" +
                "  \"minLength\": 3,\n" +
                "  \"maxLength\": 10,\n" +
                "  \"pattern\": \"^[a-zA-Z]+$\"\n" +
                "}";
        SchemaDocument schema = new SchemaDocument(schemaJson);

        // Valid string
        Document validDoc = new Document();
        validDoc.parse("\"Hello\"");
        SchemaValidator validator = new SchemaValidator(schema);
        boolean valid = validator.validate(validDoc);
        System.out.println("\"Hello\" is valid: " + valid);

        // Invalid: too short
        Document invalidDoc = new Document();
        invalidDoc.parse("\"Hi\"");
        validator.reset();
        valid = validator.validate(invalidDoc);
        System.out.println("\"Hi\" is valid: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }

        // Invalid: contains numbers
        Document invalidDoc2 = new Document();
        invalidDoc2.parse("\"Hello123\"");
        validator.reset();
        valid = validator.validate(invalidDoc2);
        System.out.println("\"Hello123\" is valid: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }
    }

    private static void numberConstraints() {
        // Schema with number constraints
        String schemaJson = "{\n" +
                "  \"type\": \"number\",\n" +
                "  \"minimum\": 0,\n" +
                "  \"maximum\": 100,\n" +
                "  \"multipleOf\": 5\n" +
                "}";
        SchemaDocument schema = new SchemaDocument(schemaJson);

        // Valid number
        Document validDoc = new Document();
        validDoc.parse("50");
        SchemaValidator validator = new SchemaValidator(schema);
        boolean valid = validator.validate(validDoc);
        System.out.println("50 is valid: " + valid);

        // Invalid: not multiple of 5
        Document invalidDoc = new Document();
        invalidDoc.parse("52");
        validator.reset();
        valid = validator.validate(invalidDoc);
        System.out.println("52 is valid: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }

        // Invalid: out of range
        Document invalidDoc2 = new Document();
        invalidDoc2.parse("150");
        validator.reset();
        valid = validator.validate(invalidDoc2);
        System.out.println("150 is valid: " + valid);
        if (!valid) {
            System.out.println("  Error: " + validator.getError().getMessage());
        }
    }

    private static void combinationSchemas() {
        // allOf example
        System.out.println("--- allOf ---");
        String allOfSchema = "{\n" +
                "  \"allOf\": [\n" +
                "    {\"type\": \"object\"},\n" +
                "    {\"required\": [\"name\"]}\n" +
                "  ]\n" +
                "}";
        SchemaDocument schema1 = new SchemaDocument(allOfSchema);
        Document doc1 = new Document();
        doc1.parse("{\"name\": \"John\"}");
        SchemaValidator validator1 = new SchemaValidator(schema1);
        System.out.println("{\"name\":\"John\"} matches allOf: " + validator1.validate(doc1));

        // anyOf example
        System.out.println("\n--- anyOf ---");
        String anyOfSchema = "{\n" +
                "  \"anyOf\": [\n" +
                "    {\"type\": \"string\", \"minLength\": 5},\n" +
                "    {\"type\": \"number\", \"minimum\": 0}\n" +
                "  ]\n" +
                "}";
        SchemaDocument schema2 = new SchemaDocument(anyOfSchema);
        SchemaValidator validator2 = new SchemaValidator(schema2);

        Document doc2a = new Document();
        doc2a.parse("\"hello\"");
        System.out.println("\"hello\" matches anyOf: " + validator2.validate(doc2a));

        validator2.reset();
        Document doc2b = new Document();
        doc2b.parse("42");
        System.out.println("42 matches anyOf: " + validator2.validate(doc2b));

        // oneOf example
        System.out.println("\n--- oneOf ---");
        String oneOfSchema = "{\n" +
                "  \"oneOf\": [\n" +
                "    {\"type\": \"string\"},\n" +
                "    {\"type\": \"number\"}\n" +
                "  ]\n" +
                "}";
        SchemaDocument schema3 = new SchemaDocument(oneOfSchema);
        SchemaValidator validator3 = new SchemaValidator(schema3);

        Document doc3 = new Document();
        doc3.parse("\"test\"");
        System.out.println("\"test\" matches oneOf: " + validator3.validate(doc3));
    }

    private static void complexNestedSchema() {
        // Complex person schema
        String schemaJson = "{\n" +
                "  \"$schema\": \"http://json-schema.org/draft-07/schema#\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": {\n" +
                "      \"type\": \"string\",\n" +
                "      \"minLength\": 1\n" +
                "    },\n" +
                "    \"email\": {\n" +
                "      \"type\": \"string\",\n" +
                "      \"format\": \"email\"\n" +
                "    },\n" +
                "    \"age\": {\n" +
                "      \"type\": \"integer\",\n" +
                "      \"minimum\": 0,\n" +
                "      \"maximum\": 150\n" +
                "    },\n" +
                "    \"address\": {\n" +
                "      \"type\": \"object\",\n" +
                "      \"properties\": {\n" +
                "        \"street\": {\"type\": \"string\"},\n" +
                "        \"city\": {\"type\": \"string\"},\n" +
                "        \"zipCode\": {\"type\": \"string\", \"pattern\": \"^\\\\d{5}$\"}\n" +
                "      },\n" +
                "      \"required\": [\"street\", \"city\"]\n" +
                "    },\n" +
                "    \"hobbies\": {\n" +
                "      \"type\": \"array\",\n" +
                "      \"items\": {\"type\": \"string\"},\n" +
                "      \"uniqueItems\": true\n" +
                "    }\n" +
                "  },\n" +
                "  \"required\": [\"name\", \"email\"]\n" +
                "}";
        SchemaDocument schema = new SchemaDocument(schemaJson);

        System.out.println("Schema:\n" + schemaJson);
        System.out.println("\nDraft version: " + schema.getDraft());

        // Valid document
        String validJson = "{\n" +
                "  \"name\": \"John Doe\",\n" +
                "  \"email\": \"john@example.com\",\n" +
                "  \"age\": 30,\n" +
                "  \"address\": {\n" +
                "    \"street\": \"123 Main St\",\n" +
                "    \"city\": \"New York\",\n" +
                "    \"zipCode\": \"10001\"\n" +
                "  },\n" +
                "  \"hobbies\": [\"reading\", \"coding\"]\n" +
                "}";
        Document validDoc = new Document();
        validDoc.parse(validJson);
        SchemaValidator validator = new SchemaValidator(schema);
        boolean valid = validator.validate(validDoc);
        System.out.println("\nValid document result: " + valid);

        // Invalid: missing required field
        String invalidJson = "{\n" +
                "  \"name\": \"John Doe\",\n" +
                "  \"age\": 30\n" +
                "}";
        Document invalidDoc = new Document();
        invalidDoc.parse(invalidJson);
        validator.reset();
        valid = validator.validate(invalidDoc);
        System.out.println("\nMissing email result: " + valid);
        if (!valid) {
            for (SchemaValidator.ValidationError error : validator.getErrors()) {
                System.out.println("  Error: " + error.getMessage());
            }
        }

        // Invalid: duplicate hobbies
        String invalidJson2 = "{\n" +
                "  \"name\": \"John Doe\",\n" +
                "  \"email\": \"john@example.com\",\n" +
                "  \"hobbies\": [\"reading\", \"reading\"]\n" +
                "}";
        Document invalidDoc2 = new Document();
        invalidDoc2.parse(invalidJson2);
        validator.reset();
        valid = validator.validate(invalidDoc2);
        System.out.println("\nDuplicate hobbies result: " + valid);
        if (!valid) {
            for (SchemaValidator.ValidationError error : validator.getErrors()) {
                System.out.println("  Error: " + error.getMessage());
            }
        }
    }
}
