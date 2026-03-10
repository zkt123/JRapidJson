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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * File write stream for writing JSON to files.
 * Corresponds to rapidjson::FileWriteStream in the C++ version.
 */
public class FileWriteStream implements com.github.rapidjson.OutputStream {

    private final OutputStreamWriter writer;
    private final File file;

    /**
     * Constructor with file path
     */
    public FileWriteStream(String filename) throws IOException {
        this(new File(filename));
    }

    /**
     * Constructor with file
     */
    public FileWriteStream(File file) throws IOException {
        this.file = file;
        this.writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
    }

    /**
     * Constructor with OutputStream
     */
    public FileWriteStream(java.io.OutputStream os) {
        this.file = null;
        this.writer = new OutputStreamWriter(os, StandardCharsets.UTF_8);
    }

    @Override
    public void put(char c) {
        try {
            writer.write(c);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write to file", e);
        }
    }

    @Override
    public void flush() {
        try {
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException("Failed to flush file", e);
        }
    }

    /**
     * Write a string
     */
    public void write(String str) {
        try {
            writer.write(str);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write to file", e);
        }
    }

    /**
     * Write a line
     */
    public void writeLine(String str) {
        try {
            writer.write(str);
            writer.write("\n");
        } catch (IOException e) {
            throw new RuntimeException("Failed to write to file", e);
        }
    }

    /**
     * Close the stream
     */
    public void close() {
        try {
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException("Failed to close file", e);
        }
    }

    /**
     * Get the underlying file
     */
    public File getFile() {
        return file;
    }
}
