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
 * DiyFp (Do It Yourself Floating Point) - Custom floating point representation.
 * This is used for the Grisu2 algorithm for fast and accurate floating-point
 * to string conversion.
 *
 * Based on the paper: Loitsch, Florian. "Printing floating-point numbers quickly
 * and accurately with integers." ACM Sigplan Notices 45.6 (2010): 233-243.
 *
 * Corresponds to rapidjson::internal::DiyFp in the C++ version.
 */
public class DiyFp {

    // Constants for IEEE 754 double precision
    public static final int DIY_SIGNIFICAND_SIZE = 64;
    public static final int DP_SIGNIFICAND_SIZE = 52;
    public static final int DP_EXPONENT_BIAS = 0x3FF + DP_SIGNIFICAND_SIZE;
    public static final int DP_MAX_EXPONENT = 0x7FF - DP_EXPONENT_BIAS;
    public static final int DP_MIN_EXPONENT = -DP_EXPONENT_BIAS;
    public static final int DP_DENORMAL_EXPONENT = -DP_EXPONENT_BIAS + 1;
    public static final long DP_EXPONENT_MASK = 0x7FF0000000000000L;
    public static final long DP_SIGNIFICAND_MASK = 0x000FFFFFFFFFFFFFL;
    public static final long DP_HIDDEN_BIT = 0x0010000000000000L;
    public static final long DP_SIGN_MASK = 0x8000000000000000L;

    private long f;  // significand
    private int e;   // exponent

    /**
     * Default constructor
     */
    public DiyFp() {
        this.f = 0;
        this.e = 0;
    }

    /**
     * Constructor with significand and exponent
     */
    public DiyFp(long f, int e) {
        this.f = f;
        this.e = e;
    }

    /**
     * Constructor from double
     */
    public DiyFp(double d) {
        long u64 = Double.doubleToRawLongBits(d);

        int biasedE = (int) ((u64 & DP_EXPONENT_MASK) >>> DP_SIGNIFICAND_SIZE);
        long significand = u64 & DP_SIGNIFICAND_MASK;

        if (biasedE != 0) {
            this.f = significand + DP_HIDDEN_BIT;
            this.e = biasedE - DP_EXPONENT_BIAS;
        } else {
            this.f = significand;
            this.e = DP_MIN_EXPONENT + 1;
        }
    }

    /**
     * Get significand
     */
    public long getF() {
        return f;
    }

    /**
     * Set significand
     */
    public void setF(long f) {
        this.f = f;
    }

    /**
     * Get exponent
     */
    public int getE() {
        return e;
    }

    /**
     * Set exponent
     */
    public void setE(int e) {
        this.e = e;
    }

    /**
     * Subtract two DiyFp values
     */
    public DiyFp subtract(DiyFp rhs) {
        return new DiyFp(f - rhs.f, e);
    }

    /**
     * Multiply two DiyFp values
     */
    public DiyFp multiply(DiyFp rhs) {
        // Use Java's BigInteger for accurate 128-bit multiplication
        java.math.BigInteger product = java.math.BigInteger.valueOf(f)
                .multiply(java.math.BigInteger.valueOf(rhs.f));

        // Take the upper 64 bits
        long high = product.shiftRight(64).longValue();
        long low = product.longValue();

        // Rounding: if the highest bit of low is set, round up
        if ((low & (1L << 63)) != 0) {
            high++;
        }

        return new DiyFp(high, e + rhs.e + 64);
    }

    /**
     * Normalize the DiyFp
     */
    public DiyFp normalize() {
        int s = Long.numberOfLeadingZeros(f);
        return new DiyFp(f << s, e - s);
    }

    /**
     * Normalize boundary
     */
    public DiyFp normalizeBoundary() {
        DiyFp res = new DiyFp(f, e);
        while ((res.f & (DP_HIDDEN_BIT << 1)) == 0) {
            res.f <<= 1;
            res.e--;
        }
        res.f <<= (DIY_SIGNIFICAND_SIZE - DP_SIGNIFICAND_SIZE - 2);
        res.e = res.e - (DIY_SIGNIFICAND_SIZE - DP_SIGNIFICAND_SIZE - 2);
        return res;
    }

