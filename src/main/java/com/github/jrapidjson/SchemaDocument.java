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

import java.util.*;

/**
 * JSON Schema document.
 * Represents a compiled JSON Schema that can be used for validation.
 * Corresponds to rapidjson::GenericSchemaDocument in the C++ version.
 */
public class SchemaDocument {

    private final Value schemaValue;
    private SchemaDraft draft;
    private final Map<String, Schema> schemaMap;
    private Schema rootSchema;
    private String uri;

    /**
     * Create a SchemaDocument from a JSON value
     */
    public SchemaDocument(Value schema) {
        this.schemaValue = schema;
        this.schemaMap = new HashMap<>();
        this.draft = SchemaDraft.DRAFT_07;
        this.uri = "";

        detectDraft(schema);
        compile(schema);
    }

    /**
     * Create a SchemaDocument from a JSON string
     */
    public SchemaDocument(String jsonSchema) {
        Document doc = new Document();
        doc.parse(jsonSchema);
        if (doc.hasParseError()) {
            throw new IllegalArgumentException("Invalid JSON schema: " + doc.getErrorMessage());
        }
        this.schemaValue = doc;
        this.schemaMap = new HashMap<>();
        this.draft = SchemaDraft.DRAFT_07;
        this.uri = "";

        detectDraft(doc);
        compile(doc);
    }

    /**
     * Detect schema draft version from $schema keyword
     */
    private void detectDraft(Value schema) {
        if (!schema.isObject()) {
            return;
        }

        Value schemaKeyword = schema.get("$schema");
        if (!schemaKeyword.isString()) {
            return;
        }

        String schemaUri = schemaKeyword.getString();
        if (schemaUri.contains("draft/2020-12")) {
            draft = SchemaDraft.DRAFT_2020_12;
        } else if (schemaUri.contains("draft/2019-09")) {
            draft = SchemaDraft.DRAFT_2019_09;
        } else if (schemaUri.contains("draft-07")) {
            draft = SchemaDraft.DRAFT_07;
        } else if (schemaUri.contains("draft-06")) {
            draft = SchemaDraft.DRAFT_06;
        } else if (schemaUri.contains("draft-05")) {
            draft = SchemaDraft.DRAFT_05;
        } else if (schemaUri.contains("draft-04")) {
            draft = SchemaDraft.DRAFT_04;
        } else if (schemaUri.contains("draft-03")) {
            draft = SchemaDraft.DRAFT_03;
        }
    }

    /**
     * Compile the schema for validation
     */
    private void compile(Value schema) {
        rootSchema = compileSchema(schema, "#");
    }

    /**
     * Recursively compile schema nodes
     */
    private Schema compileSchema(Value schema, String pointer) {
        if (!schema.isObject()) {
            // Boolean schemas
            if (schema.isBool()) {
                return new BooleanSchema(schema.getBool(), pointer);
            }
            throw new IllegalArgumentException("Schema must be an object or boolean");
        }

        ObjectSchema objSchema = new ObjectSchema(pointer);
        schemaMap.put(pointer, objSchema);

        // Compile definitions first (for $ref support)
        Value definitionsValue = schema.get("definitions");
        if (definitionsValue.isObject()) {
            for (String defName : definitionsValue.getMemberNames()) {
                Value defSchema = definitionsValue.get(defName);
                String defPointer = pointer + "/definitions/" + defName;
                compileSchema(defSchema, defPointer);
            }
        }

        // Compile type
        Value typeValue = schema.get("type");
        if (!typeValue.isNull()) {
            objSchema.type = compileType(typeValue);
        }

        // Compile enum
        Value enumValue = schema.get("enum");
        if (enumValue.isArray()) {
            objSchema.enumValues = new ArrayList<>();
            for (Value v : enumValue) {
                objSchema.enumValues.add(v);
            }
        }

        // Compile const
        Value constValue = schema.get("const");
        if (!constValue.isNull()) {
            objSchema.constValue = constValue;
        }

        // Number constraints
        compileNumberConstraints(schema, objSchema);

        // String constraints
        compileStringConstraints(schema, objSchema);

        // Array constraints
        compileArrayConstraints(schema, objSchema, pointer);

        // Object constraints
        compileObjectConstraints(schema, objSchema, pointer);

        // Combination schemas
        compileCombinationSchemas(schema, objSchema, pointer);

        // Not schema
        Value notValue = schema.get("not");
        if (!notValue.isNull()) {
            objSchema.notSchema = compileSchema(notValue, pointer + "/not");
        }

        // If-Then-Else (draft-07+)
        compileConditionalSchemas(schema, objSchema, pointer);

        // Reference
        Value refValue = schema.get("$ref");
        if (!refValue.isNull() && refValue.isString()) {
            objSchema.ref = refValue.getString();
        }

        return objSchema;
    }

