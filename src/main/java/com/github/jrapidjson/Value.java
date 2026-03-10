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

import java.math.BigDecimal;
import java.util.*;

/**
 * Represents a JSON value.
 * This is the core class for DOM-style JSON manipulation.
 * Corresponds to rapidjson::GenericValue in the C++ version.
 *
 * <h2>BigDecimal Support</h2>
 * <p>For financial applications requiring exact precision, use the BigDecimal
 * methods to store and retrieve numbers without floating-point rounding errors.</p>
 */
public class Value implements Handler, Iterable<Value> {

    // Value type
    private ValueType type;

    // Data union - stored in separate fields for Java
    private int intVal;
    private long int64Val;
    private long uint64Val;
    private double doubleVal;
    private BigDecimal bigDecimalVal; // For arbitrary precision numbers
    private String stringVal;
    private int stringLength;

    // Object data - stored as LinkedHashMap to preserve order
    private LinkedHashMap<String, Value> objectData;

    // Array data
    private ArrayList<Value> arrayData;

    // Allocator reference (for compatibility with original API)
    private Allocator allocator;

    // Member iterator helper
    private static final Value NULL_VALUE = new Value(ValueType.NULL_TYPE);

    /**
     * Default constructor - creates null value
     */
    public Value() {
        this.type = ValueType.NULL_TYPE;
    }

    /**
     * Constructor with type
     */
    public Value(ValueType type) {
        this.type = type;
        initByType(type);
    }

    /**
     * Constructor for boolean value
     */
    public Value(boolean value) {
        this.type = value ? ValueType.TRUE_TYPE : ValueType.FALSE_TYPE;
    }

    /**
     * Constructor for int value
     */
    public Value(int value) {
        this.type = ValueType.NUMBER_TYPE_INT;
        this.intVal = value;
        this.int64Val = value;
        this.doubleVal = value;
    }

    /**
     * Constructor for long value
     */
    public Value(long value) {
        if (value >= 0) {
            this.type = ValueType.NUMBER_TYPE_UINT64;
            this.uint64Val = value;
        } else {
            this.type = ValueType.NUMBER_TYPE_INT64;
            this.int64Val = value;
        }
        this.doubleVal = value;
    }

    /**
     * Constructor for double value
     */
    public Value(double value) {
        this.type = ValueType.NUMBER_TYPE_DOUBLE;
        this.doubleVal = value;
    }

    /**
     * Constructor for string value
     */
    public Value(String value) {
        this.type = ValueType.STRING_TYPE;
        this.stringVal = value;
        this.stringLength = value != null ? value.length() : 0;
    }

    /**
     * Copy constructor
     */
    public Value(Value other) {
        copyFrom(other);
    }

    private void initByType(ValueType type) {
        switch (type) {
            case OBJECT_TYPE:
                this.objectData = new LinkedHashMap<>();
                break;
            case ARRAY_TYPE:
                this.arrayData = new ArrayList<>();
                break;
            case STRING_TYPE:
                this.stringVal = "";
                this.stringLength = 0;
                break;
            default:
                break;
        }
    }

    protected void copyFrom(Value other) {
        this.type = other.type;
        this.intVal = other.intVal;
        this.int64Val = other.int64Val;
        this.uint64Val = other.uint64Val;
        this.doubleVal = other.doubleVal;
        this.bigDecimalVal = other.bigDecimalVal;
        this.stringVal = other.stringVal;
        this.stringLength = other.stringLength;
        if (other.objectData != null) {
            this.objectData = new LinkedHashMap<>(other.objectData.size());
            for (Map.Entry<String, Value> entry : other.objectData.entrySet()) {
                this.objectData.put(entry.getKey(), new Value(entry.getValue()));
            }
        }
        if (other.arrayData != null) {
            this.arrayData = new ArrayList<>(other.arrayData.size());
            for (Value v : other.arrayData) {
                this.arrayData.add(new Value(v));
            }
        }
    }

    // ==================== Type checking ====================

