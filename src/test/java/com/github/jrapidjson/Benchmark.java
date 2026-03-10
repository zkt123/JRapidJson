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

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import java.util.concurrent.TimeUnit;

/**
 * JMH Performance Benchmarks for RapidJSON Java.
 *
 * To run benchmarks:
 * mvn clean install
 * java -jar target/benchmarks.jar -i 5 -f 2 -wf 1
 *
 * Or run individual benchmark:
 * java -jar target/benchmarks.jar "parseSmallJson" -i 5 -f 2
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
@State(Scope.Benchmark)
public class Benchmark {

    // Sample JSON strings of different sizes
    @Param({"small", "medium", "large"})
    public String jsonSize;

    private String smallJson;
    private String mediumJson;
    private String largeJson;
    private String currentJson;

    @Setup
    public void setup() {
        // Small JSON: ~50 bytes
        smallJson = "{\"name\":\"John\",\"age\":30,\"active\":true}";

        // Medium JSON: ~500 bytes
        StringBuilder sb = new StringBuilder();
        sb.append("{\"users\":[");
        for (int i = 0; i < 10; i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"id\":").append(i)
              .append(",\"name\":\"User ").append(i).append("\"")
              .append(",\"email\":\"user").append(i).append("@example.com\"")
              .append(",\"score\":").append(i * 10.5)
              .append("}");
        }
        sb.append("],\"total\":100,\"success\":true}");
        mediumJson = sb.toString();

        // Large JSON: ~5KB
        sb = new StringBuilder();
        sb.append("{\"data\":{");
        sb.append("\"users\":[");
        for (int i = 0; i < 50; i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"id\":").append(i)
              .append(",\"name\":\"User ").append(i).append("\"")
              .append(",\"profile\":{\"age\":").append(20 + i % 50)
              .append(",\"city\":\"City ").append(i % 10).append("\"")
              .append(",\"active\":").append(i % 2 == 0).append("}")
              .append("}");
        }
        sb.append("],\"items\":[");
        for (int i = 0; i < 20; i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"id\":").append(i)
              .append(",\"name\":\"Item ").append(i).append("\"")
              .append(",\"tags\":[\"tag1\",\"tag2\",\"tag3\"]")
              .append("}");
        }
        sb.append("]},\"metadata\":{\"count\":70,\"version\":\"1.0\"}}");
        largeJson = sb.toString();

        // Select current JSON based on parameter
        switch (jsonSize) {
            case "small": currentJson = smallJson; break;
            case "medium": currentJson = mediumJson; break;
            case "large": currentJson = largeJson; break;
            default: currentJson = smallJson;
        }
    }

    // ==================== Parsing Benchmarks ====================

    /**
     * Benchmark: Parse JSON string to DOM
     */
    @Benchmark
    public void parse(Blackhole bh) {
        Document doc = new Document();
        doc.parse(currentJson);
        bh.consume(doc);
    }

    /**
     * Benchmark: Parse and access values
     */
    @Benchmark
    public void parseAndAccess(Blackhole bh) {
        Document doc = new Document();
        doc.parse(currentJson);

        if (!doc.hasParseError()) {
            if (doc.hasMember("name")) {
                bh.consume(doc.get("name").getString());
            }
            if (doc.hasMember("users")) {
                Value users = doc.get("users");
                bh.consume(users.getSize());
            }
            if (doc.hasMember("total")) {
                bh.consume(doc.get("total").getInt());
            }
        }
        bh.consume(doc);
    }

    // ==================== Stringify Benchmarks ====================

    /**
     * Benchmark: Convert DOM to compact JSON string
     */
    @Benchmark
    public void stringify(Blackhole bh) {
        Document doc = new Document();
        doc.parse(currentJson);
        String result = RapidJson.stringify(doc);
        bh.consume(result);
    }

    /**
     * Benchmark: Convert DOM to pretty-printed JSON string
     */
    @Benchmark
    public void stringifyPretty(Blackhole bh) {
        Document doc = new Document();
        doc.parse(currentJson);
        String result = RapidJson.stringifyPretty(doc);
        bh.consume(result);
    }

    // ==================== Round-trip Benchmarks ====================

    /**
     * Benchmark: Parse then stringify (round-trip)
     */
    @Benchmark
    public void roundTrip(Blackhole bh) {
        Document doc = new Document();
        doc.parse(currentJson);
        String output = RapidJson.stringify(doc);
        bh.consume(output);
    }

    // ==================== JSON Pointer Benchmarks ====================

    /**
     * Benchmark: JSON Pointer lookup
     */
    @Benchmark
    public void jsonPointerLookup(Blackhole bh) {
        Document doc = new Document();
        doc.parse(currentJson);

        JsonPointer pointer = new JsonPointer("/name");
        Value result = pointer.get(doc);
        bh.consume(result);
    }

    // ==================== SAX Parsing Benchmarks ====================

    /**
     * Benchmark: SAX-style parsing with handler
     */
    @Benchmark
    public void saxParse(Blackhole bh) {
        CountingHandler handler = new CountingHandler();
        Reader reader = new Reader();
        reader.parse(currentJson, handler);
        bh.consume(handler.count);
    }

    /**
     * Simple handler that counts events
     */
    private static class CountingHandler extends BaseHandler {
        int count = 0;

        @Override
        public boolean onNull() {
            count++;
            return true;
        }

        @Override
        public boolean onBool(boolean value) {
            count++;
            return true;
        }

        @Override
        public boolean onInt(int value) {
            count++;
            return true;
        }

        @Override
        public boolean onDouble(double value) {
            count++;
            return true;
        }

        @Override
        public boolean onString(String str, int length, boolean copy) {
            count++;
            return true;
        }

        @Override
        public boolean onKey(String str, int length, boolean copy) {
            count++;
            return true;
        }
    }
}
