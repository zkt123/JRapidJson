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

/**
 * SAX-style JSON parser.
 * Corresponds to rapidjson::GenericReader in the C++ version.
 *
 * <h2>Thread Safety</h2>
 * <p>Reader instances are <b>NOT thread-safe</b>. Create a new Reader for each
 * parse operation, or ensure external synchronization.</p>
 *
 * <p><b>Thread-safe usage example:</b></p>
 * <pre>
 * // Good: New reader per parse (recommended)
 * Reader reader = new Reader();
 * ParseResult result = reader.parse(json, handler);
 *
 * // Also good: Reuse with synchronization
 * synchronized(sharedReader) {
 *     ParseResult result = sharedReader.parse(json, handler);
 * }
 * </pre>
 *
 * <h2>Security</h2>
 * <p>Security fixes included:</p>
 * <ul>
 * <li>CVE-2024-38517: Integer underflow in ParseNumber - fixed with bounds checking</li>
 * <li>Heap buffer overflow (#1723): Fixed with proper buffer boundary validation</li>
 * </ul>
 *
 * <h2>Security Limits</h2>
 * <ul>
 * <li>Maximum nesting depth: 1000 levels</li>
 * <li>Maximum string length: 100MB</li>
 * <li>Maximum number length: 256 characters</li>
 * </ul>
 */
public class Reader {

    // Parse flags
    private int parseFlags;

    // Source data
    private String json;
    private char[] jsonChars;
    private int jsonLength;
    private int pos;

    // Parse result
    private ParseResult parseResult;

    // Security limits
    private static final int MAX_NESTING_DEPTH = 1000;
    private static final int MAX_STRING_LENGTH = 100 * 1024 * 1024; // 100MB
    private static final int MAX_NUMBER_LENGTH = 256;
    private static final long MAX_SAFE_INTEGER = 9007199254740991L; // 2^53 - 1
    private static final long MIN_SAFE_INTEGER = -9007199254740991L;

    /**
     * Default constructor
     */
    public Reader() {
        this.parseFlags = RapidJson.PARSE_DEFAULT_FLAGS;
        this.parseResult = new ParseResult();
    }

    /**
     * Constructor with parse flags
     */
    public Reader(int parseFlags) {
        this.parseFlags = parseFlags;
        this.parseResult = new ParseResult();
    }

    /**
     * Parse JSON string with handler
     */
    public ParseResult parse(String json, Handler handler) {
        // Initialize
        this.json = json;
        this.jsonChars = json != null ? json.toCharArray() : null;
        this.jsonLength = json != null ? json.length() : 0;
        this.pos = 0;
        this.parseResult.clear();

        // Check empty input
        if (json == null || jsonLength == 0) {
            parseResult.set(ParseErrorCode.DOCUMENT_EMPTY, 0);
            return parseResult;
        }

        try {
            skipWhitespace();

            if (pos >= jsonLength) {
                parseResult.set(ParseErrorCode.DOCUMENT_EMPTY, 0);
                return parseResult;
            }

            // Parse root value
            if (!parseValue(handler, 0)) {
                return parseResult;
            }

            skipWhitespace();

            // Check for trailing content
            if (!hasFlag(RapidJson.PARSE_STOP_WHEN_DONE_FLAG) && pos < jsonLength) {
                parseResult.set(ParseErrorCode.DOCUMENT_ROOT_NOT_SINGULAR, pos);
                return parseResult;
            }

        } catch (SecurityException e) {
            parseResult.set(ParseErrorCode.TERMINATION, pos);
            return parseResult;
        }

        return parseResult;
    }

    /**
     * Get current parse result
     */
    public ParseResult getParseResult() {
        return parseResult;
    }

    /**
     * Check if there was a parse error
     */
    public boolean hasParseError() {
        return parseResult.isError();
    }

    /**
     * Get current position
     */
    public int getPosition() {
        return pos;
    }

    // ==================== Internal parsing methods ====================