    public ValueType getType() {
        return type;
    }

    public boolean isNull() {
        return type == ValueType.NULL_TYPE;
    }

    public boolean isBool() {
        return type == ValueType.TRUE_TYPE || type == ValueType.FALSE_TYPE;
    }

    public boolean isObject() {
        return type == ValueType.OBJECT_TYPE;
    }

    public boolean isArray() {
        return type == ValueType.ARRAY_TYPE;
    }

    public boolean isString() {
        return type == ValueType.STRING_TYPE;
    }

    public boolean isNumber() {
        return type.isNumber();
    }

    public boolean isInt() {
        return type == ValueType.NUMBER_TYPE_INT;
    }

    public boolean isUint() {
        return type == ValueType.NUMBER_TYPE_UINT;
    }

    public boolean isInt64() {
        return type == ValueType.NUMBER_TYPE_INT64;
    }

    public boolean isUint64() {
        return type == ValueType.NUMBER_TYPE_UINT64;
    }

    public boolean isDouble() {
        return type == ValueType.NUMBER_TYPE_DOUBLE;
    }

    // ==================== Type conversion validation ====================

    /**
     * Check if this value can be converted to int without loss of precision.
     * @return true if the value is a number and fits in int range
     */
    public boolean canConvertToInt() {
        if (!isNumber()) return false;
        switch (type) {
            case NUMBER_TYPE_INT:
            case NUMBER_TYPE_UINT:
                return true;
            case NUMBER_TYPE_INT64:
                return int64Val >= Integer.MIN_VALUE && int64Val <= Integer.MAX_VALUE;
            case NUMBER_TYPE_UINT64:
                return uint64Val <= Integer.MAX_VALUE;
            case NUMBER_TYPE_DOUBLE:
                return doubleVal >= Integer.MIN_VALUE && doubleVal <= Integer.MAX_VALUE &&
                       doubleVal == Math.floor(doubleVal);
            default:
                return false;
        }
    }

    /**
     * Check if this value can be converted to long without loss of precision.
     * @return true if the value is a number and fits in long range
     */
    public boolean canConvertToInt64() {
        if (!isNumber()) return false;
        switch (type) {
            case NUMBER_TYPE_INT:
            case NUMBER_TYPE_UINT:
            case NUMBER_TYPE_INT64:
                return true;
            case NUMBER_TYPE_UINT64:
                return uint64Val <= Long.MAX_VALUE;
            case NUMBER_TYPE_DOUBLE:
                return doubleVal >= Long.MIN_VALUE && doubleVal <= Long.MAX_VALUE &&
                       doubleVal == Math.floor(doubleVal);
            default:
                return false;
        }
    }

    /**
     * Check if this value can be converted to double.
     * All number types can be converted to double (may lose precision for very large integers).
     * @return true if the value is a number
     */
    public boolean canConvertToDouble() {
        return isNumber();
    }

    /**
     * Check if this value can be converted to BigDecimal without loss of precision.
     * @return true if the value is a number or BigDecimal
     */
    public boolean canConvertToBigDecimal() {
        return isNumber() || isBigDecimal();
    }

    // ==================== Value getters ====================

    /**
     * Get boolean value.
     * @return the boolean value
     * @throws IllegalStateException if this value is not a boolean type
     */
    public boolean getBool() {
        if (!isBool()) {
            throw new IllegalStateException(
                "Cannot get boolean from " + type + ". Use isBool() to check first.");
        }
        return type == ValueType.TRUE_TYPE;
    }

    /**
     * Get int value.
     * @return the int value
     * @throws IllegalStateException if this value is not a number type
     */
    public int getInt() {
        if (!isNumber()) {
            throw new IllegalStateException(
                "Cannot get int from " + type + ". Use isNumber() or canConvertToInt() to check first.");
        }
        switch (type) {
            case NUMBER_TYPE_INT:
            case NUMBER_TYPE_UINT:
                return intVal;
            case NUMBER_TYPE_INT64:
            case NUMBER_TYPE_UINT64:
                return (int) int64Val;
            case NUMBER_TYPE_DOUBLE:
                return (int) doubleVal;
            default:
                return 0;
        }
    }

