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
import java.util.regex.Pattern;

/**
 * JSON Schema validator.
 * Validates JSON values against a JSON Schema.
 * Corresponds to rapidjson::GenericSchemaValidator in the C++ version.
 */
public class SchemaValidator implements Handler {

    private final SchemaDocument schemaDocument;
    private SchemaDocument.Schema currentSchema;
    private final List<ValidationError> errors;
    private boolean valid;
    private int validateFlags;

    // Validation flags
    public static final int FLAG_NONE = 0;
    public static final int FLAG_CONTINUE_ON_ERROR = 1;
    public static final int FLAG_READ = 2;
    public static final int FLAG_WRITE = 4;

    // Stack for nested validation
    private final Deque<ValidationContext> contextStack;
    private ValidationContext currentContext;

    /**
     * Create a validator for the given schema
     */
    public SchemaValidator(SchemaDocument schemaDocument) {
        this.schemaDocument = schemaDocument;
        this.errors = new ArrayList<>();
        this.valid = true;
        this.validateFlags = FLAG_NONE;
        this.contextStack = new ArrayDeque<>();
        this.currentSchema = schemaDocument.getRootSchema();
    }

    /**
     * Validate a JSON value against the schema
     */
    public boolean validate(Value value) {
        reset();
        validateValue(value);
        return valid;
    }

    /**
     * Internal method to validate a value
     */
    private void validateValue(Value value) {
        if (currentSchema == null) {
            return;
        }

        if (currentSchema instanceof SchemaDocument.BooleanSchema) {
            valid = ((SchemaDocument.BooleanSchema) currentSchema).validate(value, this) && valid;
        } else if (currentSchema instanceof SchemaDocument.ObjectSchema) {
            valid = validateObjectSchema((SchemaDocument.ObjectSchema) currentSchema, value) && valid;
        }
    }

    /**
     * Reset the validator for a new validation
     */
    public boolean reset() {
        errors.clear();
        valid = true;
        contextStack.clear();
        currentSchema = schemaDocument.getRootSchema();
        currentContext = new ValidationContext();
        return true;
    }

    /**
     * Check if validation passed
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Get validation errors
     */
    public List<ValidationError> getErrors() {
        return errors;
    }

    /**
     * Get the first error
     */
    public ValidationError getError() {
        return errors.isEmpty() ? null : errors.get(0);
    }

    /**
     * Set validation flags
     */
    public void setValidateFlags(int flags) {
        this.validateFlags = flags;
    }

    /**
     * Get validation flags
     */
    public int getValidateFlags() {
        return validateFlags;
    }

    // ==================== Internal validation ====================

    private void addError(ValidateErrorCode code, String message, String pointer) {
        errors.add(new ValidationError(code, message, pointer));
        if ((validateFlags & FLAG_CONTINUE_ON_ERROR) == 0) {
            valid = false;
        }
    }

    private void pushContext(SchemaDocument.Schema schema) {
        contextStack.push(currentContext);
        currentContext = new ValidationContext();
        currentSchema = schema;
    }

    private void popContext() {
        if (!contextStack.isEmpty()) {
            currentContext = contextStack.pop();
        }
    }

    // ==================== Schema validation logic ====================

