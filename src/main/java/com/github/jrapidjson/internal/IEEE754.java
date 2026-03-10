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

package com.github.jrapidjson.internal;

/**
 * IEEE 754 double precision floating point utilities.
 * Provides low-level operations on IEEE 754 double format.
 * Corresponds to rapidjson::internal::Double in the C++ version.
 */
public class IEEE754 {

    // IEEE 754 double precision constants
    public static final int SIGNIFICAND_SIZE = 52;
    public static final int EXPONENT_SIZE = 11;
    public static final int EXPONENT_BIAS = 1023;
    public static final int MAX_EXPONENT = 2047;
    public static final int MIN_EXPONENT = -1022;
    public static final int DENORMAL_EXPONENT = MIN_EXPONENT + 1;

    public static final long SIGN_MASK = 0x8000000000000000L;
    public static final long EXPONENT_MASK = 0x7FF0000000000000L;
    public static final long SIGNIFICAND_MASK = 0x000FFFFFFFFFFFFFL;
    public static final long HIDDEN_BIT = 0x0010000000000000L;

    private double value;
    private long bits;

    /**
     * Default constructor
     */
    public IEEE754() {
        this.value = 0.0;
        this.bits = 0L;
    }

    /**
     * Constructor from double value
     */
    public IEEE754(double value) {
        this.value = value;
        this.bits = Double.doubleToRawLongBits(value);
    }

    /**
     * Constructor from raw bits
     */
    public IEEE754(long bits) {
        this.bits = bits;
        this.value = Double.longBitsToDouble(bits);
    }

    /**
     * Get the double value
     */
    public double getValue() {
        return value;
    }

    /**
     * Get the raw bits representation
     */
    public long getBits() {
        return bits;
    }

    /**
     * Get the next positive double (smallest value greater than this)
     */
    public double nextPositiveDouble() {
        if (isNegative()) {
            return 0.0;
        }
        return new IEEE754(bits + 1).getValue();
    }

    /**
     * Get the previous positive double (largest value less than this)
     */
    public double previousPositiveDouble() {
        if (bits == 0 || isNegative()) {
            return 0.0;
        }
        return new IEEE754(bits - 1).getValue();
    }

    /**
     * Check if the value is negative
     */
    public boolean isNegative() {
        return (bits & SIGN_MASK) != 0;
    }

    /**
     * Get the sign (true for negative, false for positive)
     */
    public boolean getSign() {
        return isNegative();
    }

    /**
     * Get the significand (mantissa)
     */
    public long getSignificand() {
        return bits & SIGNIFICAND_MASK;
    }

    /**
     * Get the unbiased exponent
     */
    public int getExponent() {
        return (int) ((bits & EXPONENT_MASK) >>> SIGNIFICAND_SIZE) - EXPONENT_BIAS;
    }

    /**
     * Check if the value is NaN
     */
    public boolean isNaN() {
        return (bits & EXPONENT_MASK) == EXPONENT_MASK && getSignificand() != 0;
    }

    /**
     * Check if the value is Infinity
     */
    public boolean isInfinite() {
        return (bits & EXPONENT_MASK) == EXPONENT_MASK && getSignificand() == 0;
    }

    /**
     * Check if the value is NaN or Infinity
     */
    public boolean isNaNOrInfinite() {
        return (bits & EXPONENT_MASK) == EXPONENT_MASK;
    }

    /**
     * Check if the value is normal (not denormal, zero, or special)
     */
    public boolean isNormal() {
        long exp = bits & EXPONENT_MASK;
        return exp != 0 && exp != EXPONENT_MASK;
    }

    /**
     * Check if the value is denormal
     */
    public boolean isDenormal() {
        long exp = bits & EXPONENT_MASK;
        return exp == 0 && getSignificand() != 0;
    }

    /**
     * Check if the value is zero
     */
    public boolean isZero() {
        return (bits & (EXPONENT_MASK | SIGNIFICAND_MASK)) == 0;
    }

    /**
     * Get the integer significand (with hidden bit for normal numbers)
     */
    public long getIntegerSignificand() {
        if (isNormal()) {
            return getSignificand() | HIDDEN_BIT;
        }
        return getSignificand();
    }

    /**
     * Get the integer exponent (exponent - significand size)
     */
    public int getIntegerExponent() {
        int exp = isNormal() ? getExponent() : DENORMAL_EXPONENT;
        return exp - SIGNIFICAND_SIZE;
    }

    /**
     * Get the biased representation
     */
    public long toBias() {
        if (isNegative()) {
            return ~bits + 1;
        }
        return bits | SIGN_MASK;
    }

    /**
     * Get effective significand size for a given order
     */
    public static int getEffectiveSignificandSize(int order) {
        if (order >= -1021) {
            return SIGNIFICAND_SIZE;
        }
        return Math.min(SIGNIFICAND_SIZE + order + 1022, 1);
    }

    /**
     * Create a normalized IEEE754 from this value
     */
    public IEEE754 normalize() {
        if (isZero() || isNaNOrInfinite()) {
            return new IEEE754(value);
        }

        long f = getIntegerSignificand();
        int e = getIntegerExponent();

        // Normalize: shift significand left until MSB is set
        while ((f & HIDDEN_BIT) == 0) {
            f <<= 1;
            e--;
        }

        return new IEEE754(Double.longBitsToDouble(
                (isNegative() ? SIGN_MASK : 0) |
                ((long) (e + EXPONENT_BIAS) << SIGNIFICAND_SIZE) |
                (f & SIGNIFICAND_MASK)
        ));
    }

    /**
     * Create a denormalized IEEE754 for subnormal numbers
     */
    public IEEE754 denormalize() {
        if (isZero() || isNaNOrInfinite() || !isDenormal()) {
            return new IEEE754(value);
        }

        // Already denormal
        return new IEEE754(value);
    }

    /**
     * Convert to string representation
     */
    @Override
    public String toString() {
        if (isNaN()) return "NaN";
        if (isInfinite()) return isNegative() ? "-Infinity" : "Infinity";
        if (isZero()) return isNegative() ? "-0.0" : "0.0";
        return Double.toString(value);
    }

    /**
     * Check equality
     */
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof IEEE754)) return false;
        IEEE754 other = (IEEE754) obj;
        return bits == other.bits;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(bits);
    }

    /**
     * Static method to check if a double is NaN
     */
    public static boolean isNaN(double value) {
        return new IEEE754(value).isNaN();
    }

    /**
     * Static method to check if a double is Infinity
     */
    public static boolean isInfinite(double value) {
        return new IEEE754(value).isInfinite();
    }

    /**
     * Static method to check if a double is normal
     */
    public static boolean isNormal(double value) {
        return new IEEE754(value).isNormal();
    }

    /**
     * Static method to get the exponent of a double
     */
    public static int getExponent(double value) {
        return new IEEE754(value).getExponent();
    }

    /**
     * Static method to get the significand of a double
     */
    public static long getSignificand(double value) {
        return new IEEE754(value).getSignificand();
    }
}