    /**
     * Get long value.
     * @return the long value
     * @throws IllegalStateException if this value is not a number type
     */
    public long getInt64() {
        if (!isNumber()) {
            throw new IllegalStateException(
                "Cannot get long from " + type + ". Use isNumber() or canConvertToInt64() to check first.");
        }
        switch (type) {
            case NUMBER_TYPE_INT:
            case NUMBER_TYPE_UINT:
                return intVal;
            case NUMBER_TYPE_INT64:
                return int64Val;
            case NUMBER_TYPE_UINT64:
                return uint64Val;
            case NUMBER_TYPE_DOUBLE:
                return (long) doubleVal;
            default:
                return 0;
        }
    }

    /**
     * Get unsigned long value.
     * @return the unsigned long value
     * @throws IllegalStateException if this value is not a number type
     */
    public long getUint64() {
        if (!isNumber()) {
            throw new IllegalStateException(
                "Cannot get unsigned long from " + type + ". Use isNumber() to check first.");
        }
        return uint64Val;
    }

    /**
     * Get double value.
     * @return the double value
     * @throws IllegalStateException if this value is not a number type
     */
    public double getDouble() {
        if (!isNumber()) {
            throw new IllegalStateException(
                "Cannot get double from " + type + ". Use isNumber() to check first.");
        }
        return doubleVal;
    }

    /**
     * Check if this value is a BigDecimal number type.
     * @return true if this is a BigDecimal number
     */
    public boolean isBigDecimal() {
        return type == ValueType.NUMBER_TYPE_BIGDECIMAL;
    }

