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

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * URI parsing and resolution for JSON Schema.
 * Corresponds to rapidjson::GenericUri in the C++ version.
 */
public class Uri {

    private String scheme;
    private String authority;
    private String path;
    private String query;
    private String fragment;
    private String baseUri;
    private String uriString;

    /**
     * Default constructor - empty URI
     */
    public Uri() {
        this.scheme = null;
        this.authority = null;
        this.path = null;
        this.query = null;
        this.fragment = null;
        this.baseUri = null;
        this.uriString = "";
    }

    /**
     * Constructor from URI string
     */
    public Uri(String uri) {
        parse(uri != null ? uri : "");
    }

    /**
     * Constructor from URI string with base
     */
    public Uri(String uri, String base) {
        parse(uri != null ? uri : "");
        if (base != null && !base.isEmpty()) {
            Uri baseUri = new Uri(base);
            resolve(baseUri);
        }
    }

    /**
     * Copy constructor
     */
    public Uri(Uri other) {
        this.scheme = other.scheme;
        this.authority = other.authority;
        this.path = other.path;
        this.query = other.query;
        this.fragment = other.fragment;
        this.baseUri = other.baseUri;
        this.uriString = other.uriString;
    }

    private void parse(String uri) {
        this.uriString = uri;
        this.scheme = null;
        this.authority = null;
        this.path = null;
        this.query = null;
        this.fragment = null;

        if (uri == null || uri.isEmpty()) {
            return;
        }

        int pos = 0;
        int len = uri.length();

        // Parse scheme
        int schemeEnd = uri.indexOf(':');
        if (schemeEnd > 0) {
            // Check if it looks like a scheme (letters, digits, +, -, .)
            String potentialScheme = uri.substring(0, schemeEnd);
            if (isValidScheme(potentialScheme)) {
                scheme = uri.substring(0, schemeEnd + 1); // Include ':'
                pos = schemeEnd + 1;
            }
        }

        // Parse authority
        if (pos + 1 < len && uri.charAt(pos) == '/' && uri.charAt(pos + 1) == '/') {
            int authorityStart = pos;
            pos += 2;
            int authorityEnd = pos;
            while (authorityEnd < len && uri.charAt(authorityEnd) != '/' &&
                   uri.charAt(authorityEnd) != '?' && uri.charAt(authorityEnd) != '#') {
                authorityEnd++;
            }
            authority = uri.substring(authorityStart, authorityEnd); // Include '//'
            pos = authorityEnd;
        }

        // Parse path
        int pathEnd = pos;
        while (pathEnd < len && uri.charAt(pathEnd) != '?' && uri.charAt(pathEnd) != '#') {
            pathEnd++;
        }
        if (pathEnd > pos) {
            path = uri.substring(pos, pathEnd);
        }
        pos = pathEnd;

        // Parse query
        if (pos < len && uri.charAt(pos) == '?') {
            int queryEnd = pos;
            while (queryEnd < len && uri.charAt(queryEnd) != '#') {
                queryEnd++;
            }
            query = uri.substring(pos, queryEnd); // Include '?'
            pos = queryEnd;
        }

        // Parse fragment
        if (pos < len && uri.charAt(pos) == '#') {
            fragment = uri.substring(pos); // Include '#'
        }

        // Set baseUri (URI without fragment)
        this.baseUri = getUriWithoutFragment();
    }

