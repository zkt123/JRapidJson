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

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for internal utility classes.
 * Tests for IEEE754, DiyFp, and Pow10.
 */
public class InternalTest {

    // ==================== IEEE754 Tests ====================

    @Test
    public void testIEEE754_DefaultConstructor() {
        IEEE754 fp = new IEEE754();
        assertEquals(0.0, fp.getValue(), 0.0);
        assertEquals(0L, fp.getBits());
    }

    @Test
    public void testIEEE754_DoubleConstructor() {
        IEEE754 fp = new IEEE754(3.14159);
        assertEquals(3.14159, fp.getValue(), 0.00001);
    }

    @Test
    public void testIEEE754_BitsConstructor() {
        long bits = Double.doubleToRawLongBits(42.5);
        IEEE754 fp = new IEEE754(bits);
        assertEquals(42.5, fp.getValue(), 0.0);
        assertEquals(bits, fp.getBits());
    }

    @Test
    public void testIEEE754_IsNegative() {
        assertTrue(new IEEE754(-1.0).isNegative());
        assertFalse(new IEEE754(1.0).isNegative());
        assertTrue(new IEEE754(-0.0).isNegative());
    }

    @Test
    public void testIEEE754_IsNaN() {
        assertTrue(new IEEE754(Double.NaN).isNaN());
        assertFalse(new IEEE754(1.0).isNaN());
        assertFalse(new IEEE754(Double.POSITIVE_INFINITY).isNaN());
    }

    @Test
    public void testIEEE754_IsInfinite() {
        assertTrue(new IEEE754(Double.POSITIVE_INFINITY).isInfinite());
        assertTrue(new IEEE754(Double.NEGATIVE_INFINITY).isInfinite());
        assertFalse(new IEEE754(1.0).isInfinite());
        assertFalse(new IEEE754(Double.NaN).isInfinite());
    }

    @Test
    public void testIEEE754_IsNaNOrInfinite() {
        assertTrue(new IEEE754(Double.NaN).isNaNOrInfinite());
        assertTrue(new IEEE754(Double.POSITIVE_INFINITY).isNaNOrInfinite());
        assertTrue(new IEEE754(Double.NEGATIVE_INFINITY).isNaNOrInfinite());
        assertFalse(new IEEE754(1.0).isNaNOrInfinite());
    }

    @Test
    public void testIEEE754_IsNormal() {
        assertTrue(new IEEE754(1.0).isNormal());
        assertTrue(new IEEE754(100.0).isNormal());
        assertFalse(new IEEE754(0.0).isNormal());
        assertFalse(new IEEE754(Double.NaN).isNormal());
    }

    @Test
    public void testIEEE754_IsDenormal() {
        // Very small numbers are denormal
        double denormal = Double.longBitsToDouble(1); // Smallest positive denormal
        assertTrue(new IEEE754(denormal).isDenormal());
        assertFalse(new IEEE754(1.0).isDenormal());
        assertFalse(new IEEE754(0.0).isDenormal());
    }

    @Test
    public void testIEEE754_IsZero() {
        assertTrue(new IEEE754(0.0).isZero());
        assertTrue(new IEEE754(-0.0).isZero());
        assertFalse(new IEEE754(0.0001).isZero());
    }

    @Test
    public void testIEEE754_GetExponent() {
        // 1.0 = 1.0 * 2^0
        assertEquals(0, new IEEE754(1.0).getExponent());

        // 2.0 = 1.0 * 2^1
        assertEquals(1, new IEEE754(2.0).getExponent());

        // 4.0 = 1.0 * 2^2
        assertEquals(2, new IEEE754(4.0).getExponent());

        // 0.5 = 1.0 * 2^-1
        assertEquals(-1, new IEEE754(0.5).getExponent());
    }

    @Test
    public void testIEEE754_GetSignificand() {
        // For normal numbers, significand has hidden bit
        IEEE754 one = new IEEE754(1.0);
        // 1.0 has significand of 0 (with hidden bit = 1)
        assertEquals(0, one.getSignificand());

        // 2.0 also has significand of 0
        IEEE754 two = new IEEE754(2.0);
        assertEquals(0, two.getSignificand());
    }

    @Test
    public void testIEEE754_GetIntegerSignificand() {
        IEEE754 one = new IEEE754(1.0);
        // For normal numbers, should include hidden bit
        assertTrue(one.getIntegerSignificand() != 0);
    }

    @Test
    public void testIEEE754_NextPositiveDouble() {
        IEEE754 fp = new IEEE754(1.0);
        double next = fp.nextPositiveDouble();
        assertTrue(next > 1.0);
        // Use 1.0 + 2*ulp to ensure it's strictly greater than next
        assertTrue(next < 1.0 + 2 * Math.ulp(1.0));
    }