    /**
     * Get normalized boundaries
     */
    public NormalizedBoundaries getNormalizedBoundaries() {
        DiyFp plus = new DiyFp((f << 1) + 1, e - 1).normalizeBoundary();

        DiyFp minus;
        if (f == DP_HIDDEN_BIT) {
            minus = new DiyFp((f << 2) - 1, e - 2);
        } else {
            minus = new DiyFp((f << 1) - 1, e - 1);
        }
        minus.f <<= (minus.e - plus.e);
        minus.e = plus.e;

        return new NormalizedBoundaries(minus, plus);
    }

    /**
     * Convert to double
     */
    public double toDouble() {
        if (f > (DP_HIDDEN_BIT + DP_SIGNIFICAND_MASK)) {
            throw new IllegalStateException("Significand overflow");
        }

        if (e < DP_DENORMAL_EXPONENT) {
            // Underflow
            return 0.0;
        }
        if (e >= DP_MAX_EXPONENT) {
            // Overflow
            return Double.POSITIVE_INFINITY;
        }

        long be;
        if (e == DP_DENORMAL_EXPONENT && (f & DP_HIDDEN_BIT) == 0) {
            be = 0;
        } else {
            be = (long) (e + DP_EXPONENT_BIAS);
        }

        long u64 = (f & DP_SIGNIFICAND_MASK) | (be << DP_SIGNIFICAND_SIZE);
        return Double.longBitsToDouble(u64);
    }

    // ==================== Cached Powers ====================

    private static final long[] CACHED_POWERS_F = {
            0xfa8fd5a0081c0288L, 0xbaaee17fa23ebf76L,
            0x8b16fb203055ac76L, 0xcf42894a5dce35eaL,
            0x9a6bb0aa55653b2dL, 0xe61acf033d1a45dfL,
            0xab70fe17c79ac6caL, 0xff77b1fcbebcdc4fL,
            0xbe5691ef416bd60cL, 0x8dd01fad907ffc3cL,
            0xd3515c2831559a83L, 0x9d71ac8fada6c9b5L,
            0xea9c227723ee8bcbL, 0xaecc49914078536dL,
            0x823c12795db6ce57L, 0xc21094364dfb5637L,
            0x9096ea6f3848984fL, 0xd77485cb25823ac7L,
            0xa086cfcd97bf97f4L, 0xef340a98172aace5L,
            0xb23867fb2a35b28eL, 0x84c8d4dfd2c63f3bL,
            0xc5dd44271ad3cdbaL, 0x936b9fcebb25c996L,
            0xdbac6c247d62a584L, 0xa3ab66580d5fdaf6L,
            0xf3e2f893dec3f126L, 0xb5b5ada8aaff80b8L,
            0x87625f056c7c4a8bL, 0xc9bcff6034c13053L,
            0x964e858c91ba2655L, 0xdff9772470297ebdL,
            0xa6dfbd9fb8e5b88fL, 0xf8a95fcf88747d94L,
            0xb94470938fa89bcfL, 0x8a08f0f8bf0f156bL,
            0xcdb02555653131b6L, 0x993fe2c6d07b7facL,
            0xe45c10c42a2b3b06L, 0xaa242499697392d3L,
            0xfd87b5f28300ca0eL, 0xbce5086492111aebL,
            0x8cbccc096f5088ccL, 0xd1b71758e219652cL,
            0x9c40000000000000L, 0xe8d4a51000000000L,
            0xad78ebc5ac620000L, 0x813f3978f8940984L,
            0xc097ce7bc90715b3L, 0x8f7e32ce7bea5c70L,
            0xd5d238a4abe98068L, 0x9f4f2726179a2245L,
            0xed63a231d4c4fb27L, 0xb0de65388cc8ada8L,
            0x83c7088e1aab65dbL, 0xc45d1df942711d9aL,
            0x924d692ca61be758L, 0xda01ee641a708deaL,
            0xa26da3999aef774aL, 0xf209787bb47d6b85L,
            0xb454e4a179dd1877L, 0x865b86925b9bc5c2L,
            0xc83553c5c8965d3dL, 0x952ab45cfa97a0b3L,
            0xde469fbd99a05fe3L, 0xa59bc234db398c25L,
            0xf6c69a72a3989f5cL, 0xb7dcbf5354e9beceL,
            0x88fcf317f22241e2L, 0xcc20ce9bd35c78a5L,
            0x98165af37b2153dfL, 0xe2a0b5dc971f303aL,
            0xa8d9d1535ce3b396L, 0xfb9b7cd9a4a7443cL,
            0xbb764c4ca7a44410L, 0x8bab8eefb6409c1aL,
            0xd01fef10a657842cL, 0x9b10a4e5e9913129L,
            0xe7109bfba19c0c9dL, 0xac2820d9623bf429L,
            0x80444b5e7aa7cf85L, 0xbf21e44003acdd2dL,
            0x8e679c2f5e44ff8fL, 0xd433179d9c8cb841L,
            0x9e19db92b4e31ba9L, 0xeb96bf6ebadf77d9L,
            0xaf87023b9bf0ee6bL
    };

