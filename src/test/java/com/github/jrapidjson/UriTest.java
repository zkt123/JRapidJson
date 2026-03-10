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

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for Uri class.
 * Based on RapidJSON's uritest.cpp
 */
public class UriTest {

    @Test
    public void testDefaultConstructor() {
        Uri u = new Uri();
        assertNull(u.getScheme());
        assertNull(u.getAuth());
        assertNull(u.getPath());
        assertNull(u.getQuery());
        assertNull(u.getFragment());
    }

    @Test
    public void testParseFullUri() {
        Uri u = new Uri("http://auth/path/xxx?query#frag");

        assertEquals("http:", u.getScheme());
        assertEquals("//auth", u.getAuth());
        assertEquals("/path/xxx", u.getPath());
        assertEquals("http://auth/path/xxx?query", u.getBase());
        assertEquals("?query", u.getQuery());
        assertEquals("#frag", u.getFragment());
        assertEquals("http://auth/path/xxx?query#frag", u.toString());
    }

    @Test
    public void testParseUrn() {
        Uri u = new Uri("urn:uuid:ee564b8a-7a87-4125-8c96-e9f123d6766f");

        assertEquals("urn:", u.getScheme());
        assertNull(u.getAuth());
        assertEquals("uuid:ee564b8a-7a87-4125-8c96-e9f123d6766f", u.getPath());
        assertEquals("urn:uuid:ee564b8a-7a87-4125-8c96-e9f123d6766f", u.getBase());
        assertNull(u.getQuery());
        assertNull(u.getFragment());
    }

    @Test
    public void testParseEmpty() {
        Uri u = new Uri("");

        assertNull(u.getScheme());
        assertNull(u.getAuth());
        assertNull(u.getPath());
        assertNull(u.getBase());
        assertNull(u.getQuery());
        assertNull(u.getFragment());
    }

    @Test
    public void testParseWithTrailingSlash() {
        Uri u = new Uri("http://auth/");

        assertEquals("http:", u.getScheme());
        assertEquals("//auth", u.getAuth());
        assertEquals("/", u.getPath());
        assertEquals("http://auth/", u.getBase());
        assertNull(u.getQuery());
        assertNull(u.getFragment());
    }

    @Test
    public void testParsePathOnly() {
        Uri u = new Uri("/path/sub");

        assertNull(u.getScheme());
        assertNull(u.getAuth());
        assertEquals("/path/sub", u.getPath());
        assertEquals("/path/sub", u.getBase());
        assertNull(u.getQuery());
        assertNull(u.getFragment());
    }

    @Test
    public void testParseFragmentOnly() {
        Uri u = new Uri("#frag/stuff");

        assertNull(u.getScheme());
        assertNull(u.getAuth());
        assertNull(u.getPath());
        assertNull(u.getBase());
        assertNull(u.getQuery());
        assertEquals("#frag/stuff", u.getFragment());
    }

    @Test
    public void testParseWithFragmentNoPath() {
        Uri u = new Uri("http://auth#frag/stuff");

        assertEquals("http:", u.getScheme());
        assertEquals("//auth", u.getAuth());
        assertNull(u.getPath());
        assertEquals("http://auth", u.getBase());
        assertNull(u.getQuery());
        assertEquals("#frag/stuff", u.getFragment());
    }

    @Test
    public void testParseIncompleteAuth() {
        // Incomplete auth treated as path
        Uri u = new Uri("http:/");

        assertEquals("http:", u.getScheme());
        assertNull(u.getAuth());
        assertEquals("/", u.getPath());
        assertEquals("http:/", u.getBase());
    }

    @Test
    public void testParseQueryOnly() {
        Uri u = new Uri("?query=value");

        assertNull(u.getScheme());
        assertNull(u.getAuth());
        assertNull(u.getPath());
        assertNull(u.getBase());
        assertEquals("?query=value", u.getQuery());
        assertNull(u.getFragment());
    }

    // Resolve tests - from RFC 3986 examples

    @Test
    public void testResolveFullUri() {
        Uri base = new Uri("http://auth/path/#frag");
        Uri ref = new Uri("http://newauth/newpath#newfrag");

        Uri resolved = ref.resolve(base);
        assertEquals("http://newauth/newpath#newfrag", resolved.toString());
    }