    /**
     * Get the value as a BigDecimal.
     * This method is useful for financial applications that require exact precision.
     *
     * @return the BigDecimal value, or BigDecimal.valueOf(doubleVal) if not a BigDecimal type
     * @throws IllegalStateException if this value is not a number type
     */
    public BigDecimal getBigDecimal() {
        if (!isNumber()) {
            throw new IllegalStateException(
                "Cannot get BigDecimal from " + type + ". Use isNumber() to check first.");
        }
        if (bigDecimalVal != null) {
            return bigDecimalVal;
        }
        // Convert existing number to BigDecimal
        switch (type) {
            case NUMBER_TYPE_INT:
                return BigDecimal.valueOf(intVal);
            case NUMBER_TYPE_UINT:
            case NUMBER_TYPE_INT64:
            case NUMBER_TYPE_UINT64:
                return BigDecimal.valueOf(int64Val);
            case NUMBER_TYPE_DOUBLE:
                return BigDecimal.valueOf(doubleVal);
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * Get string value.
     * @return the string value
     * @throws IllegalStateException if this value is not a string type
     */
    public String getString() {
        if (!isString()) {
            throw new IllegalStateException(
                "Cannot get string from " + type + ". Use isString() to check first.");
        }
        return stringVal;
    }

    public int getStringLength() {
        return stringLength;
    }

    // ==================== Value setters ====================

    public Value setNull() {
        this.type = ValueType.NULL_TYPE;
        clearData();
        return this;
    }

    public Value setBool(boolean value) {
        this.type = value ? ValueType.TRUE_TYPE : ValueType.FALSE_TYPE;
        clearData();
        return this;
    }

    public Value setInt(int value) {
        this.type = ValueType.NUMBER_TYPE_INT;
        this.intVal = value;
        this.int64Val = value;
        this.doubleVal = value;
        clearContainerData();
        return this;
    }

    public Value setInt64(long value) {
        this.type = ValueType.NUMBER_TYPE_INT64;
        this.int64Val = value;
        this.doubleVal = value;
        clearContainerData();
        return this;
    }

    public Value setUint64(long value) {
        this.type = ValueType.NUMBER_TYPE_UINT64;
        this.uint64Val = value;
        this.int64Val = value;
        this.doubleVal = value;
        clearContainerData();
        return this;
    }

    public Value setDouble(double value) {
        this.type = ValueType.NUMBER_TYPE_DOUBLE;
        this.doubleVal = value;
        clearContainerData();
        return this;
    }

    /**
     * Set the value as a BigDecimal for arbitrary precision.
     * This is recommended for financial applications where exact precision is required.
     *
     * @param value the BigDecimal value
     * @return this value for chaining
     */
    public Value setBigDecimal(BigDecimal value) {
        this.type = ValueType.NUMBER_TYPE_BIGDECIMAL;
        this.bigDecimalVal = value;
        // Also set doubleVal for compatibility
        this.doubleVal = value != null ? value.doubleValue() : 0.0;
        clearContainerData();
        return this;
    }

    public Value setString(String value) {
        this.type = ValueType.STRING_TYPE;
        this.stringVal = value;
        this.stringLength = value != null ? value.length() : 0;
        clearContainerData();
        return this;
    }

    public Value setObject() {
        this.type = ValueType.OBJECT_TYPE;
        clearData();
        this.objectData = new LinkedHashMap<>();
        return this;
    }

    public Value setArray() {
        this.type = ValueType.ARRAY_TYPE;
        clearData();
        this.arrayData = new ArrayList<>();
        return this;
    }

    private void clearData() {
        this.intVal = 0;
        this.int64Val = 0;
        this.uint64Val = 0;
        this.doubleVal = 0;
        this.stringVal = null;
        this.stringLength = 0;
        this.objectData = null;
        this.arrayData = null;
    }

    private void clearContainerData() {
        this.objectData = null;
        this.arrayData = null;
        // Note: stringVal and stringLength are NOT cleared here
        // because setString() calls this after setting string values
    }

    // ==================== Object operations ====================

    /**
     * Get object size
     */
    public int getSize() {
        if (type == ValueType.OBJECT_TYPE) {
            return objectData != null ? objectData.size() : 0;
        } else if (type == ValueType.ARRAY_TYPE) {
            return arrayData != null ? arrayData.size() : 0;
        }
        return 0;
    }

    /**
     * Check if object has member
     */
    public boolean hasMember(String key) {
        if (type != ValueType.OBJECT_TYPE || objectData == null) {
            return false;
        }
        return objectData.containsKey(key);
    }

    /**
     * Get member by key
     */
    public Value get(String key) {
        if (type != ValueType.OBJECT_TYPE || objectData == null) {
            return NULL_VALUE;
        }
        Value v = objectData.get(key);
        return v != null ? v : NULL_VALUE;
    }

    /**
     * Set member by key
     */
    public Value set(String key, Value value) {
        if (type != ValueType.OBJECT_TYPE) {
            setObject();
        }
        if (objectData == null) {
            objectData = new LinkedHashMap<>();
        }
        objectData.put(key, value != null ? value : new Value());
        return this;
    }

    /**
     * Add member with string value
     */
    public Value addMember(String key, String value) {
        return set(key, new Value(value));
    }

    /**
     * Add member with int value
     */
    public Value addMember(String key, int value) {
        return set(key, new Value(value));
    }

    /**
     * Add member with long value
     */
    public Value addMember(String key, long value) {
        return set(key, new Value(value));
    }

    /**
     * Add member with double value
     */
    public Value addMember(String key, double value) {
        return set(key, new Value(value));
    }

    /**
     * Add member with boolean value
     */
    public Value addMember(String key, boolean value) {
        return set(key, new Value(value));
    }

    /**
     * Add member with Value
     */
    public Value addMember(String key, Value value) {
        return set(key, value);
    }

    /**
     * Remove member by key
     */
    public Value removeMember(String key) {
        if (type == ValueType.OBJECT_TYPE && objectData != null) {
            objectData.remove(key);
        }
        return this;
    }

    /**
     * Get all member keys
     */
    public Set<String> getMemberNames() {
        if (type != ValueType.OBJECT_TYPE || objectData == null) {
            return Collections.emptySet();
        }
        return objectData.keySet();
    }

    /**
     * Find member by key
     */
    public MemberIterator findMember(String key) {
        if (type != ValueType.OBJECT_TYPE || objectData == null) {
            return null;
        }
        if (objectData.containsKey(key)) {
            return new MemberIterator(key, objectData.get(key));
        }
        return null;
    }

    // ==================== Array operations ====================

    /**
     * Get array element by index
     */
    public Value get(int index) {
        if (type != ValueType.ARRAY_TYPE || arrayData == null) {
            return NULL_VALUE;
        }
        if (index < 0 || index >= arrayData.size()) {
            return NULL_VALUE;
        }
        return arrayData.get(index);
    }

    /**
     * Set array element by index
     */
    public Value set(int index, Value value) {
        if (type != ValueType.ARRAY_TYPE) {
            setArray();
        }
        if (arrayData == null) {
            arrayData = new ArrayList<>();
        }
        // Expand array if needed
        while (arrayData.size() <= index) {
            arrayData.add(new Value());
        }
        arrayData.set(index, value != null ? value : new Value());
        return this;
    }

    /**
     * Push back element to array
     */
    public Value pushBack(Value value) {
        if (type != ValueType.ARRAY_TYPE) {
            setArray();
        }
        if (arrayData == null) {
            arrayData = new ArrayList<>();
        }
        arrayData.add(value != null ? value : new Value());
        return this;
    }

    /**
     * Push back string
     */
    public Value pushBack(String value) {
        return pushBack(new Value(value));
    }

    /**
     * Push back int
     */
    public Value pushBack(int value) {
        return pushBack(new Value(value));
    }

    /**
     * Push back double
     */
    public Value pushBack(double value) {
        return pushBack(new Value(value));
    }

    /**
     * Push back boolean
     */
    public Value pushBack(boolean value) {
        return pushBack(new Value(value));
    }

    /**
     * Pop back element from array
     */
    public Value popBack() {
        if (type == ValueType.ARRAY_TYPE && arrayData != null && !arrayData.isEmpty()) {
            return arrayData.remove(arrayData.size() - 1);
        }
        return NULL_VALUE;
    }

    /**
     * Remove element at index from array
     */
    public Value remove(int index) {
        if (type == ValueType.ARRAY_TYPE && arrayData != null && index >= 0 && index < arrayData.size()) {
            return arrayData.remove(index);
        }
        return NULL_VALUE;
    }

    /**
     * Clear array or object
     */
    public Value clear() {
        if (type == ValueType.ARRAY_TYPE && arrayData != null) {
            arrayData.clear();
        } else if (type == ValueType.OBJECT_TYPE && objectData != null) {
            objectData.clear();
        }
        return this;
    }

    /**
     * Reserve capacity for array
     */
    public Value reserve(int capacity) {
        if (type == ValueType.ARRAY_TYPE) {
            if (arrayData == null) {
                arrayData = new ArrayList<>(capacity);
            } else {
                arrayData.ensureCapacity(capacity);
            }
        }
        return this;
    }

    // ==================== Handler implementation ====================

    @Override
    public boolean onNull() {
        setNull();
        return true;
    }

    @Override
    public boolean onBool(boolean value) {
        setBool(value);
        return true;
    }

    @Override
    public boolean onInt(int value) {
        setInt(value);
        return true;
    }

    @Override
    public boolean onUint(long value) {
        if (value <= Integer.MAX_VALUE) {
            setInt((int) value);
        } else {
            setUint64(value);
        }
        return true;
    }

    @Override
    public boolean onInt64(long value) {
        setInt64(value);
        return true;
    }

    @Override
    public boolean onUint64(long value) {
        setUint64(value);
        return true;
    }

    @Override
    public boolean onDouble(double value) {
        setDouble(value);
        return true;
    }

    @Override
    public boolean onRawNumber(String str, int length, boolean copy) {
        setString(str);
        return true;
    }

    @Override
    public boolean onString(String str, int length, boolean copy) {
        setString(str);
        return true;
    }

    @Override
    public boolean onStartObject() {
        setObject();
        return true;
    }

    @Override
    public boolean onKey(String str, int length, boolean copy) {
        // Store key for next value
        currentKey = str;
        return true;
    }

    private String currentKey = null;

    @Override
    public boolean onEndObject(int memberCount) {
        return true;
    }

    @Override
    public boolean onStartArray() {
        setArray();
        return true;
    }

    @Override
    public boolean onEndArray(int elementCount) {
        return true;
    }

    // ==================== Visitor pattern ====================

    /**
     * Accept a visitor (Writer)
     */
    public void accept(Writer writer) {
        switch (type) {
            case NULL_TYPE:
                writer.onNull();
                break;
            case FALSE_TYPE:
                writer.onBool(false);
                break;
            case TRUE_TYPE:
                writer.onBool(true);
                break;
            case STRING_TYPE:
                writer.onString(stringVal, stringLength, false);
                break;
            case NUMBER_TYPE_INT:
                writer.onInt(intVal);
                break;
            case NUMBER_TYPE_UINT:
                writer.onUint(intVal & 0xFFFFFFFFL);
                break;
            case NUMBER_TYPE_INT64:
                writer.onInt64(int64Val);
                break;
            case NUMBER_TYPE_UINT64:
                writer.onUint64(uint64Val);
                break;
            case NUMBER_TYPE_DOUBLE:
                writer.onDouble(doubleVal);
                break;
            case OBJECT_TYPE:
                writer.onStartObject();
                if (objectData != null) {
                    for (Map.Entry<String, Value> entry : objectData.entrySet()) {
                        writer.onKey(entry.getKey(), entry.getKey().length(), false);
                        entry.getValue().accept(writer);
                    }
                }
                writer.onEndObject(getSize());
                break;
            case ARRAY_TYPE:
                writer.onStartArray();
                if (arrayData != null) {
                    for (Value v : arrayData) {
                        v.accept(writer);
                    }
                }
                writer.onEndArray(getSize());
                break;
        }
    }

    // ==================== Iterable implementation ====================

    @Override
    public Iterator<Value> iterator() {
        if (type == ValueType.ARRAY_TYPE && arrayData != null) {
            return arrayData.iterator();
        }
        return Collections.emptyIterator();
    }

    // ==================== Member iterator ====================

    public static class MemberIterator {
        private final String key;
        private final Value value;

        public MemberIterator(String key, Value value) {
            this.key = key;
            this.value = value;
        }

        public String getKey() {
            return key;
        }

        public Value getValue() {
            return value;
        }
    }

    // ==================== Object equality ====================

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || !(obj instanceof Value)) return false;
        Value other = (Value) obj;
        if (type != other.type) return false;

        switch (type) {
            case NULL_TYPE:
                return true;
            case TRUE_TYPE:
            case FALSE_TYPE:
                return this.getBool() == other.getBool();
            case NUMBER_TYPE_INT:
            case NUMBER_TYPE_UINT:
                return this.intVal == other.intVal;
            case NUMBER_TYPE_INT64:
            case NUMBER_TYPE_UINT64:
                return this.int64Val == other.int64Val;
            case NUMBER_TYPE_DOUBLE:
                return Double.compare(this.doubleVal, other.doubleVal) == 0;
            case STRING_TYPE:
                return Objects.equals(this.stringVal, other.stringVal);
            case OBJECT_TYPE:
                return Objects.equals(this.objectData, other.objectData);
            case ARRAY_TYPE:
                return Objects.equals(this.arrayData, other.arrayData);
            default:
                return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, intVal, int64Val, doubleVal, stringVal, objectData, arrayData);
    }

    @Override
    public String toString() {
        return RapidJson.stringify(this);
    }
}