    private static final short[] CACHED_POWERS_E = {
            -1220, -1193, -1166, -1140, -1113, -1087, -1060, -1034, -1007, -980,
            -954, -927, -901, -874, -847, -821, -794, -768, -741, -715,
            -688, -661, -635, -608, -582, -555, -529, -502, -475, -449,
            -422, -396, -369, -343, -316, -289, -263, -236, -210, -183,
            -157, -130, -103, -77, -50, -24, 3, 30, 56, 83,
            109, 136, 162, 189, 216, 242, 269, 295, 322, 348,
            375, 402, 428, 455, 481, 508, 534, 561, 588, 614,
            641, 667, 694, 720, 747, 774, 800, 827, 853, 880,
            907, 933, 960, 986, 1013, 1039, 1066
    };

    /**
     * Get cached power by index
     */
    public static DiyFp getCachedPowerByIndex(int index) {
        if (index < 0 || index >= CACHED_POWERS_F.length) {
            throw new IndexOutOfBoundsException("Cached power index out of range: " + index);
        }
        return new DiyFp(CACHED_POWERS_F[index], CACHED_POWERS_E[index]);
    }

    /**
     * Get cached power for given exponent
     */
    public static CachedPowerResult getCachedPower(int e) {
        double dk = (-61 - e) * 0.30102999566398114 + 347;
        int k = (int) dk;
        if (dk - k > 0.0) {
            k++;
        }

        int index = (k >> 3) + 1;
        int K = -(-348 + (index << 3));

        return new CachedPowerResult(getCachedPowerByIndex(index), K);
    }

    /**
     * Get cached power of 10
     */
    public static CachedPowerResult getCachedPower10(int exp) {
        if (exp < -348) {
            throw new IllegalArgumentException("Exponent too small: " + exp);
        }
        int index = (exp + 348) / 8;
        int outExp = -348 + index * 8;
        return new CachedPowerResult(getCachedPowerByIndex(index), outExp);
    }

    // ==================== Helper classes ====================

    /**
     * Result class for normalized boundaries
     */
    public static class NormalizedBoundaries {
        public final DiyFp minus;
        public final DiyFp plus;

        public NormalizedBoundaries(DiyFp minus, DiyFp plus) {
            this.minus = minus;
            this.plus = plus;
        }
    }

    /**
     * Result class for cached power
     */
    public static class CachedPowerResult {
        public final DiyFp power;
        public final int k;

        public CachedPowerResult(DiyFp power, int k) {
            this.power = power;
            this.k = k;
        }
    }
}