    private boolean isValidScheme(String scheme) {
        if (scheme.isEmpty()) return false;
        char first = scheme.charAt(0);
        if (!Character.isLetter(first)) return false;
        for (int i = 1; i < scheme.length(); i++) {
            char c = scheme.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '+' && c != '-' && c != '.') {
                return false;
            }
        }
        return true;
    }

    /**
     * Resolve this URI against a base URI
     */
    public Uri resolve(Uri base) {
        if (base == null) return this;

        // If this URI has a scheme, it's already absolute
        if (scheme != null && !scheme.isEmpty()) {
            return this;
        }

        // Copy scheme from base
        scheme = base.scheme;

        if (authority == null || authority.isEmpty()) {
            // No authority - inherit from base
            authority = base.authority;

            if (path == null || path.isEmpty()) {
                // No path - inherit from base
                path = base.path;

                if (query == null || query.isEmpty()) {
                    // No query - inherit from base
                    query = base.query;
                }
            } else {
                // Relative path - resolve against base
                if (!path.startsWith("/")) {
                    path = resolvePath(base.path, path);
                }
            }
        }

        // Fragment is always from the reference
        updateUriString();
        this.baseUri = getUriWithoutFragment();
        return this;
    }

    private String resolvePath(String basePath, String relativePath) {
        if (basePath == null || basePath.isEmpty()) {
            return relativePath;
        }

        // Find the last slash in base path
        int lastSlash = basePath.lastIndexOf('/');
        if (lastSlash < 0) {
            return relativePath;
        }

        // Combine base path (up to last slash) with relative path
        String combined = basePath.substring(0, lastSlash + 1) + relativePath;

        // Normalize: remove . and .. segments
        return normalizePath(combined);
    }

    private String normalizePath(String path) {
        boolean hasTrailingSlash = path.endsWith("/") || path.endsWith("/.") || path.endsWith("/..");
        String[] segments = path.split("/");
        java.util.Stack<String> stack = new java.util.Stack<>();

        for (String segment : segments) {
            if (segment.equals(".") || segment.isEmpty()) {
                // Skip
            } else if (segment.equals("..")) {
                if (!stack.isEmpty() && !stack.peek().equals("..")) {
                    stack.pop();
                }
            } else {
                stack.push(segment);
            }
        }

        StringBuilder result = new StringBuilder();
        for (String segment : stack) {
            if (result.length() > 0 || path.startsWith("/")) {
                result.append("/");
            }
            result.append(segment);
        }

        // Preserve trailing slash if original had it (ends with /, /., or /..)
        if (hasTrailingSlash && result.length() > 0 && result.charAt(result.length() - 1) != '/') {
            result.append("/");
        }

        return result.length() > 0 ? result.toString() : (hasTrailingSlash ? "/" : "");
    }

    private void updateUriString() {
        StringBuilder sb = new StringBuilder();
        if (scheme != null && !scheme.isEmpty()) {
            sb.append(scheme);
        }
        if (authority != null && !authority.isEmpty()) {
            sb.append(authority);
        }
        if (path != null && !path.isEmpty()) {
            sb.append(path);
        }
        if (query != null && !query.isEmpty()) {
            sb.append(query);
        }
        if (fragment != null && !fragment.isEmpty()) {
            sb.append(fragment);
        }
        uriString = sb.toString();
    }

    // ==================== Getters ====================

    public String getScheme() {
        return scheme;
    }

    public String getAuthority() {
        return authority;
    }

    public String getPath() {
        return path;
    }

    public String getQuery() {
        return query;
    }

    public String getFragment() {
        return fragment;
    }

    public String getBaseUri() {
        return baseUri;
    }

    // Aliases for compatibility with test
    public String getAuth() {
        return getAuthority();
    }

    public String getBase() {
        return getBaseUri();
    }

    /**
     * Match this URI against another (full match including fragment)
     */
    public boolean match(Uri other) {
        if (other == null) return false;
        return toString().equals(other.toString());
    }

    /**
     * Match base URI (without fragment)
     */
    public boolean matchBase(Uri other) {
        if (other == null) return false;
        String thisBase = getBaseUri();
        String otherBase = other.getBaseUri();
        if (thisBase == null && otherBase == null) return true;
        if (thisBase == null || otherBase == null) return false;
        return thisBase.equals(otherBase);
    }

    // ==================== Setters ====================

    public void setScheme(String scheme) {
        this.scheme = scheme != null && !scheme.isEmpty() ? scheme : null;
        updateUriString();
    }

    public void setAuthority(String authority) {
        this.authority = authority != null && !authority.isEmpty() ? authority : null;
        updateUriString();
    }

    public void setPath(String path) {
        this.path = path != null && !path.isEmpty() ? path : null;
        updateUriString();
    }

    public void setQuery(String query) {
        this.query = query != null && !query.isEmpty() ? query : null;
        updateUriString();
    }

    public void setFragment(String fragment) {
        this.fragment = fragment != null && !fragment.isEmpty() ? fragment : null;
        updateUriString();
    }

    // ==================== Utility methods ====================

    /**
     * Check if this is an absolute URI
     */
    public boolean isAbsolute() {
        return scheme != null && !scheme.isEmpty();
    }

    /**
     * Check if URI is empty
     */
    public boolean isEmpty() {
        return uriString.isEmpty();
    }

    /**
     * Get the full URI string
     */
    @Override
    public String toString() {
        return uriString;
    }

    /**
     * Get URI without fragment
     */
    public String getUriWithoutFragment() {
        StringBuilder sb = new StringBuilder();
        if (scheme != null && !scheme.isEmpty()) {
            sb.append(scheme);
        }
        if (authority != null && !authority.isEmpty()) {
            sb.append(authority);
        }
        if (path != null && !path.isEmpty()) {
            sb.append(path);
        }
        if (query != null && !query.isEmpty()) {
            sb.append(query);
        }
        String result = sb.toString();
        // Return null for empty or query-only URIs (no scheme, authority, or path)
        if (result.isEmpty() || result.startsWith("?")) {
            return null;
        }
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Uri other = (Uri) obj;
        return uriString.equals(other.uriString);
    }

    @Override
    public int hashCode() {
        return uriString.hashCode();
    }
}