    private Set<String> compileType(Value typeValue) {
        Set<String> types = new HashSet<>();
        if (typeValue.isString()) {
            types.add(typeValue.getString());
        } else if (typeValue.isArray()) {
            for (Value v : typeValue) {
                if (v.isString()) {
                    types.add(v.getString());
                }
            }
        }
        return types;
    }

    private void compileNumberConstraints(Value schema, ObjectSchema objSchema) {
        Value multipleOf = schema.get("multipleOf");
        if (multipleOf.isNumber()) {
            objSchema.multipleOf = multipleOf.getDouble();
        }

        Value maximum = schema.get("maximum");
        if (maximum.isNumber()) {
            objSchema.maximum = maximum.getDouble();
            objSchema.hasMaximum = true;
        }

        Value exclusiveMaximum = schema.get("exclusiveMaximum");
        if (exclusiveMaximum.isNumber()) {
            objSchema.exclusiveMaximum = exclusiveMaximum.getDouble();
            objSchema.hasExclusiveMaximum = true;
        } else if (exclusiveMaximum.isBool() && exclusiveMaximum.getBool()) {
            objSchema.hasExclusiveMaximum = true;
        }

        Value minimum = schema.get("minimum");
        if (minimum.isNumber()) {
            objSchema.minimum = minimum.getDouble();
            objSchema.hasMinimum = true;
        }

        Value exclusiveMinimum = schema.get("exclusiveMinimum");
        if (exclusiveMinimum.isNumber()) {
            objSchema.exclusiveMinimum = exclusiveMinimum.getDouble();
            objSchema.hasExclusiveMinimum = true;
        } else if (exclusiveMinimum.isBool() && exclusiveMinimum.getBool()) {
            objSchema.hasExclusiveMinimum = true;
        }
    }

    private void compileStringConstraints(Value schema, ObjectSchema objSchema) {
        Value maxLength = schema.get("maxLength");
        if (maxLength.isNumber()) {
            objSchema.maxLength = (int) maxLength.getInt64();
            objSchema.hasMaxLength = true;
        }

        Value minLength = schema.get("minLength");
        if (minLength.isNumber()) {
            objSchema.minLength = (int) minLength.getInt64();
            objSchema.hasMinLength = true;
        }

        Value pattern = schema.get("pattern");
        if (pattern.isString()) {
            objSchema.pattern = pattern.getString();
            try {
                objSchema.patternRegex = java.util.regex.Pattern.compile(objSchema.pattern);
            } catch (Exception e) {
                // Invalid pattern
            }
        }

        Value format = schema.get("format");
        if (format.isString()) {
            objSchema.format = format.getString();
        }
    }

