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
 * JSON writer with pretty formatting (indentation).
 * Corresponds to rapidjson::PrettyWriter in the C++ version.
 */
public class PrettyWriter extends Writer {

    private String indentChar;
    private int indentCharCount;
    private int currentIndent;

    /**
     * Constructor with output stream
     */
    public PrettyWriter(OutputStream stream) {
        this(stream, "    ", 1);
    }

    /**
     * Constructor with output stream and indent settings
     */
    public PrettyWriter(OutputStream stream, String indentChar, int indentCharCount) {
        super(stream);
        this.indentChar = indentChar;
        this.indentCharCount = indentCharCount;
        this.currentIndent = 0;
    }

    @Override
    public void reset(OutputStream stream) {
        super.reset(stream);
        this.currentIndent = 0;
    }

    @Override
    protected void writePrefix() {
        if (levelStackSize > 0) {
            int level = levelStack[levelStackSize - 1];
            // If we just wrote a key, don't write comma (value follows key directly)
            if ((level & AFTER_KEY_FLAG) != 0) {
                levelStack[levelStackSize - 1] &= ~AFTER_KEY_FLAG;
                return;
            }
            if ((level & IN_OBJECT_FLAG) != 0) {
                // In object: handled by writeKeyPrefix for keys
                if ((level & FIRST_ENTRY_FLAG) != 0) {
                    levelStack[levelStackSize - 1] &= ~FIRST_ENTRY_FLAG;
                }
                writeNewLine();
            } else if ((level & FIRST_ENTRY_FLAG) != 0) {
                levelStack[levelStackSize - 1] &= ~FIRST_ENTRY_FLAG;
                writeNewLine();
            } else {
                stream.put(',');
                writeNewLine();
            }
        } else if (!hasRoot) {
            hasRoot = true;
        }
    }

    @Override
    protected void writeKeyPrefix() {
        // Called by onKey to write comma before key (if needed)
        if (levelStackSize > 0) {
            int level = levelStack[levelStackSize - 1];
            if ((level & FIRST_ENTRY_FLAG) != 0) {
                levelStack[levelStackSize - 1] &= ~FIRST_ENTRY_FLAG;
                writeNewLine();
            } else {
                stream.put(',');
                writeNewLine();
            }
            // Mark that we just wrote a key, so next value shouldn't write comma
            levelStack[levelStackSize - 1] |= AFTER_KEY_FLAG;
        }
    }

    @Override
    protected void writeKey(String str, int length) {
        writeString(str, length);
        stream.put(':');
        stream.put(' ');
    }

    @Override
    protected void writeStartObject() {
        super.writeStartObject();
        currentIndent += indentCharCount;
    }

    @Override
    protected void writeEndObject() {
        currentIndent -= indentCharCount;
        if ((levelStack[levelStackSize - 1] & FIRST_ENTRY_FLAG) == 0) {
            writeNewLine();
        }
        super.writeEndObject();
    }

    @Override
    protected void writeStartArray() {
        super.writeStartArray();
        currentIndent += indentCharCount;
    }

    @Override
    protected void writeEndArray() {
        currentIndent -= indentCharCount;
        if ((levelStack[levelStackSize - 1] & FIRST_ENTRY_FLAG) == 0) {
            writeNewLine();
        }
        super.writeEndArray();
    }

    /**
     * Write a newline with indentation
     */
    protected void writeNewLine() {
        stream.put('\n');
        writeIndent();
    }

    /**
     * Write current indentation
     */
    protected void writeIndent() {
        for (int i = 0; i < currentIndent; i++) {
            for (int j = 0; j < indentChar.length(); j++) {
                stream.put(indentChar.charAt(j));
            }
        }
    }

    /**
     * Set indent character
     */
    public void setIndent(String indentChar) {
        this.indentChar = indentChar;
    }

    /**
     * Set indent character count
     */
    public void setIndentCharCount(int count) {
        this.indentCharCount = count;
    }
}