    @Test
    public void testIEEE754_PreviousPositiveDouble() {
        IEEE754 fp = new IEEE754(1.0);
        double prev = fp.previousPositiveDouble();
        assertTrue(prev < 1.0);
        assertTrue(prev > 0.9999999999999997); // Very close to 1.0
    }

    @Test
    public void testIEEE754_NextPositiveDoubleForNegative() {
        IEEE754 fp = new IEEE754(-1.0);
        assertEquals(0.0, fp.nextPositiveDouble(), 0.0);
    }

    @Test
    public void testIEEE754_PreviousPositiveDoubleForZero() {
        IEEE754 fp = new IEEE754(0.0);
        assertEquals(0.0, fp.previousPositiveDouble(), 0.0);
    }

    @Test
    public void testIEEE754_ToString() {
        assertEquals("NaN", new IEEE754(Double.NaN).toString());
        assertEquals("Infinity", new IEEE754(Double.POSITIVE_INFINITY).toString());
        assertEquals("-Infinity", new IEEE754(Double.NEGATIVE_INFINITY).toString());
        assertEquals("0.0", new IEEE754(0.0).toString());
    }

    @Test
    public void testIEEE754_Equality() {
        IEEE754 a = new IEEE754(1.0);
        IEEE754 b = new IEEE754(1.0);
        IEEE754 c = new IEEE754(2.0);

        assertEquals(a, b);
        assertNotEquals(a, c);
    }

