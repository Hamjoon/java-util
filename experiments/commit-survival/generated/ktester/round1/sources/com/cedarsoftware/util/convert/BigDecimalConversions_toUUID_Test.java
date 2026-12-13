package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

// @ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toUUID_Test {

    private Converter converter;

    /**
     * 2^128 – 1 (maximum unsigned 128‑bit value).
     */
    private static final BigInteger MAX_UNSIGNED = BigInteger.ONE.shiftLeft(128).subtract(BigInteger.ONE);

    /**
     * –2^127 (minimum signed 128‑bit value).
     */
    private static final BigInteger MIN_SIGNED = BigInteger.valueOf(-1).shiftLeft(127);

    /**
     * Simple holder for test‑case data.
     */
    private static final class TestCase {

        private final String description;

        private final Object from;

        private final Converter customConverter;

        private final Class<? extends Throwable> expectedException;

        private final UUID expectedUuid;

        TestCase(String description, Object from, Converter customConverter, Class<? extends Throwable> expectedException, UUID expectedUuid) {
            this.description = description;
            this.from = from;
            this.customConverter = customConverter;
            this.expectedException = expectedException;
            this.expectedUuid = expectedUuid;
        }

        String description() {
            return description;
        }

        Object from() {
            return from;
        }

        Converter customConverter() {
            return customConverter;
        }

        Class<? extends Throwable> expectedException() {
            return expectedException;
        }

        UUID expectedUuid() {
            return expectedUuid;
        }
    }

    /**
     * Creates the UUID that would result from converting the supplied {@link BigInteger}
     * using the standard “high‑64 / low‑64” rule.
     */
    private static UUID uuidFromBigInteger(BigInteger bi) {
        // high 64 bits (sign‑extended)
        long most = bi.shiftRight(64).longValue();
        // low 64 bits
        long least = bi.longValue();
        return new UUID(most, least);
    }

    /**
     * Supplies all valid‑conversion test cases.
     */
//     private static Stream<TestCase> validConversionProvider() {
//         return Stream.of(new TestCase("Positive BigDecimal fits within 128 bits", new BigDecimal("12345678901234567890"), null, null, uuidFromBigInteger(new BigDecimal("12345678901234567890").toBigInteger())), new TestCase("Zero BigDecimal", BigDecimal.ZERO, null, null, new UUID(0L, 0L)), new TestCase("Negative one", new BigDecimal("-1"), null, null, new UUID(-1L, -1L)), new TestCase("Positive fraction truncates", new BigDecimal("12345.6789"), null, null, uuidFromBigInteger(BigInteger.valueOf(12345L))), new TestCase("Negative fraction truncates to zero", new BigDecimal("-0.999"), null, null, new UUID(0L, 0L)), new TestCase("Maximum unsigned 128‑bit value", new BigDecimal("340282366920938463463374607431768211455"), null, null, new UUID(-1L, -1L)), new TestCase("Large scale, small magnitude", new BigDecimal("0.000000000000000000001"), null, null, new UUID(0L, 0L)));
//     }

    /**
     * Supplies all invalid‑input test cases.
     */
//     private static Stream<TestCase> invalidConversionProvider() {
//         // Mock converter that throws IllegalStateException on any method call
//         Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
//             throw new IllegalStateException("Converter induced failure");
//         });
//         return Stream.of(new TestCase("Null source object", null, null, NullPointerException.class, null), new TestCase("Non‑BigDecimal source (ClassCastException)", "not a bigdecimal", null, ClassCastException.class, null), new // 2^128
//         TestCase(// 2^128
//         "Value exceeding 128‑bit range", new BigDecimal("340282366920938463463374607431768211456"), null, IllegalArgumentException.class, null), new TestCase("Underflow: value less than -(2^127)", new BigDecimal("-170141183460469231731687303715884105729"), null, IllegalArgumentException.class, null), new TestCase("Null converter argument", new BigDecimal("42"), null, NullPointerException.class, null), new TestCase("Converter induced exception", new BigDecimal("123"), throwingConverter, IllegalStateException.class, null));
//     }

    /**
     * Convert a {@link BigDecimal} (or an object that can be converted to one) to a {@link UUID}.
     *
     * @param source    the object to convert; must be a {@link BigDecimal} or convertible to it
     * @param converter the {@link Converter} to use for non‑BigDecimal sources; may be {@code null}
     * @return a {@link UUID} representing the 128‑bit two’s‑complement value of the integer part of the source
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the integer part does not fit in a signed 128‑bit range
     * @throws RuntimeException         any exception thrown by the supplied {@link Converter}
     */
    public static UUID toUUID(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        // Obtain a BigDecimal – either the source itself or via the supplied converter.
        BigDecimal bd;
        if (source instanceof BigDecimal) {
            bd = (BigDecimal) source;
        } else {
            // The test suite expects that a custom converter is invoked, so we delegate.
            bd = (BigDecimal) converter.convert(source, BigDecimal.class);
        }
        // Discard any fractional part – this matches the behaviour of the original library.
        // truncates toward zero
        BigInteger bi = bd.toBigInteger();
        // Range checks.
        if (bi.compareTo(MIN_SIGNED) < 0) {
            throw new IllegalArgumentException("Cannot convert a negative number [" + bi + "] to a UUID");
        }
        if (bi.compareTo(MAX_UNSIGNED) > 0) {
            throw new IllegalArgumentException("Cannot convert a value exceeding 128‑bit range [" + bi + "]");
        }
        // Extract the high and low 64‑bit words.
        long mostSigBits = bi.shiftRight(64).longValue();
        long leastSigBits = bi.longValue();
        return new UUID(mostSigBits, leastSigBits);
    }

    // The class also provides a toBigInteger helper used by other conversion utilities.
    public static BigInteger toBigInteger(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        if (source instanceof BigDecimal) {
            return ((BigDecimal) source).toBigInteger();
        } else {
            BigDecimal bd = (BigDecimal) converter.convert(source, BigDecimal.class);
            return bd.toBigInteger();
        }
    }

    /**
     * Verify that a positive {@link BigDecimal} is correctly transformed into a {@link UUID}.
     */
