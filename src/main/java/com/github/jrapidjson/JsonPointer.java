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

import java.util.ArrayList;
import java.util.List;

/**
 * JSON Pointer implementation (RFC 6901).
 * Corresponds to rapidjson::GenericPointer in the C++ version.
 *
 * JSON Pointer is a string syntax for identifying a specific value within a JSON document.
 * Syntax: /token1/token2/... where tokens can be strings or "-" (append to array).
 *
 * Example: /foo/0/bar points to document["foo"][0]["bar"]
 */
public class JsonPointer {

    private final List<Token> tokens;
    private String source;
    private ParseErrorCode parseError;
    private int parseErrorOffset;

    /**
     * Token in a JSON Pointer
     */
    private static class Token {
        String name;
        int index;

        Token(String name) {
            this.name = name;
            this.index = -1;
            // Try to parse as array index
            try {
                // Check for leading zeros (invalid)
                if (name.length() > 1 && name.startsWith("0")) {
                    return; // Keep index as -1 (not a valid array index)
                }
                this.index = Integer.parseInt(name);
            } catch (NumberFormatException e) {
                // Not a number, keep as -1
            }
        }

        boolean isArrayIndex() {
            return index >= 0;
        }

        boolean isAppendToken() {
            return "-".equals(name);
        }
    }

    /**
     * Default constructor - empty pointer
     */
    public JsonPointer() {
        this.tokens = new ArrayList<>();
        this.source = "";
        this.parseError = ParseErrorCode.NONE;
    }

    /**
     * Constructor from string
     */
    public JsonPointer(String source) {
        this.tokens = new ArrayList<>();
        this.source = source != null ? source : "";
        this.parseError = ParseErrorCode.NONE;
        parse(this.source);
    }

    /**
     * Copy constructor
     */
    public JsonPointer(JsonPointer other) {
        this.tokens = new ArrayList<>(other.tokens);
        this.source = other.source;
        this.parseError = other.parseError;
        this.parseErrorOffset = other.parseErrorOffset;
    }

    private void parse(String source) {
        if (source == null || source.isEmpty()) {
            return;
        }

        // URI fragment notation (starts with #)
        if (source.startsWith("#")) {
            String fragment = source.substring(1);
            // Decode percent-encoding
            fragment = decodeUriFragment(fragment);
            parsePointerString(fragment);
        } else {
            parsePointerString(source);
        }
    }

