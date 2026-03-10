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

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for JSON Schema validation.
 * Based on RapidJSON's schematest.cpp
 */
public class SchemaValidatorTest {

    // ==================== Type Validation ====================

    @Test
    public void testTypeNull() {
        String schema = "{\"type\":\"null\"}";
        SchemaDocument sd = new SchemaDocument(schema);

        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("null");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("\"not null\"");
        assertFalse(validator.validate(invalid));
    }


    @Test
    public void testTypeBoolean() {
        String schema = "{\"type\":\"boolean\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid1 = new Document();
        valid1.parse("true");
        assertTrue(validator.validate(valid1));

        Document valid2 = new Document();
        valid2.parse("false");
        assertTrue(validator.validate(valid2));

        Document invalid = new Document();
        invalid.parse("\"true\"");
        assertFalse(validator.validate(invalid));
    }


    @Test
    public void testTypeInteger() {
        String schema = "{\"type\":\"integer\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("42");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("3.14");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testTypeNumber() {
        String schema = "{\"type\":\"number\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid1 = new Document();
        valid1.parse("42");
        assertTrue(validator.validate(valid1));

        Document valid2 = new Document();
        valid2.parse("3.14");
        assertTrue(validator.validate(valid2));
    }

    @Test
    public void testTypeString() {
        String schema = "{\"type\":\"string\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("\"hello\"");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("42");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testTypeArray() {
        String schema = "{\"type\":\"array\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("[1, 2, 3]");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("{\"a\":1}");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testTypeObject() {
        String schema = "{\"type\":\"object\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"a\":1}");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("[1, 2, 3]");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testTypeMultiple() {
        String schema = "{\"type\":[\"string\",\"number\"]}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid1 = new Document();
        valid1.parse("\"hello\"");
        assertTrue(validator.validate(valid1));

        Document valid2 = new Document();
        valid2.parse("42");
        assertTrue(validator.validate(valid2));

        Document invalid = new Document();
        invalid.parse("true");
        assertFalse(validator.validate(invalid));
    }

    // ==================== String Validation ====================

    @Test
    public void testMinLength() {
        String schema = "{\"type\":\"string\",\"minLength\":3}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("\"hello\"");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("\"hi\"");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testMaxLength() {
        String schema = "{\"type\":\"string\",\"maxLength\":5}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("\"hello\"");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("\"hello world\"");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testPattern() {
        String schema = "{\"type\":\"string\",\"pattern\":\"^[a-z]+$\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("\"hello\"");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("\"Hello123\"");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testFormatEmail() {
        String schema = "{\"type\":\"string\",\"format\":\"email\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("\"test@example.com\"");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("\"not-an-email\"");
        assertFalse(validator.validate(invalid));
    }

    // ==================== Number Validation ====================

    @Test
    public void testMinimum() {
        String schema = "{\"type\":\"number\",\"minimum\":0}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("5");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("-1");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testMaximum() {
        String schema = "{\"type\":\"number\",\"maximum\":100}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("50");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("150");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testExclusiveMinimum() {
        String schema = "{\"type\":\"number\",\"exclusiveMinimum\":0}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("1");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("0");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testExclusiveMaximum() {
        String schema = "{\"type\":\"number\",\"exclusiveMaximum\":100}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("99");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("100");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testMultipleOf() {
        String schema = "{\"type\":\"number\",\"multipleOf\":10}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("50");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("55");
        assertFalse(validator.validate(invalid));
    }

    // ==================== Array Validation ====================

    @Test
    public void testMinItems() {
        String schema = "{\"type\":\"array\",\"minItems\":2}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("[1, 2, 3]");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("[1]");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testMaxItems() {
        String schema = "{\"type\":\"array\",\"maxItems\":3}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("[1, 2]");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("[1, 2, 3, 4]");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testUniqueItems() {
        String schema = "{\"type\":\"array\",\"uniqueItems\":true}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("[1, 2, 3]");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("[1, 2, 1]");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testItemsSchema() {
        String schema = "{\"type\":\"array\",\"items\":{\"type\":\"number\"}}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("[1, 2, 3]");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("[1, \"two\", 3]");
        assertFalse(validator.validate(invalid));
    }

    // ==================== Object Validation ====================