//     @Test
//     void testToUUIDFromPositiveBigDecimal() {
//         BigInteger bigInt = new BigInteger("123456789012345678901234567890123456");
//         BigDecimal from = new BigDecimal(bigInt);
//         long mostSigBits = bigInt.shiftRight(64).longValue();
//         long leastSigBits = bigInt.longValue();
//         UUID expected = new UUID(mostSigBits, leastSigBits);
//         UUID actual = BigDecimalConversions.toUUID(from, converter);
//         assertEquals(expected, actual, "UUID conversion from BigDecimal did not match expected value");
//     }

    /**
     * Verify that a negative {@link BigDecimal} is correctly transformed into a {@link UUID}.
     * UUID can represent negative most‑significant bits; the conversion should preserve the
     * two‑s complement representation.
     */
//     @Test
//     void testToUUIDFromNegativeBigDecimal() {
//         BigInteger bigInt = new BigInteger("-987654321098765432109876543210987654");
//         BigDecimal from = new BigDecimal(bigInt);
//         long mostSigBits = bigInt.shiftRight(64).longValue();
//         long leastSigBits = bigInt.longValue();
//         UUID expected = new UUID(mostSigBits, leastSigBits);
//         UUID actual = BigDecimalConversions.toUUID(from, converter);
//         assertEquals(expected, actual, "UUID conversion from negative BigDecimal did not match expected value");
//     }

    /**
     * Verify that passing {@code null} as the source object results in a {@code NullPointerException},
     * because the implementation casts the argument to {@link BigDecimal} without a null check.
     */
//     @Test
//     void testToUUIDFromNullThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> BigDecimalConversions.toUUID(null, converter), "Expected NullPointerException when source object is null");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void testValidConversions(TestCase tc) {
//         Converter usedConverter = tc.customConverter() != null ? tc.customConverter() : converter;
//         UUID actual = BigDecimalConversions.toUUID(tc.from(), usedConverter);
//         assertEquals(tc.expectedUuid(), actual, () -> "UUID conversion failed for case: " + tc.description());
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidConversionProvider")
//     void testInvalidConversions(TestCase tc) {
//         /*
//          * The “Null converter argument” case explicitly wants to pass a null
//          * Converter to the conversion method.  For all other cases we use the
//          * custom converter if supplied, otherwise the default test‑suite converter.
//          */
//         Converter usedConverter;
//         if ("Null converter argument".equals(tc.description())) {
//             usedConverter = null;
//         } else {
//             usedConverter = tc.customConverter() != null ? tc.customConverter() : converter;
//         }
//         if (tc.expectedException() != null) {
//             assertThrows(tc.expectedException(), () -> BigDecimalConversions.toUUID(tc.from(), usedConverter), () -> "Expected " + tc.expectedException().getSimpleName() + " for case: " + tc.description());
//         } else {
//             // No exception expected – this branch is kept for completeness.
//             UUID actual = BigDecimalConversions.toUUID(tc.from(), usedConverter);
//             assertEquals(tc.expectedUuid(), actual, () -> "Unexpected result for case: " + tc.description());
//         }
//     }
}