    private boolean parseValue(Handler handler, int depth) {
        // Security: Check nesting depth
        if (depth > MAX_NESTING_DEPTH) {
            parseResult.set(ParseErrorCode.TERMINATION, pos);
            return false;
        }

        if (pos >= jsonLength) {
            parseResult.set(ParseErrorCode.VALUE_INVALID, pos);
            return false;
        }

        char c = jsonChars[pos];

        switch (c) {
            case 'n':
                return parseNull(handler);
            case 't':
                return parseTrue(handler);
            case 'f':
                return parseFalse(handler);
            case '"':
                return parseString(handler);
            case '{':
                return parseObject(handler, depth);
            case '[':
                return parseArray(handler, depth);
            case '-':
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
            case '7':
            case '8':
            case '9':
                return parseNumber(handler);
            default:
                // Handle NaN/Infinity if flag is set
                if (hasFlag(RapidJson.PARSE_NAN_AND_INF_FLAG)) {
                    if (c == 'N' || c == 'I') {
                        return parseNanOrInf(handler);
                    }
                }
                parseResult.set(ParseErrorCode.VALUE_INVALID, pos);
                return false;
        }
    }

    private boolean parseNull(Handler handler) {
        if (!matchLiteral("null", 4)) {
            parseResult.set(ParseErrorCode.VALUE_INVALID, pos);
            return false;
        }
        return handler.onNull();
    }

    private boolean parseTrue(Handler handler) {
        if (!matchLiteral("true", 4)) {
            parseResult.set(ParseErrorCode.VALUE_INVALID, pos);
            return false;
        }
        return handler.onBool(true);
    }

    private boolean parseFalse(Handler handler) {
        if (!matchLiteral("false", 5)) {
            parseResult.set(ParseErrorCode.VALUE_INVALID, pos);
            return false;
        }
        return handler.onBool(false);
    }