    @Test
    public void testResolveAlternateScheme() {
        Uri base = new Uri("http://auth/path/#frag");
        Uri ref = new Uri("urn:uuid:ee564b8a-7a87-4125-8c96-e9f123d6766f");

        Uri resolved = ref.resolve(base);
        assertEquals("urn:uuid:ee564b8a-7a87-4125-8c96-e9f123d6766f", resolved.toString());
    }

    @Test
    public void testResolveAbsolutePath() {
        Uri base = new Uri("http://auth/path/#");
        Uri ref = new Uri("/newpath#newfrag");

        Uri resolved = ref.resolve(base);
        assertEquals("http://auth/newpath#newfrag", resolved.toString());
    }

    @Test
    public void testResolveRelativePath() {
        Uri base = new Uri("http://auth/path/file.json#frag");
        Uri ref = new Uri("newfile.json#");

        Uri resolved = ref.resolve(base);
        assertEquals("http://auth/path/newfile.json#", resolved.toString());
    }

    @Test
    public void testResolveFragment() {
        Uri base = new Uri("#frag/stuff");
        Uri ref = new Uri("#newfrag/newstuff");

        Uri resolved = ref.resolve(base);
        assertEquals("#newfrag/newstuff", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_g() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("g");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/b/c/g", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_gSlash() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("g/");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/b/c/g/", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_absolutePath() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("/g");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/g", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_schemeRelative() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("//g");
        Uri resolved = ref.resolve(base);
        assertEquals("http://g", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_query() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("?y");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/b/c/d;p?y", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_fragment() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("#s");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/b/c/d;p?q#s", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_current() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/b/c/d;p?q", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_parent() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("../g");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/b/g", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_grandparent() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("../../g");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/g", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_dot() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri(".");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/b/c/", resolved.toString());
    }

    @Test
    public void testResolveRfc3986_dotdot() {
        Uri base = new Uri("http://a/b/c/d;p?q");
        Uri ref = new Uri("..");
        Uri resolved = ref.resolve(base);
        assertEquals("http://a/b/", resolved.toString());
    }

    // Equals tests

    @Test
    public void testEquals() {
        Uri a = new Uri("http://a/a#a");
        Uri b = new Uri("http://a/a#b");
        Uri c = new Uri("http://a/a#a");

        assertEquals(a, c);
        assertNotEquals(a, b);
    }

    @Test
    public void testHashCode() {
        Uri a = new Uri("http://a/a#a");
        Uri c = new Uri("http://a/a#a");

        assertEquals(a.hashCode(), c.hashCode());
    }

    // Match tests

    @Test
    public void testMatch() {
        Uri a = new Uri("http://a/a#a");
        Uri b = new Uri("http://a/a#b");
        Uri c = new Uri("http://a/a#a");

        assertTrue(a.match(c));
        assertFalse(a.match(b));
        assertTrue(a.matchBase(b)); // Base URI same
    }

    @Test
    public void testMatchNull() {
        Uri a = new Uri("http://a/a#a");
        Uri empty = new Uri();

        assertFalse(a.match(empty));
        assertFalse(empty.match(a));
    }

    // Copy constructor

    @Test
    public void testCopyConstructor() {
        Uri u1 = new Uri("http://auth/path/xxx?query#frag");
        Uri u2 = new Uri(u1);

        assertEquals(u1, u2);
        assertEquals(u1.toString(), u2.toString());
    }

    // Components

    @Test
    public void testGetSchemeOnly() {
        Uri u = new Uri("http://host/path");
        assertEquals("http:", u.getScheme());
    }

    @Test
    public void testGetFragment() {
        Uri u = new Uri("http://host/path#fragment");
        assertEquals("#fragment", u.getFragment());
    }

    @Test
    public void testGetQuery() {
        Uri u = new Uri("http://host/path?query=value");
        assertEquals("?query=value", u.getQuery());
    }

    @Test
    public void testGetAuth() {
        Uri u = new Uri("http://user@host:8080/path");
        assertEquals("//user@host:8080", u.getAuth());
    }
}
