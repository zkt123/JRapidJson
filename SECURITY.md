# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 1.0.x   | Supported |

## Security Features

JRapidJson implements multiple security layers to protect against common JSON-based attacks:

### Input Validation

- **Integer Overflow Protection** (CVE-2024-38517)
  - Location: `Reader.java:260-274`
  - Detects overflow before it occurs
  - Automatically switches to double precision for large numbers

- **Buffer Overflow Protection** (Issue #1723)
  - Location: `Reader.java:380-384`, `Reader.java:469-473`
  - String length limit: 100MB
  - Control character validation

- **Deep Nesting Protection**
  - Maximum nesting depth: 1000 levels
  - Prevents stack overflow attacks
  - Location: `Reader.java:135-138`

- **Number Length Limit**
  - Maximum number length: 256 characters
  - Prevents memory exhaustion attacks
  - Location: `Reader.java:44`

### Encoding Validation

- **UTF-8 Validation**
  - Location: `UTF8.java:28-73`
  - Validates all byte sequences
  - Rejects overlong encodings
  - Rejects invalid code points
  - Rejects surrogate ranges in UTF-8

- **Escape Sequence Validation**
  - All escape sequences are validated
  - Invalid unicode escapes are rejected
  - Control characters in strings are rejected

### Security Limits

| Limit | Value | Purpose |
|-------|-------|---------|
| Max nesting depth | 1000 | Prevent stack overflow |
| Max string length | 100MB | Prevent memory exhaustion |
| Max number length | 256 chars | Prevent parsing attacks |

## Fixed CVEs

### CVE-2024-38517: Integer Underflow in ParseNumber

**Severity**: High
**Status**: Fixed
**Location**: `Reader.java:260-274`

**Description**: Integer underflow vulnerability when parsing very large numbers.

**Fix**: Added overflow detection before arithmetic operations:
```java
// Security fix for CVE-2024-38517: Check for integer overflow
int digit = jsonChars[pos] - '0';
if (intValue > (Long.MAX_VALUE - digit) / 10) {
    // Would overflow - switch to double
    hasFraction = true;
    // Consume remaining digits
    while (pos < jsonLength && Character.isDigit(jsonChars[pos])) {
        pos++;
    }
    break;
}
```

### Heap Buffer Overflow (#1723)

**Severity**: High
**Status**: Fixed
**Location**: `Reader.java:380-384`, `Reader.java:469-473`

**Description**: Heap buffer overflow when processing malformed strings.

**Fix**: Added string length limits and control character validation:
```java
// Security: Check string length limit
if (stringLength > MAX_STRING_LENGTH) {
    parseResult.set(ParseErrorCode.TERMINATION, stringStart);
    return false;
}

// Security fix for heap buffer overflow: Validate character range
if (c < 0x20) {
    parseResult.set(ParseErrorCode.STRING_ESCAPE_INVALID, pos);
    return false;
}
```

## Reporting a Vulnerability

If you discover a security vulnerability, please report it responsibly:

1. **Email**: Create an issue on GitHub with the tag `security`
2. **Response Time**: We aim to respond within 48 hours
3. **Disclosure**: Please do not publicly disclose the vulnerability until a fix is available

### What to Include

- Description of the vulnerability
- Steps to reproduce
- Potential impact
- Suggested fix (if available)

### What to Expect

1. Acknowledgment within 48 hours
2. Initial assessment within 1 week
3. Regular updates on progress
4. Credit in the security advisory (if desired)

## Security Best Practices

### For Library Users

1. **Always validate input** before parsing untrusted JSON
2. **Use the SAX API** for large documents to limit memory usage
3. **Handle parse errors** gracefully
4. **Keep the library updated** to the latest version

### Example: Safe Parsing

```java
Document doc = new Document();
doc.parse(untrustedJson);

if (doc.hasParseError()) {
    // Handle error - do not proceed
    throw new IllegalArgumentException("Invalid JSON: " + doc.getErrorMessage());
}

// Safe to use the document
```

### Example: Safe SAX Parsing

```java
Reader reader = new Reader();
SafeHandler handler = new SafeHandler();
ParseResult result = reader.parse(untrustedJson, handler);

if (!result.isOk()) {
    // Handle error
    throw new IllegalArgumentException("Parse failed: " + result.getCode());
}
```

## Security Testing

We use the following security testing approaches:

1. **Static Analysis**: CodeQL, SpotBugs
2. **Fuzz Testing**: Property-based testing with random JSON
3. **Boundary Testing**: Edge cases for all input limits
4. **Regression Testing**: Tests for all fixed CVEs

## Changelog

| Date | Version | Change |
|------|---------|--------|
| 2026-03-10 | 1.0.0 | Initial security policy document |