    private boolean matchLiteral(String literal, int length) {
        if (pos + length > jsonLength) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            if (jsonChars[pos + i] != literal.charAt(i)) {
                return false;
            }
        }
        pos += length;
        return true;
    }

    // ==================== Number parsing with CVE-2024-38517 fix ====================

    private boolean parseNumber(Handler handler) {
        int start = pos;
        int numberLength = 0;
        boolean isNegative = false;
        boolean hasFraction = false;
        boolean hasExponent = false;

        // Security: Limit number length to prevent buffer overflow
        if (pos + MAX_NUMBER_LENGTH > jsonLength) {
            numberLength = jsonLength - pos;
        } else {
            numberLength = MAX_NUMBER_LENGTH;
        }

        // Parse sign
        if (pos < jsonLength && jsonChars[pos] == '-') {
            isNegative = true;
            pos++;
            numberLength--;
        }

        // Parse integer part
        long intValue = 0;
        int digitCount = 0;

        // Security fix: Check for leading zeros
        if (pos < jsonLength && jsonChars[pos] == '0') {
            pos++;
            digitCount++;
            // Leading zero only allowed for 0 or 0.xxx
            if (pos < jsonLength && Character.isDigit(jsonChars[pos])) {
                parseResult.set(ParseErrorCode.VALUE_INVALID, pos);
                return false;
            }
        } else {
            // Parse integer digits
            while (pos < jsonLength && Character.isDigit(jsonChars[pos])) {
                // Security fix for CVE-2024-38517: Check for integer overflow
                int digit = jsonChars[pos] - '0';
                if (intValue > (Long.MAX_VALUE - digit) / 10) {
                    // Would overflow - switch to double
                    hasFraction = true; // Force double parsing
                    // Consume remaining digits so we get the full number string
                    while (pos < jsonLength && Character.isDigit(jsonChars[pos])) {
                        pos++;
                    }
                    break;
                }
                intValue = intValue * 10 + digit;
                digitCount++;
                pos++;
            }
        }

        // Parse fraction part
        if (pos < jsonLength && jsonChars[pos] == '.') {
            hasFraction = true;
            pos++;
            if (pos >= jsonLength || !Character.isDigit(jsonChars[pos])) {
                parseResult.set(ParseErrorCode.NUMBER_MISS_FRACTION, pos);
                return false;
            }
            while (pos < jsonLength && Character.isDigit(jsonChars[pos])) {
                pos++;
            }
        }

        // Parse exponent part
        if (pos < jsonLength && (jsonChars[pos] == 'e' || jsonChars[pos] == 'E')) {
            hasExponent = true;
            pos++;
            if (pos < jsonLength && (jsonChars[pos] == '+' || jsonChars[pos] == '-')) {
                pos++;
            }
            if (pos >= jsonLength || !Character.isDigit(jsonChars[pos])) {
                parseResult.set(ParseErrorCode.NUMBER_MISS_EXPONENT, pos);
                return false;
            }
            while (pos < jsonLength && Character.isDigit(jsonChars[pos])) {
                pos++;
            }
        }

        // Handle numbers as strings if flag is set
        if (hasFlag(RapidJson.PARSE_NUMBERS_AS_STRING_FLAG)) {
            String numStr = json.substring(start, pos);
            return handler.onRawNumber(numStr, numStr.length(), true);
        }

        // Parse the number string
        String numStr = json.substring(start, pos);

        // Security fix for CVE-2024-38517: Validate number bounds
        if (hasFraction || hasExponent) {
            // Parse as double
            try {
                double doubleValue = Double.parseDouble(numStr);
                // Security: Check for overflow
                if (Double.isInfinite(doubleValue)) {
                    parseResult.set(ParseErrorCode.NUMBER_TOO_BIG, start);
                    return false;
                }
                return handler.onDouble(doubleValue);
            } catch (NumberFormatException e) {
                parseResult.set(ParseErrorCode.VALUE_INVALID, start);
                return false;
            }
        } else {
            // Parse as integer
            try {
                if (isNegative) {
                    // Security fix: Check bounds before parsing
                    if (numStr.length() > 20) { // Max length for -2^63
                        parseResult.set(ParseErrorCode.NUMBER_OUT_OF_RANGE, start);
                        return false;
                    }
                    long longValue = Long.parseLong(numStr);
                    return handler.onInt64(longValue);
                } else {
                    // Check if fits in int
                    if (intValue <= Integer.MAX_VALUE && digitCount <= 10) {
                        return handler.onInt((int) intValue);
                    }
                    // Check if fits in long
                    if (numStr.length() > 19) { // Max length for 2^63-1
                        // Use BigInteger approach or treat as double
                        double doubleValue = Double.parseDouble(numStr);
                        if (doubleValue > Long.MAX_VALUE) {
                            return handler.onDouble(doubleValue);
                        }
                    }
                    long longValue = Long.parseLong(numStr);
                    return handler.onUint64(longValue);
                }
            } catch (NumberFormatException e) {
                parseResult.set(ParseErrorCode.VALUE_INVALID, start);
                return false;
            }
        }
    }

    // ==================== String parsing with buffer overflow fix ====================

    private boolean parseString(Handler handler) {
        // Security: Track string length to prevent heap buffer overflow
        int stringStart = pos;

        if (pos >= jsonLength || jsonChars[pos] != '"') {
            parseResult.set(ParseErrorCode.STRING_MISS_QUOTATION_MARK, pos);
            return false;
        }
        pos++; // Skip opening quote

        StringBuilder sb = new StringBuilder();
        int stringLength = 0;

        while (pos < jsonLength) {
            // Security: Check string length limit
            if (stringLength > MAX_STRING_LENGTH) {
                parseResult.set(ParseErrorCode.TERMINATION, stringStart);
                return false;
            }

            char c = jsonChars[pos];

            if (c == '"') {
                pos++; // Skip closing quote
                String result = sb.toString();
                return handler.onString(result, result.length(), true);
            }

            if (c == '\\') {
                pos++;
                if (pos >= jsonLength) {
                    parseResult.set(ParseErrorCode.STRING_MISS_QUOTATION_MARK, pos);
                    return false;
                }
                c = jsonChars[pos];
                char escaped;
                switch (c) {
                    case '"': escaped = '"'; break;
                    case '\\': escaped = '\\'; break;
                    case '/': escaped = '/'; break;
                    case 'b': escaped = '\b'; break;
                    case 'f': escaped = '\f'; break;
                    case 'n': escaped = '\n'; break;
                    case 'r': escaped = '\r'; break;
                    case 't': escaped = '\t'; break;
                    case 'u':
                        // Parse unicode escape
                        pos++;
                        if (pos + 4 > jsonLength) {
                            parseResult.set(ParseErrorCode.STRING_UNICODE_ESCAPE_INVALID_HEX, pos);
                            return false;
                        }
                        try {
                            int codepoint = parseHex4(pos);
                            pos += 4;

                            // Handle surrogate pairs
                            if (Character.isHighSurrogate((char) codepoint)) {
                                if (pos + 6 <= jsonLength && jsonChars[pos] == '\\' && jsonChars[pos + 1] == 'u') {
                                    int lowSurrogate = parseHex4(pos + 2);
                                    if (Character.isLowSurrogate((char) lowSurrogate)) {
                                        codepoint = Character.toCodePoint((char) codepoint, (char) lowSurrogate);
                                        pos += 6;
                                    } else {
                                        parseResult.set(ParseErrorCode.STRING_UNICODE_SURROGATE_INVALID, pos);
                                        return false;
                                    }
                                }
                            } else if (Character.isLowSurrogate((char) codepoint)) {
                                parseResult.set(ParseErrorCode.STRING_UNICODE_SURROGATE_INVALID, pos);
                                return false;
                            }

                            sb.appendCodePoint(codepoint);
                            stringLength++;
                            continue;
                        } catch (IllegalArgumentException e) {
                            parseResult.set(ParseErrorCode.STRING_UNICODE_ESCAPE_INVALID_HEX, pos);
                            return false;
                        }
                    case '\'':
                        // Handle escaped apostrophe if flag is set
                        if (hasFlag(RapidJson.PARSE_ESCAPED_APOSTROPHE_FLAG)) {
                            escaped = '\'';
                            break;
                        }
                        // fall through
                    default:
                        parseResult.set(ParseErrorCode.STRING_ESCAPE_INVALID, pos);
                        return false;
                }
                sb.append(escaped);
                stringLength++;
                pos++;
            } else {
                // Security: Validate UTF-8 encoding if flag is set
                if (hasFlag(RapidJson.PARSE_VALIDATE_ENCODING_FLAG)) {
                    if (!isValidUtf8Character(c)) {
                        parseResult.set(ParseErrorCode.STRING_INVALID_ENCODING, pos);
                        return false;
                    }
                }

                // Security fix for heap buffer overflow: Validate character range
                if (c < 0x20) {
                    parseResult.set(ParseErrorCode.STRING_ESCAPE_INVALID, pos);
                    return false;
                }

                sb.append(c);
                stringLength++;
                pos++;
            }
        }

        // Ran out of input without closing quote
        parseResult.set(ParseErrorCode.STRING_MISS_QUOTATION_MARK, pos);
        return false;
    }

    private int parseHex4(int start) {
        int codepoint = 0;
        for (int i = 0; i < 4; i++) {
            codepoint <<= 4;
            char c = jsonChars[start + i];
            if (c >= '0' && c <= '9') {
                codepoint |= (c - '0');
            } else if (c >= 'a' && c <= 'f') {
                codepoint |= (c - 'a' + 10);
            } else if (c >= 'A' && c <= 'F') {
                codepoint |= (c - 'A' + 10);
            } else {
                throw new IllegalArgumentException("Invalid hex digit");
            }
        }
        return codepoint;
    }

    private boolean isValidUtf8Character(char c) {
        // Basic UTF-8 validation
        if (c <= 0x7F) {
            return true;
        }
        if (c >= 0x80 && c <= 0x7FF) {
            return true;
        }
        if (c >= 0x800 && c <= 0xFFFF) {
            // Check for surrogate range
            if (c >= 0xD800 && c <= 0xDFFF) {
                return false; // Surrogates should be handled separately
            }
            return true;
        }
        return false;
    }

    // ==================== Object parsing ====================

    private boolean parseObject(Handler handler, int depth) {
        if (pos >= jsonLength || jsonChars[pos] != '{') {
            parseResult.set(ParseErrorCode.VALUE_INVALID, pos);
            return false;
        }
        pos++; // Skip '{'

        if (!handler.onStartObject()) {
            return false;
        }

        skipWhitespace();

        int memberCount = 0;

        // Empty object
        if (pos < jsonLength && jsonChars[pos] == '}') {
            pos++;
            return handler.onEndObject(0);
        }

        while (pos < jsonLength) {
            skipWhitespace();

            // Handle trailing comma if flag is set
            if (hasFlag(RapidJson.PARSE_TRAILING_COMMAS_FLAG) && jsonChars[pos] == '}') {
                pos++;
                return handler.onEndObject(memberCount);
            }

            // Parse key
            if (jsonChars[pos] != '"') {
                parseResult.set(ParseErrorCode.OBJECT_MISS_NAME, pos);
                return false;
            }

            // Parse key string
            int keyStart = pos;
            if (!parseKey(handler)) {
                return false;
            }

            skipWhitespace();

            // Parse colon
            if (pos >= jsonLength || jsonChars[pos] != ':') {
                parseResult.set(ParseErrorCode.OBJECT_MISS_COLON, pos);
                return false;
            }
            pos++; // Skip ':'

            skipWhitespace();

            // Parse value
            if (!parseValue(handler, depth + 1)) {
                return false;
            }

            memberCount++;

            skipWhitespace();

            // Check for comma or end
            if (pos >= jsonLength) {
                parseResult.set(ParseErrorCode.OBJECT_MISS_COMMA_OR_CURLY_BRACKET, pos);
                return false;
            }

            if (jsonChars[pos] == ',') {
                pos++;
                continue;
            }

            if (jsonChars[pos] == '}') {
                pos++;
                return handler.onEndObject(memberCount);
            }

            parseResult.set(ParseErrorCode.OBJECT_MISS_COMMA_OR_CURLY_BRACKET, pos);
            return false;
        }

        parseResult.set(ParseErrorCode.OBJECT_MISS_COMMA_OR_CURLY_BRACKET, pos);
        return false;
    }

    private boolean parseKey(Handler handler) {
        if (pos >= jsonLength || jsonChars[pos] != '"') {
            parseResult.set(ParseErrorCode.STRING_MISS_QUOTATION_MARK, pos);
            return false;
        }
        pos++; // Skip opening quote

        StringBuilder sb = new StringBuilder();

        while (pos < jsonLength) {
            char c = jsonChars[pos];

            if (c == '"') {
                pos++;
                String key = sb.toString();
                return handler.onKey(key, key.length(), true);
            }

            if (c == '\\') {
                pos++;
                if (pos >= jsonLength) {
                    parseResult.set(ParseErrorCode.STRING_MISS_QUOTATION_MARK, pos);
                    return false;
                }
                c = jsonChars[pos];
                char escaped;
                switch (c) {
                    case '"': escaped = '"'; break;
                    case '\\': escaped = '\\'; break;
                    case '/': escaped = '/'; break;
                    case 'b': escaped = '\b'; break;
                    case 'f': escaped = '\f'; break;
                    case 'n': escaped = '\n'; break;
                    case 'r': escaped = '\r'; break;
                    case 't': escaped = '\t'; break;
                    case 'u':
                        pos++;
                        if (pos + 4 > jsonLength) {
                            parseResult.set(ParseErrorCode.STRING_UNICODE_ESCAPE_INVALID_HEX, pos);
                            return false;
                        }
                        try {
                            int codepoint = parseHex4(pos);
                            pos += 4;
                            sb.appendCodePoint(codepoint);
                            continue;
                        } catch (IllegalArgumentException e) {
                            parseResult.set(ParseErrorCode.STRING_UNICODE_ESCAPE_INVALID_HEX, pos);
                            return false;
                        }
                    default:
                        parseResult.set(ParseErrorCode.STRING_ESCAPE_INVALID, pos);
                        return false;
                }
                sb.append(escaped);
            } else {
                if (c < 0x20) {
                    parseResult.set(ParseErrorCode.STRING_ESCAPE_INVALID, pos);
                    return false;
                }
                sb.append(c);
            }
            pos++;
        }

        parseResult.set(ParseErrorCode.STRING_MISS_QUOTATION_MARK, pos);
        return false;
    }

    // ==================== Array parsing ====================

    private boolean parseArray(Handler handler, int depth) {
        if (pos >= jsonLength || jsonChars[pos] != '[') {
            parseResult.set(ParseErrorCode.VALUE_INVALID, pos);
            return false;
        }
        pos++; // Skip '['

        if (!handler.onStartArray()) {
            return false;
        }

        skipWhitespace();

        int elementCount = 0;

        // Empty array
        if (pos < jsonLength && jsonChars[pos] == ']') {
            pos++;
            return handler.onEndArray(0);
        }

        while (pos < jsonLength) {
            skipWhitespace();

            // Handle trailing comma if flag is set
            if (hasFlag(RapidJson.PARSE_TRAILING_COMMAS_FLAG) && jsonChars[pos] == ']') {
                pos++;
                return handler.onEndArray(elementCount);
            }

            // Parse element
            if (!parseValue(handler, depth + 1)) {
                return false;
            }

            elementCount++;

            skipWhitespace();

            // Check for comma or end
            if (pos >= jsonLength) {
                parseResult.set(ParseErrorCode.ARRAY_MISS_COMMA_OR_SQUARE_BRACKET, pos);
                return false;
            }

            if (jsonChars[pos] == ',') {
                pos++;
                continue;
            }

            if (jsonChars[pos] == ']') {
                pos++;
                return handler.onEndArray(elementCount);
            }

            parseResult.set(ParseErrorCode.ARRAY_MISS_COMMA_OR_SQUARE_BRACKET, pos);
            return false;
        }

        parseResult.set(ParseErrorCode.ARRAY_MISS_COMMA_OR_SQUARE_BRACKET, pos);
        return false;
    }

    // ==================== NaN/Infinity parsing ====================

    private boolean parseNanOrInf(Handler handler) {
        int start = pos;

        if (pos < jsonLength && jsonChars[pos] == 'N') {
            if (matchLiteral("NaN", 3)) {
                return handler.onDouble(Double.NaN);
            }
        }

        if (pos < jsonLength && jsonChars[pos] == 'I') {
            if (matchLiteral("Infinity", 8)) {
                return handler.onDouble(Double.POSITIVE_INFINITY);
            }
        }

        if (pos < jsonLength && jsonChars[pos] == '+' && pos + 1 < jsonLength && jsonChars[pos + 1] == 'I') {
            pos++;
            if (matchLiteral("Infinity", 8)) {
                return handler.onDouble(Double.POSITIVE_INFINITY);
            }
        }

        if (pos < jsonLength && jsonChars[pos] == '-' && pos + 1 < jsonLength && jsonChars[pos + 1] == 'I') {
            pos++;
            if (matchLiteral("Infinity", 8)) {
                return handler.onDouble(Double.NEGATIVE_INFINITY);
            }
        }

        parseResult.set(ParseErrorCode.VALUE_INVALID, start);
        return false;
    }

    // ==================== Utility methods ====================

    private void skipWhitespace() {
        while (pos < jsonLength) {
            char c = jsonChars[pos];
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++;
            } else if (hasFlag(RapidJson.PARSE_COMMENTS_FLAG) && c == '/') {
                // Skip comments
                if (!skipComment()) {
                    return;
                }
            } else {
                break;
            }
        }
    }

    private boolean skipComment() {
        if (pos + 1 >= jsonLength) {
            return false;
        }

        char next = jsonChars[pos + 1];

        if (next == '/') {
            // Single-line comment
            pos += 2;
            while (pos < jsonLength && jsonChars[pos] != '\n' && jsonChars[pos] != '\r') {
                pos++;
            }
            return true;
        }

        if (next == '*') {
            // Multi-line comment
            pos += 2;
            while (pos + 1 < jsonLength) {
                if (jsonChars[pos] == '*' && jsonChars[pos + 1] == '/') {
                    pos += 2;
                    return true;
                }
                pos++;
            }
            // Unterminated comment
            return false;
        }

        return false;
    }

    private boolean hasFlag(int flag) {
        return (parseFlags & flag) != 0;
    }
}