    private void compileArrayConstraints(Value schema, ObjectSchema objSchema, String pointer) {
        Value maxItems = schema.get("maxItems");
        if (maxItems.isNumber()) {
            objSchema.maxItems = (int) maxItems.getInt64();
            objSchema.hasMaxItems = true;
        }

        Value minItems = schema.get("minItems");
        if (minItems.isNumber()) {
            objSchema.minItems = (int) minItems.getInt64();
            objSchema.hasMinItems = true;
        }

        Value uniqueItems = schema.get("uniqueItems");
        if (uniqueItems.isBool()) {
            objSchema.uniqueItems = uniqueItems.getBool();
        }

        Value items = schema.get("items");
        if (!items.isNull()) {
            if (items.isObject() || items.isBool()) {
                objSchema.itemsSchema = compileSchema(items, pointer + "/items");
            } else if (items.isArray()) {
                objSchema.itemsArray = new ArrayList<>();
                for (int i = 0; i < items.getSize(); i++) {
                    objSchema.itemsArray.add(compileSchema(items.get(i), pointer + "/items/" + i));
                }
            }
        }

        Value additionalItems = schema.get("additionalItems");
        if (!additionalItems.isNull()) {
            objSchema.additionalItemsSchema = compileSchema(additionalItems, pointer + "/additionalItems");
        }
    }

    private void compileObjectConstraints(Value schema, ObjectSchema objSchema, String pointer) {
        Value maxProperties = schema.get("maxProperties");
        if (maxProperties.isNumber()) {
            objSchema.maxProperties = (int) maxProperties.getInt64();
            objSchema.hasMaxProperties = true;
        }

        Value minProperties = schema.get("minProperties");
        if (minProperties.isNumber()) {
            objSchema.minProperties = (int) minProperties.getInt64();
            objSchema.hasMinProperties = true;
        }

        Value required = schema.get("required");
        if (required.isArray()) {
            objSchema.required = new HashSet<>();
            for (Value v : required) {
                if (v.isString()) {
                    objSchema.required.add(v.getString());
                }
            }
        }

        Value properties = schema.get("properties");
        if (properties.isObject()) {
            objSchema.properties = new HashMap<>();
            for (String key : properties.getMemberNames()) {
                objSchema.properties.put(key, compileSchema(properties.get(key), pointer + "/properties/" + key));
            }
        }

        Value patternProperties = schema.get("patternProperties");
        if (patternProperties.isObject()) {
            objSchema.patternProperties = new HashMap<>();
            for (String key : patternProperties.getMemberNames()) {
                try {
                    java.util.regex.Pattern p = java.util.regex.Pattern.compile(key);
                    objSchema.patternProperties.put(p, compileSchema(patternProperties.get(key), pointer + "/patternProperties/" + key));
                } catch (Exception e) {
                    // Invalid pattern
                }
            }
        }

        Value additionalProperties = schema.get("additionalProperties");
        if (!additionalProperties.isNull()) {
            objSchema.additionalPropertiesSchema = compileSchema(additionalProperties, pointer + "/additionalProperties");
        }

        Value dependencies = schema.get("dependencies");
        if (dependencies.isObject()) {
            objSchema.dependencies = new HashMap<>();
            for (String key : dependencies.getMemberNames()) {
                Value depValue = dependencies.get(key);
                if (depValue.isArray()) {
                    Set<String> depProps = new HashSet<>();
                    for (Value v : depValue) {
                        if (v.isString()) {
                            depProps.add(v.getString());
                        }
                    }
                    objSchema.dependencies.put(key, depProps);
                } else {
                    objSchema.dependencySchemas.put(key, compileSchema(depValue, pointer + "/dependencies/" + key));
                }
            }
        }
    }

    private void compileCombinationSchemas(Value schema, ObjectSchema objSchema, String pointer) {
        Value allOf = schema.get("allOf");
        if (allOf.isArray()) {
            objSchema.allOf = new ArrayList<>();
            for (int i = 0; i < allOf.getSize(); i++) {
                objSchema.allOf.add(compileSchema(allOf.get(i), pointer + "/allOf/" + i));
            }
        }

        Value anyOf = schema.get("anyOf");
        if (anyOf.isArray()) {
            objSchema.anyOf = new ArrayList<>();
            for (int i = 0; i < anyOf.getSize(); i++) {
                objSchema.anyOf.add(compileSchema(anyOf.get(i), pointer + "/anyOf/" + i));
            }
        }

        Value oneOf = schema.get("oneOf");
        if (oneOf.isArray()) {
            objSchema.oneOf = new ArrayList<>();
            for (int i = 0; i < oneOf.getSize(); i++) {
                objSchema.oneOf.add(compileSchema(oneOf.get(i), pointer + "/oneOf/" + i));
            }
        }
    }

