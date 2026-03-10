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
 * JSON Schema draft versions.
 * Corresponds to rapidjson::SchemaDraft in the C++ version.
 */
public enum SchemaDraft {
    DRAFT_UNKNOWN(-1),
    DRAFT_NONE(0),
    DRAFT_03(3),
    DRAFT_MIN(4),
    DRAFT_04(4),
    DRAFT_05(5),
    DRAFT_MAX(5),
    DRAFT_06(6),
    DRAFT_07(7),
    DRAFT_2019_09(8),
    DRAFT_2020_12(9);

    private final int version;

    SchemaDraft(int version) {
        this.version = version;
    }

    public int getVersion() {
        return version;
    }

    public boolean isSupported() {
        return version >= DRAFT_MIN.version && version <= DRAFT_07.version;
    }
}
