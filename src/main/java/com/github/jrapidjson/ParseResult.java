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
 * Result of a JSON parse operation.
 * Contains error code and offset information.
 */
public class ParseResult {

    private ParseErrorCode code;
    private long offset;

    /**
     * Default constructor - no error
     */
    public ParseResult() {
        this.code = ParseErrorCode.NONE;
        this.offset = 0;
    }

    /**
     * Constructor with error code and offset
     */
    public ParseResult(ParseErrorCode code, long offset) {
        this.code = code;
        this.offset = offset;
    }

    /**
     * Get the error code
     */
    public ParseErrorCode getCode() {
        return code;
    }

    /**
     * Set the error code
     */
    public void setCode(ParseErrorCode code) {
        this.code = code;
    }

    /**
     * Get the offset where the error occurred
     */
    public long getOffset() {
        return offset;
    }

    /**
     * Set the offset
     */
    public void setOffset(long offset) {
        this.offset = offset;
    }

    /**
     * Check if parsing was successful (no error)
     */
    public boolean isOk() {
        return code == ParseErrorCode.NONE;
    }

    /**
     * Check if there was an error
     */
    public boolean isError() {
        return code != ParseErrorCode.NONE;
    }

    /**
     * Clear the error state
     */
    public void clear() {
        this.code = ParseErrorCode.NONE;
        this.offset = 0;
    }

    /**
     * Set error code and offset
     */
    public void set(ParseErrorCode code, long offset) {
        this.code = code;
        this.offset = offset;
    }

    /**
     * Get human-readable error message
     */
    public String getErrorMessage() {
        if (isOk()) {
            return "Success";
        }
        return code.getMessage() + " at offset " + offset;
    }

    @Override
    public String toString() {
        return "ParseResult{" +
                "code=" + code +
                ", offset=" + offset +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ParseResult that = (ParseResult) obj;
        return offset == that.offset && code == that.code;
    }

    @Override
    public int hashCode() {
        return 31 * code.hashCode() + (int) (offset ^ (offset >>> 32));
    }
}