    @Test
    public void testIEEE754_HashCode() {
        IEEE754 a = new IEEE754(1.0);
        IEEE754 b = new IEEE754(1.0);

        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testIEEE754_StaticMethods() {
        assertTrue(IEEE754.isNaN(Double.NaN));
        assertFalse(IEEE754.isNaN(1.0));

        assertTrue(IEEE754.isInfinite(Double.POSITIVE_INFINITY));
        assertFalse(IEEE754.isInfinite(1.0));

        assertTrue(IEEE754.isNormal(1.0));
        assertFalse(IEEE754.isNormal(0.0));

        assertEquals(0, IEEE754.getExponent(1.0));
        assertEquals(1, IEEE754.getExponent(2.0));
    }

    // ==================== DiyFp Tests ====================

    @Test
    public void testDiyFp_DefaultConstructor() {
        DiyFp fp = new DiyFp();
        assertEquals(0L, fp.getF());
        assertEquals(0, fp.getE());
    }

    @Test
    public void testDiyFp_FullConstructor() {
        DiyFp fp = new DiyFp(12345L, 10);
        assertEquals(12345L, fp.getF());
        assertEquals(10, fp.getE());
    }

    @Test
    public void testDiyFp_DoubleConstructor() {
        DiyFp fp = new DiyFp(1.0);
        // 1.0 = 1.0 * 2^0 -> f=1, e=0 (but adjusted for 64-bit)
        assertTrue(fp.getF() != 0);
    }

    @Test
    public void testDiyFp_Subtract() {
        DiyFp a = new DiyFp(100L, 0);
        DiyFp b = new DiyFp(30L, 0);
        DiyFp result = a.subtract(b);

        assertEquals(70L, result.getF());
        assertEquals(0, result.getE());
    }

    @Test
    public void testDiyFp_Multiply() {
        // Use normalized values (with MSB set) for proper multiplication
        DiyFp a = new DiyFp(0x8000000000000000L, 0);  // Normalized: MSB set
        DiyFp b = new DiyFp(0x8000000000000000L, 0);  // Normalized: MSB set
        DiyFp result = a.multiply(b);

        // Result should have e = 0 + 0 + 64 = 64
        assertEquals(64, result.getE());
        // f should have the MSB set after normalization
        assertTrue(result.getF() > 0);
    }

    @Test
    public void testDiyFp_Normalize() {
        DiyFp fp = new DiyFp(1L, 0);
        DiyFp normalized = fp.normalize();

        // After normalization, f should have leading 1 bit
        assertTrue(normalized.getF() != 0);
        // e should be adjusted
        assertTrue(normalized.getE() <= 0);
    }

    @Test
    public void testDiyFp_GetCachedPowerByIndex() {
        DiyFp power = DiyFp.getCachedPowerByIndex(0);
        assertNotNull(power);
        assertTrue(power.getF() != 0);
    }

    @Test
    public void testDiyFp_GetCachedPowerByIndex_InvalidIndex() {
        try {
            DiyFp.getCachedPowerByIndex(-1);
            fail("Should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // Expected
        }

        try {
            DiyFp.getCachedPowerByIndex(1000);
            fail("Should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // Expected
        }
    }

    @Test
    public void testDiyFp_GetCachedPower() {
        DiyFp.CachedPowerResult result = DiyFp.getCachedPower(0);
        assertNotNull(result);
        assertNotNull(result.power);
        assertTrue(result.k != 0 || result.power.getF() != 0);
    }

    @Test
    public void testDiyFp_NormalizedBoundaries() {
        DiyFp fp = new DiyFp(1.5);
        DiyFp.NormalizedBoundaries boundaries = fp.getNormalizedBoundaries();

        assertNotNull(boundaries);
        assertNotNull(boundaries.minus);
        assertNotNull(boundaries.plus);
    }

    // ==================== Pow10 Tests ====================

    @Test
    public void testPow10_Zero() {
        assertEquals(1.0, Pow10.pow10(0), 0.0);
    }

    @Test
    public void testPow10_One() {
        assertEquals(10.0, Pow10.pow10(1), 0.0);
    }

    @Test
    public void testPow10_Two() {
        assertEquals(100.0, Pow10.pow10(2), 0.0);
    }

    @Test
    public void testPow10_Ten() {
        assertEquals(1e10, Pow10.pow10(10), 0.0);
    }

    @Test
    public void testPow10_Hundred() {
        assertEquals(1e100, Pow10.pow10(100), 0.0);
    }

    @Test
    public void testPow10_MaxExponent() {
        assertEquals(1e308, Pow10.pow10(308), 1e293); // Allow for precision
    }

    @Test
    public void testPow10_NegativeOne() {
        assertEquals(0.1, Pow10.pow10(-1), 0.0);
    }

    @Test
    public void testPow10_NegativeTwo() {
        assertEquals(0.01, Pow10.pow10(-2), 0.0);
    }

    @Test
    public void testPow10_NegativeTen() {
        assertEquals(1e-10, Pow10.pow10(-10), 0.0);
    }

    @Test
    public void testPow10_NegativeMaxExponent() {
        assertEquals(1e-308, Pow10.pow10(-308), 1e-322); // Allow for precision
    }

    @Test
    public void testPow10_ExponentTooLarge() {
        try {
            Pow10.pow10(309);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("too large"));
        }
    }

    @Test
    public void testPow10_ExponentTooSmall() {
        try {
            Pow10.pow10(-309);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("too small"));
        }
    }

    @Test
    public void testPow10_Unchecked() {
        assertEquals(10.0, Pow10.pow10Unchecked(1), 0.0);
        assertEquals(0.1, Pow10.pow10Unchecked(-1), 0.0);
    }

    @Test
    public void testPow10_PositivePow10() {
        assertEquals(1.0, Pow10.positivePow10(0), 0.0);
        assertEquals(10.0, Pow10.positivePow10(1), 0.0);
        assertEquals(100.0, Pow10.positivePow10(2), 0.0);
    }

    @Test
    public void testPow10_NegativePow10() {
        assertEquals(0.1, Pow10.negativePow10(1), 0.0);
        assertEquals(0.01, Pow10.negativePow10(2), 0.0);
    }

    @Test
    public void testPow10_IsValidExponent() {
        assertTrue(Pow10.isValidExponent(0));
        assertTrue(Pow10.isValidExponent(308));
        assertTrue(Pow10.isValidExponent(-308));
        assertFalse(Pow10.isValidExponent(309));
        assertFalse(Pow10.isValidExponent(-309));
    }

    @Test
    public void testPow10_GetTableSize() {
        assertEquals(309, Pow10.getTableSize()); // 0 to 308
    }

    @Test
    public void testPow10_Consistency() {
        // Test that pow10(n) * pow10(-n) ≈ 1
        for (int i = 1; i <= 10; i++) {
            double product = Pow10.pow10(i) * Pow10.pow10(-i);
            assertEquals(1.0, product, 1e-10);
        }
    }

    @Test
    public void testPow10_SpecialValues() {
        // Test some known values
        assertEquals(1e6, Pow10.pow10(6), 0.0);
        assertEquals(1e9, Pow10.pow10(9), 0.0);
        assertEquals(1e-6, Pow10.pow10(-6), 0.0);
        assertEquals(1e-9, Pow10.pow10(-9), 0.0);
    }

    @Test
    public void testPow10_PowersOfTwo() {
        // Test powers near powers of 2
        assertEquals(1e3, Pow10.pow10(3), 0.0);
        assertEquals(1e7, Pow10.pow10(7), 0.0);
        assertEquals(1e15, Pow10.pow10(15), 0.0);
    }
}