    boolean validateObjectSchema(SchemaDocument.ObjectSchema schema, Value value) {
        boolean result = true;

        // Handle reference
        if (schema.ref != null) {
            SchemaDocument.Schema refSchema = resolveRef(schema.ref);
            if (refSchema != null) {
                return refSchema.validate(value, this);
            }
        }

        // Validate type
        if (schema.type != null && !schema.type.isEmpty()) {
            if (!validateType(value, schema.type)) {
                addError(ValidateErrorCode.VALIDATE_ERROR_TYPE,
                        "Expected type: " + schema.type + ", got: " + getValueType(value),
                        schema.getPointer());
                result = false;
            }
        }

        // Validate enum
        if (schema.enumValues != null) {
            if (!validateEnum(value, schema.enumValues)) {
                addError(ValidateErrorCode.VALIDATE_ERROR_ENUM,
                        "Value is not one of the allowed enum values",
                        schema.getPointer());
                result = false;
            }
        }

        // Validate const
        if (schema.constValue != null) {
            if (!value.equals(schema.constValue)) {
                addError(ValidateErrorCode.VALIDATE_ERROR_ENUM,
                        "Value does not match const constraint",
                        schema.getPointer());
                result = false;
            }
        }

        // Type-specific validation
        if (value.isNumber()) {
            result = validateNumber(schema, value) && result;
        }
        if (value.isString()) {
            result = validateString(schema, value) && result;
        }
        if (value.isArray()) {
            result = validateArray(schema, value) && result;
        }
        if (value.isObject()) {
            result = validateObject(schema, value) && result;
        }

        // Combination schemas
        if (schema.allOf != null) {
            result = validateAllOf(schema, value) && result;
        }
        if (schema.anyOf != null) {
            result = validateAnyOf(schema, value) && result;
        }
        if (schema.oneOf != null) {
            result = validateOneOf(schema, value) && result;
        }
        if (schema.notSchema != null) {
            result = validateNot(schema, value) && result;
        }

        // Conditional schemas
        if (schema.ifSchema != null) {
            result = validateConditional(schema, value) && result;
        }

        return result;
    }

    private boolean validateType(Value value, Set<String> types) {
        String actualType = getValueType(value);
        if (types.contains(actualType)) {
            return true;
        }
        // Handle integer as number
        if (actualType.equals("integer") && types.contains("number")) {
            return true;
        }
        return false;
    }

    private String getValueType(Value value) {
        if (value.isNull()) return "null";
        if (value.isBool()) return "boolean";
        if (value.isString()) return "string";
        if (value.isArray()) return "array";
        if (value.isObject()) return "object";
        if (value.isNumber()) {
            if (value.isInt() || value.isInt64() || value.isUint() || value.isUint64()) {
                return "integer";
            }
            return "number";
        }
        return "unknown";
    }

    private boolean validateEnum(Value value, List<Value> enumValues) {
        for (Value enumValue : enumValues) {
            if (value.equals(enumValue)) {
                return true;
            }
        }
        return false;
    }

    private boolean validateNumber(SchemaDocument.ObjectSchema schema, Value value) {
        boolean result = true;
        double numValue = value.getDouble();

        // multipleOf
        if (schema.multipleOf > 0) {
            double remainder = numValue % schema.multipleOf;
            if (Math.abs(remainder) > 1e-10 && Math.abs(remainder - schema.multipleOf) > 1e-10) {
                addError(ValidateErrorCode.VALIDATE_ERROR_MULTIPLE_OF,
                        "Value " + numValue + " is not a multiple of " + schema.multipleOf,
                        schema.getPointer());
                result = false;
            }
        }

        // maximum
        if (schema.hasMaximum) {
            if (schema.hasExclusiveMaximum) {
                if (numValue >= schema.maximum) {
                    addError(ValidateErrorCode.VALIDATE_ERROR_EXCLUSIVE_MAXIMUM,
                            "Value " + numValue + " is greater than or equal to maximum " + schema.maximum,
                            schema.getPointer());
                    result = false;
                }
            } else {
                if (numValue > schema.maximum) {
                    addError(ValidateErrorCode.VALIDATE_ERROR_MAXIMUM,
                            "Value " + numValue + " is greater than maximum " + schema.maximum,
                            schema.getPointer());
                    result = false;
                }
            }
        }

        // exclusiveMaximum (draft-06+)
        if (schema.hasExclusiveMaximum && !schema.hasMaximum) {
            if (numValue >= schema.exclusiveMaximum) {
                addError(ValidateErrorCode.VALIDATE_ERROR_EXCLUSIVE_MAXIMUM,
                        "Value " + numValue + " is greater than or equal to exclusiveMaximum " + schema.exclusiveMaximum,
                        schema.getPointer());
                result = false;
            }
        }

        // minimum
        if (schema.hasMinimum) {
            if (schema.hasExclusiveMinimum) {
                if (numValue <= schema.minimum) {
                    addError(ValidateErrorCode.VALIDATE_ERROR_EXCLUSIVE_MINIMUM,
                            "Value " + numValue + " is less than or equal to minimum " + schema.minimum,
                            schema.getPointer());
                    result = false;
                }
            } else {
                if (numValue < schema.minimum) {
                    addError(ValidateErrorCode.VALIDATE_ERROR_MINIMUM,
                            "Value " + numValue + " is less than minimum " + schema.minimum,
                            schema.getPointer());
                    result = false;
                }
            }
        }

        // exclusiveMinimum (draft-06+)
        if (schema.hasExclusiveMinimum && !schema.hasMinimum) {
            if (numValue <= schema.exclusiveMinimum) {
                addError(ValidateErrorCode.VALIDATE_ERROR_EXCLUSIVE_MINIMUM,
                        "Value " + numValue + " is less than or equal to exclusiveMinimum " + schema.exclusiveMinimum,
                        schema.getPointer());
                result = false;
            }
        }

        return result;
    }