    @Test
    public void testRequired() {
        String schema = "{\"type\":\"object\",\"required\":[\"name\",\"age\"]}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"name\":\"John\",\"age\":30}");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("{\"name\":\"John\"}");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testMinProperties() {
        String schema = "{\"type\":\"object\",\"minProperties\":2}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"a\":1,\"b\":2}");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("{\"a\":1}");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testMaxProperties() {
        String schema = "{\"type\":\"object\",\"maxProperties\":2}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"a\":1,\"b\":2}");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("{\"a\":1,\"b\":2,\"c\":3}");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testProperties() {
        String schema = "{\"type\":\"object\",\"properties\":{\"name\":{\"type\":\"string\"},\"age\":{\"type\":\"number\"}}}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"name\":\"John\",\"age\":30}");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("{\"name\":123,\"age\":30}");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testAdditionalPropertiesFalse() {
        String schema = "{\"type\":\"object\",\"properties\":{\"name\":{}},\"additionalProperties\":false}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"name\":\"John\"}");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("{\"name\":\"John\",\"extra\":1}");
        assertFalse(validator.validate(invalid));
    }

    // ==================== Enum Validation ====================

    @Test
    public void testEnum() {
        String schema = "{\"enum\":[\"red\",\"green\",\"blue\"]}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("\"red\"");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("\"yellow\"");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testEnumNumbers() {
        String schema = "{\"enum\":[1,2,3]}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("2");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("4");
        assertFalse(validator.validate(invalid));
    }

    // ==================== Const Validation ====================

    @Test
    public void testConst() {
        String schema = "{\"const\":\"hello\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("\"hello\"");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("\"world\"");
        assertFalse(validator.validate(invalid));
    }

    // ==================== Combination Schemas ====================

    @Test
    public void testAllOf() {
        String schema = "{\"allOf\":[{\"type\":\"object\"},{\"required\":[\"name\"]}]}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"name\":\"John\"}");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("{}");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testAnyOf() {
        String schema = "{\"anyOf\":[{\"type\":\"string\"},{\"type\":\"number\"}]}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid1 = new Document();
        valid1.parse("\"hello\"");
        assertTrue(validator.validate(valid1));

        Document valid2 = new Document();
        valid2.parse("42");
        assertTrue(validator.validate(valid2));

        Document invalid = new Document();
        invalid.parse("true");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testOneOf() {
        String schema = "{\"oneOf\":[{\"type\":\"string\",\"minLength\":5},{\"type\":\"string\",\"maxLength\":3}]}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid1 = new Document();
        valid1.parse("\"hello world\"");
        assertTrue(validator.validate(valid1));

        Document valid2 = new Document();
        valid2.parse("\"hi\"");
        assertTrue(validator.validate(valid2));

        // Matches both schemas - should fail
        Document invalid = new Document();
        invalid.parse("\"test\"");
        assertFalse(validator.validate(invalid));
    }

    @Test
    public void testNot() {
        String schema = "{\"not\":{\"type\":\"string\"}}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("42");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("\"hello\"");
        assertFalse(validator.validate(invalid));
    }

    // ==================== Ref ====================

    @Test
    public void testRef() {
        String schema = "{\"definitions\":{\"address\":{\"type\":\"object\",\"properties\":{\"street\":{\"type\":\"string\"}}}},\"type\":\"object\",\"properties\":{\"address\":{\"$ref\":\"#/definitions/address\"}}}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"address\":{\"street\":\"123 Main St\"}}");
        assertTrue(validator.validate(valid));

        Document invalid = new Document();
        invalid.parse("{\"address\":{\"street\":123}}");
        assertFalse(validator.validate(invalid));
    }

    // ==================== Complex Schemas ====================

    @Test
    public void testComplexPersonSchema() {
        String schema = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"required\": [\"name\", \"age\"],\n" +
                "  \"properties\": {\n" +
                "    \"name\": {\"type\": \"string\", \"minLength\": 1},\n" +
                "    \"age\": {\"type\": \"integer\", \"minimum\": 0},\n" +
                "    \"email\": {\"type\": \"string\", \"format\": \"email\"}\n" +
                "  }\n" +
                "}";

        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document valid = new Document();
        valid.parse("{\"name\":\"John\",\"age\":30,\"email\":\"john@example.com\"}");
        assertTrue(validator.validate(valid));

        Document invalid1 = new Document();
        invalid1.parse("{\"name\":\"\",\"age\":30}");
        assertFalse(validator.validate(invalid1));

        Document invalid2 = new Document();
        invalid2.parse("{\"name\":\"John\",\"age\":-1}");
        assertFalse(validator.validate(invalid2));
    }

    // ==================== Error Handling ====================

    @Test
    public void testGetErrors() {
        String schema = "{\"type\":\"object\",\"required\":[\"name\",\"email\"]}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document doc = new Document();
        doc.parse("{\"name\":\"John\"}");
        assertFalse(validator.validate(doc));

        assertFalse(validator.getErrors().isEmpty());
        assertNotNull(validator.getError());
    }

    @Test
    public void testReset() {
        String schema = "{\"type\":\"string\"}";
        SchemaDocument sd = new SchemaDocument(schema);
        SchemaValidator validator = new SchemaValidator(sd);

        Document invalid = new Document();
        invalid.parse("123");
        assertFalse(validator.validate(invalid));
        assertFalse(validator.isValid());

        validator.reset();
        assertTrue(validator.isValid());
        assertTrue(validator.getErrors().isEmpty());
    }
}