    private void parsePointerString(String source) {
        if (source.isEmpty()) {
            return;
        }

        // Must start with /
        if (!source.startsWith("/")) {
            parseError = ParseErrorCode.fromCode(257); // kPointerParseErrorTokenMustBeginWithSolidus
            parseErrorOffset = 0;
            return;
        }

        // Split by /
        StringBuilder current = new StringBuilder();
        for (int i = 1; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '/') {
                tokens.add(new Token(unescapeToken(current.toString())));
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        // Add the last token
        tokens.add(new Token(unescapeToken(current.toString())));
    }

    private String unescapeToken(String token) {
        // Validate and unescape ~1 to / and ~0 to ~
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (c == '~') {
                if (i + 1 >= token.length()) {
                    // Invalid: ~ at end of token
                    parseError = ParseErrorCode.fromCode(258); // kPointerParseErrorInvalidEscape
                    parseErrorOffset = i;
                    return token;
                }
                char next = token.charAt(i + 1);
                if (next == '0') {
                    result.append('~');
                    i++;
                } else if (next == '1') {
                    result.append('/');
                    i++;
                } else {
                    // Invalid escape character
                    parseError = ParseErrorCode.fromCode(258); // kPointerParseErrorInvalidEscape
                    parseErrorOffset = i;
                    return token;
                }
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String escapeToken(String token) {
        // Escape ~ to ~0 and / to ~1
        return token.replace("~", "~0").replace("/", "~1");
    }

    private String decodeUriFragment(String fragment) {
        // Decode percent-encoded characters
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < fragment.length(); i++) {
            char c = fragment.charAt(i);
            if (c == '%' && i + 2 < fragment.length()) {
                try {
                    int code = Integer.parseInt(fragment.substring(i + 1, i + 3), 16);
                    result.append((char) code);
                    i += 2;
                } catch (NumberFormatException e) {
                    parseError = ParseErrorCode.fromCode(259); // kPointerParseErrorInvalidPercentEncoding
                    parseErrorOffset = i;
                    return fragment;
                }
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * Check if parsing was successful
     */
    public boolean isValid() {
        return parseError == ParseErrorCode.NONE;
    }

    /**
     * Get parse error
     */
    public ParseErrorCode getParseError() {
        return parseError;
    }

    /**
     * Get parse error offset
     */
    public int getParseErrorOffset() {
        return parseErrorOffset;
    }

    // ==================== Value access operations ====================

    /**
     * Get value at this pointer from a document
     */
    public Value get(Value root) {
        Value current = root;
        for (Token token : tokens) {
            if (current == null || current.isNull()) {
                return null;
            }
            if (current.isArray()) {
                if (token.isArrayIndex()) {
                    // Check bounds before accessing
                    if (token.index >= current.getSize()) {
                        return null;
                    }
                    current = current.get(token.index);
                } else if (token.isAppendToken()) {
                    // "-" refers to non-existent element
                    return null;
                } else {
                    return null;
                }
            } else if (current.isObject()) {
                // Check if member exists before accessing
                if (!current.hasMember(token.name)) {
                    return null;
                }
                current = current.get(token.name);
            } else {
                return null;
            }
        }
        return current;
    }

    /**
     * Get value at this pointer from a document, with default
     */
    public Value get(Value root, Value defaultValue) {
        Value result = get(root);
        return result != null && !result.isNull() ? result : defaultValue;
    }

    /**
     * Get value with parent information
     */
    public PointerResult getWithParent(Value root) {
        if (tokens.isEmpty()) {
            return new PointerResult(null, null, root, false);
        }

        Value parent = root;
        for (int i = 0; i < tokens.size() - 1; i++) {
            Token token = tokens.get(i);
            if (parent == null || parent.isNull()) {
                return new PointerResult(null, null, null, false);
            }
            if (parent.isArray()) {
                if (token.isArrayIndex() && token.index < parent.getSize()) {
                    parent = parent.get(token.index);
                } else {
                    return new PointerResult(null, null, null, false);
                }
            } else if (parent.isObject()) {
                if (parent.hasMember(token.name)) {
                    parent = parent.get(token.name);
                } else {
                    return new PointerResult(null, null, null, false);
                }
            } else {
                return new PointerResult(null, null, null, false);
            }
        }

        Token lastToken = tokens.get(tokens.size() - 1);
        if (parent == null || parent.isNull()) {
            return new PointerResult(null, null, null, false);
        }

        if (parent.isArray()) {
            if (lastToken.isArrayIndex()) {
                if (lastToken.index < parent.getSize()) {
                    return new PointerResult(parent, lastToken, parent.get(lastToken.index), true);
                } else {
                    return new PointerResult(parent, lastToken, null, false);
                }
            } else if (lastToken.isAppendToken()) {
                return new PointerResult(parent, lastToken, null, false);
            }
        } else if (parent.isObject()) {
            boolean exists = parent.hasMember(lastToken.name);
            return new PointerResult(parent, lastToken, exists ? parent.get(lastToken.name) : null, exists);
        }

        return new PointerResult(null, null, null, false);
    }

    /**
     * Set value at this pointer in a document
     */
    public boolean set(Value root, Value value) {
        PointerResult result = getWithParent(root);
        if (result.parent == null) {
            return false;
        }

        if (result.parent.isArray()) {
            if (result.token.isArrayIndex()) {
                result.parent.set(result.token.index, value);
                return true;
            }
        } else if (result.parent.isObject()) {
            result.parent.set(result.token.name, value);
            return true;
        }

        return false;
    }

    /**
     * Create value at this pointer (creates intermediate objects/arrays)
     */
    public Value create(Value root, Value value) {
        if (tokens.isEmpty()) {
            return value;
        }

        // Navigate/create path
        Value current = root;
        for (int i = 0; i < tokens.size() - 1; i++) {
            Token token = tokens.get(i);
            Token nextToken = tokens.get(i + 1);
            Value next;

            if (current.isArray()) {
                if (token.isArrayIndex() && token.index < current.getSize()) {
                    next = current.get(token.index);
                } else if (token.isArrayIndex()) {
                    // Can't create at arbitrary index
                    return null;
                } else {
                    return null;
                }
            } else if (current.isObject()) {
                if (current.hasMember(token.name)) {
                    next = current.get(token.name);
                } else {
                    // Create intermediate container based on next token
                    if (nextToken.isArrayIndex() || nextToken.isAppendToken()) {
                        next = new Value(ValueType.ARRAY_TYPE);
                    } else {
                        next = new Value(ValueType.OBJECT_TYPE);
                    }
                    current.set(token.name, next);
                }
            } else if (current.isNull()) {
                // Replace null with container
                Token prevToken = i > 0 ? tokens.get(i - 1) : null;
                if (token.isArrayIndex() || token.isAppendToken()) {
                    current.setArray();
                } else {
                    current.setObject();
                }
                continue;
            } else {
                return null;
            }

            current = next;
        }

        // Set the value
        Token lastToken = tokens.get(tokens.size() - 1);
        if (current.isArray()) {
            if (lastToken.isArrayIndex()) {
                current.set(lastToken.index, value);
            } else if (lastToken.isAppendToken()) {
                current.pushBack(value);
            } else {
                return null;
            }
        } else if (current.isObject()) {
            current.set(lastToken.name, value);
        } else {
            return null;
        }

        return root;
    }

    /**
     * Check if this pointer exists in a document
     */
    public boolean exists(Value root) {
        return get(root) != null;
    }

    /**
     * Erase value at this pointer
     */
    public boolean erase(Value root) {
        PointerResult result = getWithParent(root);
        if (result.parent == null || !result.exists) {
            return false;
        }

        if (result.parent.isArray()) {
            if (result.token.isArrayIndex()) {
                // Remove from array - shift elements
                result.parent.remove(result.token.index);
                return true;
            }
        } else if (result.parent.isObject()) {
            result.parent.removeMember(result.token.name);
            return true;
        }

        return false;
    }

    // ==================== Token operations ====================

    /**
     * Get token count
     */
    public int getTokenCount() {
        return tokens.size();
    }

    /**
     * Get token at index
     */
    public String getToken(int index) {
        if (index < 0 || index >= tokens.size()) {
            return null;
        }
        return tokens.get(index).name;
    }

    /**
     * Get token index (if it's a valid array index)
     */
    public int getTokenIndex(int index) {
        if (index < 0 || index >= tokens.size()) {
            return -1;
        }
        return tokens.get(index).index;
    }

    /**
     * Append a token
     */
    public JsonPointer append(String token) {
        JsonPointer result = new JsonPointer(this);
        result.tokens.add(new Token(escapeToken(token)));
        result.source += "/" + escapeToken(token);
        return result;
    }

    /**
     * Append an index
     */
    public JsonPointer append(int index) {
        return append(Integer.toString(index));
    }

    /**
     * Append another pointer
     */
    public JsonPointer append(JsonPointer other) {
        JsonPointer result = new JsonPointer(this);
        result.tokens.addAll(other.tokens);
        result.source += other.source;
        return result;
    }

    /**
     * Get string representation
     */
    @Override
    public String toString() {
        return source;
    }

    /**
     * Get URI fragment representation
     */
    public String toUriFragment() {
        StringBuilder sb = new StringBuilder("#");
        for (Token token : tokens) {
            sb.append("/");
            for (char c : token.name.toCharArray()) {
                // Encode characters that need encoding
                if (c == '~') {
                    sb.append("~0");
                } else if (c == '/') {
                    sb.append("~1");
                } else if (c < 0x20 || c >= 0x7F) {
                    sb.append(String.format("%%%02X", (int) c));
                } else {
                    sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        JsonPointer other = (JsonPointer) obj;
        return source.equals(other.source);
    }

    @Override
    public int hashCode() {
        return source.hashCode();
    }

    // ==================== Result class ====================

    /**
     * Result of pointer resolution with parent information
     */
    public static class PointerResult {
        public final Value parent;
        public final Token token;
        public final Value value;
        public final boolean exists;

        PointerResult(Value parent, Token token, Value value, boolean exists) {
            this.parent = parent;
            this.token = token;
            this.value = value;
            this.exists = exists;
        }
    }
}