    private void compileConditionalSchemas(Value schema, ObjectSchema objSchema, String pointer) {
        Value ifSchema = schema.get("if");
        if (!ifSchema.isNull()) {
            objSchema.ifSchema = compileSchema(ifSchema, pointer + "/if");
        }

        Value thenSchema = schema.get("then");
        if (!thenSchema.isNull()) {
            objSchema.thenSchema = compileSchema(thenSchema, pointer + "/then");
        }

        Value elseSchema = schema.get("else");
        if (!elseSchema.isNull()) {
            objSchema.elseSchema = compileSchema(elseSchema, pointer + "/else");
        }
    }

    /**
     * Get the root schema
     */
    public Schema getRootSchema() {
        return rootSchema;
    }

    /**
     * Get schema by pointer
     */
    public Schema getSchema(String pointer) {
        return schemaMap.get(pointer);
    }

    /**
     * Get schema draft version
     */
    public SchemaDraft getDraft() {
        return draft;
    }

    /**
     * Get schema URI
     */
    public String getUri() {
        return uri;
    }

    // ==================== Schema interfaces and classes ====================

    /**
     * Base interface for all schema types
     */
    public interface Schema {
        String getPointer();
        boolean validate(Value value, SchemaValidator validator);
    }

    /**
     * Boolean schema (true = accepts everything, false = rejects everything)
     */
    public static class BooleanSchema implements Schema {
        private final boolean value;
        private final String pointer;

        public BooleanSchema(boolean value, String pointer) {
            this.value = value;
            this.pointer = pointer;
        }

        public boolean getValue() {
            return value;
        }

        @Override
        public String getPointer() {
            return pointer;
        }

        @Override
        public boolean validate(Value value, SchemaValidator validator) {
            return this.value;
        }
    }

    /**
     * Object schema with all validation constraints
     */
    public static class ObjectSchema implements Schema {
        private final String pointer;

        // Type constraint
        public Set<String> type;

        // Enum constraint
        public List<Value> enumValues;

        // Const constraint
        public Value constValue;

        // Number constraints
        public double multipleOf;
        public double maximum;
        public boolean hasMaximum;
        public double exclusiveMaximum;
        public boolean hasExclusiveMaximum;
        public double minimum;
        public boolean hasMinimum;
        public double exclusiveMinimum;
        public boolean hasExclusiveMinimum;

        // String constraints
        public int maxLength;
        public boolean hasMaxLength;
        public int minLength;
        public boolean hasMinLength;
        public String pattern;
        public java.util.regex.Pattern patternRegex;
        public String format;

        // Array constraints
        public int maxItems;
        public boolean hasMaxItems;
        public int minItems;
        public boolean hasMinItems;
        public boolean uniqueItems;
        public Schema itemsSchema;
        public List<Schema> itemsArray;
        public Schema additionalItemsSchema;

        // Object constraints
        public int maxProperties;
        public boolean hasMaxProperties;
        public int minProperties;
        public boolean hasMinProperties;
        public Set<String> required;
        public Map<String, Schema> properties;
        public Map<java.util.regex.Pattern, Schema> patternProperties;
        public Schema additionalPropertiesSchema;
        public Map<String, Set<String>> dependencies;
        public Map<String, Schema> dependencySchemas = new HashMap<>();

        // Combination schemas
        public List<Schema> allOf;
        public List<Schema> anyOf;
        public List<Schema> oneOf;
        public Schema notSchema;

        // Conditional schemas
        public Schema ifSchema;
        public Schema thenSchema;
        public Schema elseSchema;

        // Reference
        public String ref;

        public ObjectSchema(String pointer) {
            this.pointer = pointer;
        }

        @Override
        public String getPointer() {
            return pointer;
        }

        @Override
        public boolean validate(Value value, SchemaValidator validator) {
            return validator.validateObjectSchema(this, value);
        }
    }
}