    private boolean validateString(SchemaDocument.ObjectSchema schema, Value value) {
        boolean result = true;
        String str = value.getString();
        int length = str != null ? str.length() : 0;

        // maxLength
        if (schema.hasMaxLength && length > schema.maxLength) {
            addError(ValidateErrorCode.VALIDATE_ERROR_MAX_LENGTH,
                    "String length " + length + " exceeds maxLength " + schema.maxLength,
                    schema.getPointer());
            result = false;
        }

        // minLength
        if (schema.hasMinLength && length < schema.minLength) {
            addError(ValidateErrorCode.VALIDATE_ERROR_MIN_LENGTH,
                    "String length " + length + " is less than minLength " + schema.minLength,
                    schema.getPointer());
            result = false;
        }

        // pattern
        if (schema.patternRegex != null) {
            if (!schema.patternRegex.matcher(str).find()) {
                addError(ValidateErrorCode.VALIDATE_ERROR_PATTERN,
                        "String does not match pattern: " + schema.pattern,
                        schema.getPointer());
                result = false;
            }
        }

        // format
        if (schema.format != null) {
            if (!validateFormat(str, schema.format)) {
                addError(ValidateErrorCode.VALIDATE_ERROR_PATTERN,
                        "String does not match format: " + schema.format,
                        schema.getPointer());
                result = false;
            }
        }

        return result;
    }

    private boolean validateFormat(String value, String format) {
        switch (format) {
            case "email":
                return value.matches("^[^@]+@[^@]+\\.[^@]+$");
            case "uri":
            case "url":
                return value.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*$");
            case "date":
                return value.matches("^\\d{4}-\\d{2}-\\d{2}$");
            case "time":
                return value.matches("^\\d{2}:\\d{2}:\\d{2}");
            case "date-time":
                return value.matches("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}");
            case "hostname":
                return value.matches("^[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(\\.[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$");
            case "ipv4":
                return value.matches("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$");
            case "ipv6":
                return value.matches("^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$");
            case "uuid":
                return value.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
            default:
                return true; // Unknown formats are accepted
        }
    }

    private boolean validateArray(SchemaDocument.ObjectSchema schema, Value value) {
        boolean result = true;
        int size = value.getSize();

        // maxItems
        if (schema.hasMaxItems && size > schema.maxItems) {
            addError(ValidateErrorCode.VALIDATE_ERROR_MAX_ITEMS,
                    "Array has " + size + " items, maxItems is " + schema.maxItems,
                    schema.getPointer());
            result = false;
        }

        // minItems
        if (schema.hasMinItems && size < schema.minItems) {
            addError(ValidateErrorCode.VALIDATE_ERROR_MIN_ITEMS,
                    "Array has " + size + " items, minItems is " + schema.minItems,
                    schema.getPointer());
            result = false;
        }

        // uniqueItems
        if (schema.uniqueItems) {
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < size; i++) {
                String serialized = RapidJson.stringify(value.get(i));
                if (seen.contains(serialized)) {
                    addError(ValidateErrorCode.VALIDATE_ERROR_UNIQUE_ITEMS,
                            "Array has duplicate items",
                            schema.getPointer());
                    result = false;
                    break;
                }
                seen.add(serialized);
            }
        }

