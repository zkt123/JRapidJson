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

package com.github.jrapidjson.encoding;

import java.nio.charset.Charset;

/**
 * Encoding types supported by RapidJSON.
 * Corresponds to rapidjson::Encoding in the C++ version.
 */
public enum Encoding {
    UTF_8("UTF-8"),
    UTF_16LE("UTF-16LE"),
    UTF_16BE("UTF-16BE"),
    UTF_32LE("UTF-32LE"),
    UTF_32BE("UTF-32BE"),
    ASCII("US-ASCII");

    private final String charsetName;

    Encoding(String charsetName) {
        this.charsetName = charsetName;
    }

    /**
     * Get the Java Charset for this encoding
     */
    public Charset getCharset() {
        return Charset.forName(charsetName);
    }

    /**
     * Get the charset name
     */
    public String getCharsetName() {
        return charsetName;
    }
}