        // items validation
        if (schema.itemsSchema != null) {
            for (int i = 0; i < size; i++) {
                if (!validateWithSchema(schema.itemsSchema, value.get(i))) {
                    result = false;
                }
            }
        } else if (schema.itemsArray != null) {
            for (int i = 0; i < size; i++) {
                if (i < schema.itemsArray.size()) {
                    if (!validateWithSchema(schema.itemsArray.get(i), value.get(i))) {
                        result = false;
                    }
                } else if (schema.additionalItemsSchema != null) {
                    if (!validateWithSchema(schema.additionalItemsSchema, value.get(i))) {
                        result = false;
                    }
                }
            }
        }

        return result;
    }

    private boolean validateObject(SchemaDocument.ObjectSchema schema, Value value) {
        boolean result = true;
        int size = value.getSize();
        Set<String> properties = value.getMemberNames();

        // maxProperties
        if (schema.hasMaxProperties && size > schema.maxProperties) {
            addError(ValidateErrorCode.VALIDATE_ERROR_MAX_PROPERTIES,
                    "Object has " + size + " properties, maxProperties is " + schema.maxProperties,
                    schema.getPointer());
            result = false;
        }

        // minProperties
        if (schema.hasMinProperties && size < schema.minProperties) {
            addError(ValidateErrorCode.VALIDATE_ERROR_MIN_PROPERTIES,
                    "Object has " + size + " properties, minProperties is " + schema.minProperties,
                    schema.getPointer());
            result = false;
        }

        // required
        if (schema.required != null) {
            for (String req : schema.required) {
                if (!value.hasMember(req)) {
                    addError(ValidateErrorCode.VALIDATE_ERROR_REQUIRED,
                            "Missing required property: " + req,
                            schema.getPointer());
                    result = false;
                }
            }
        }

        // Validate properties
        for (String prop : properties) {
            Value propValue = value.get(prop);
            boolean matched = false;

            // Check properties schema
            if (schema.properties != null && schema.properties.containsKey(prop)) {
                if (!validateWithSchema(schema.properties.get(prop), propValue)) {
                    result = false;
                }
                matched = true;
            }

            // Check patternProperties
            if (schema.patternProperties != null) {
                for (Map.Entry<Pattern, SchemaDocument.Schema> entry : schema.patternProperties.entrySet()) {
                    if (entry.getKey().matcher(prop).find()) {
                        if (!validateWithSchema(entry.getValue(), propValue)) {
                            result = false;
                        }
                        matched = true;
                    }
                }
            }

            // Check additionalProperties
            if (!matched && schema.additionalPropertiesSchema != null) {
                if (schema.additionalPropertiesSchema instanceof SchemaDocument.BooleanSchema) {
                    if (!((SchemaDocument.BooleanSchema) schema.additionalPropertiesSchema).getValue()) {
                        addError(ValidateErrorCode.VALIDATE_ERROR_ADDITIONAL_PROPERTIES,
                                "Additional property not allowed: " + prop,
                                schema.getPointer());
                        result = false;
                    }
                } else {
                    if (!validateWithSchema(schema.additionalPropertiesSchema, propValue)) {
                        result = false;
                    }
                }
            }

            // Check dependencies
            if (schema.dependencies != null && schema.dependencies.containsKey(prop)) {
                Set<String> deps = schema.dependencies.get(prop);
                for (String dep : deps) {
                    if (!value.hasMember(dep)) {
                        addError(ValidateErrorCode.VALIDATE_ERROR_REQUIRED,
                                "Property '" + prop + "' requires property '" + dep + "'",
                                schema.getPointer());
                        result = false;
                    }
                }
            }
        }

        return result;
    }

    private boolean validateAllOf(SchemaDocument.ObjectSchema schema, Value value) {
        for (SchemaDocument.Schema s : schema.allOf) {
            if (!validateWithSchema(s, value)) {
                addError(ValidateErrorCode.VALIDATE_ERROR_ALL_OF,
                        "Value does not match all schemas in allOf",
                        schema.getPointer());
                return false;
            }
        }
        return true;
    }

    private boolean validateAnyOf(SchemaDocument.ObjectSchema schema, Value value) {
        for (SchemaDocument.Schema s : schema.anyOf) {
            SchemaValidator subValidator = new SchemaValidator(schemaDocument);
            if (subValidator.validateWithSchema(s, value)) {
                return true;
            }
        }
        addError(ValidateErrorCode.VALIDATE_ERROR_ANY_OF,
                "Value does not match any schema in anyOf",
                schema.getPointer());
        return false;
    }

    private boolean validateOneOf(SchemaDocument.ObjectSchema schema, Value value) {
        int matchCount = 0;
        for (SchemaDocument.Schema s : schema.oneOf) {
            SchemaValidator subValidator = new SchemaValidator(schemaDocument);
            if (subValidator.validateWithSchema(s, value)) {
                matchCount++;
            }
        }
        if (matchCount == 1) {
            return true;
        }
        if (matchCount == 0) {
            addError(ValidateErrorCode.VALIDATE_ERROR_ONE_OF,
                    "Value does not match any schema in oneOf",
                    schema.getPointer());
        } else {
            addError(ValidateErrorCode.VALIDATE_ERROR_ONE_OF_MATCH,
                    "Value matches " + matchCount + " schemas in oneOf, should match exactly one",
                    schema.getPointer());
        }
        return false;
    }

    private boolean validateNot(SchemaDocument.ObjectSchema schema, Value value) {
        SchemaValidator subValidator = new SchemaValidator(schemaDocument);
        if (subValidator.validateWithSchema(schema.notSchema, value)) {
            addError(ValidateErrorCode.VALIDATE_ERROR_NOT,
                    "Value matches schema in 'not'",
                    schema.getPointer());
            return false;
        }
        return true;
    }

    private boolean validateConditional(SchemaDocument.ObjectSchema schema, Value value) {
        SchemaValidator ifValidator = new SchemaValidator(schemaDocument);
        boolean ifResult = ifValidator.validateWithSchema(schema.ifSchema, value);

        if (ifResult && schema.thenSchema != null) {
            return validateWithSchema(schema.thenSchema, value);
        } else if (!ifResult && schema.elseSchema != null) {
            return validateWithSchema(schema.elseSchema, value);
        }
        return true;
    }

    private boolean validateWithSchema(SchemaDocument.Schema schema, Value value) {
        return schema.validate(value, this);
    }

    private SchemaDocument.Schema resolveRef(String ref) {
        if (ref.startsWith("#")) {
            // Keep the # prefix since schemas are stored with # prefix
            return schemaDocument.getSchema(ref);
        }
        return null;
    }

    // ==================== Handler implementation ====================

    @Override
    public boolean onNull() {
        return valid;
    }

    @Override
    public boolean onBool(boolean value) {
        return valid;
    }

    @Override
    public boolean onInt(int value) {
        return valid;
    }

    @Override
    public boolean onUint(long value) {
        return valid;
    }

    @Override
    public boolean onInt64(long value) {
        return valid;
    }

    @Override
    public boolean onUint64(long value) {
        return valid;
    }

    @Override
    public boolean onDouble(double value) {
        return valid;
    }

    @Override
    public boolean onRawNumber(String str, int length, boolean copy) {
        return valid;
    }

    @Override
    public boolean onString(String str, int length, boolean copy) {
        return valid;
    }

    @Override
    public boolean onStartObject() {
        return valid;
    }

    @Override
    public boolean onKey(String str, int length, boolean copy) {
        return valid;
    }

    @Override
    public boolean onEndObject(int memberCount) {
        return valid;
    }

    @Override
    public boolean onStartArray() {
        return valid;
    }

    @Override
    public boolean onEndArray(int elementCount) {
        return valid;
    }

    // ==================== Validation context ====================

    private static class ValidationContext {
        SchemaDocument.Schema schema;
        String pointer;
        int arrayIndex;
        Set<String> objectProperties;
    }

    // ==================== Validation error ====================

    public static class ValidationError {
        private final ValidateErrorCode code;
        private final String message;
        private final String schemaPointer;
        private String documentPointer;

        public ValidationError(ValidateErrorCode code, String message, String schemaPointer) {
            this.code = code;
            this.message = message;
            this.schemaPointer = schemaPointer;
        }

        public ValidateErrorCode getCode() {
            return code;
        }

        public String getMessage() {
            return message;
        }

        public String getSchemaPointer() {
            return schemaPointer;
        }

        public String getDocumentPointer() {
            return documentPointer;
        }

        @Override
        public String toString() {
            return code.name() + ": " + message + " (schema: " + schemaPointer + ")";
        }
    }
}
